package com.aicourse.service.impl;

import com.aicourse.dto.CodeRunResult;
import com.aicourse.service.CodeRunService;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class CodeRunServiceImpl implements CodeRunService {

    private static final Logger logger = LoggerFactory.getLogger(CodeRunServiceImpl.class);

    @Value("${docker.enabled:false}")
    private boolean dockerEnabled;

    @Value("${code.security.enabled:true}")
    private boolean securityEnabled;

    @Value("${code.security.max-code-length:10000}")
    private int maxCodeLength;

    @Value("${code.security.max-execution-time:30}")
    private int maxExecutionTime;

    private static final Map<String, String> LANGUAGE_IMAGES = new HashMap<>();
    private static final Map<String, String> LANGUAGE_EXTENSIONS = new HashMap<>();
    private static final Map<String, String[]> LANGUAGE_COMMANDS = new HashMap<>();

    private static final List<Pattern> DANGEROUS_PATTERNS_PYTHON = Arrays.asList(
            Pattern.compile("import\\s+os"),
            Pattern.compile("import\\s+subprocess"),
            Pattern.compile("import\\s+sys"),
            Pattern.compile("import\\s+socket"),
            Pattern.compile("import\\s+requests"),
            Pattern.compile("__import__"),
            Pattern.compile("eval\\s*\\("),
            Pattern.compile("exec\\s*\\("),
            Pattern.compile("compile\\s*\\("),
            Pattern.compile("open\\s*\\(['\"]*/"),
            Pattern.compile("shutil\\."),
            Pattern.compile("pickle\\.loads"),
            Pattern.compile("marshal\\.loads")
    );

    private static final List<Pattern> DANGEROUS_PATTERNS_JAVA = Arrays.asList(
            Pattern.compile("Runtime\\.getRuntime"),
            Pattern.compile("ProcessBuilder"),
            Pattern.compile("java\\.lang\\.System\\.exec"),
            Pattern.compile("java\\.net\\.(Socket|ServerSocket|URL)"),
            Pattern.compile("java\\.io\\.(File|FileInputStream|FileOutputStream).*new\\s+File\\s*\\(['\"]*/"),
            Pattern.compile("Class\\.forName"),
            Pattern.compile("sun\\.misc\\.")
    );

    private static final Set<String> FORBIDDEN_IMPORTS_PYTHON = new HashSet<>(Arrays.asList(
            "os", "subprocess", "sys", "socket", "requests", "urllib", "httplib",
            "ftplib", "smtplib", "telnetlib", "poplib", "imaplib", "nntplib",
            "pexpect", "paramiko", "fabric", "shutil", "pickle", "marshal"
    ));

    static {
        LANGUAGE_IMAGES.put("python", "python:3.9-slim");
        LANGUAGE_IMAGES.put("java", "openjdk:11-slim");

        LANGUAGE_EXTENSIONS.put("python", ".py");
        LANGUAGE_EXTENSIONS.put("java", ".java");

        LANGUAGE_COMMANDS.put("python", new String[]{"python", "code.py"});
        LANGUAGE_COMMANDS.put("java", new String[]{"sh", "-c", "javac Main.java && java Main"});
    }

    @Override
    public CodeRunResult runCode(String language, String code) {
        if (securityEnabled) {
            CodeRunResult securityCheck = performSecurityCheck(language, code);
            if (securityCheck != null) {
                return securityCheck;
            }
        }

        if (!dockerEnabled) {
            return simulateRun(language, code);
        }

        if (!LANGUAGE_IMAGES.containsKey(language.toLowerCase())) {
            return CodeRunResult.error("不支持的语言: " + language);
        }

        DockerClient dockerClient = null;
        String containerId = null;

        try {
            dockerClient = createDockerClient();

            String image = LANGUAGE_IMAGES.get(language.toLowerCase());
            String extension = LANGUAGE_EXTENSIONS.get(language.toLowerCase());
            String fileName = "python".equals(language.toLowerCase()) ? "code" + extension : "Main" + extension;

            Path tempDir = Files.createTempDirectory("code_run_");
            Path codeFile = tempDir.resolve(fileName);
            Files.write(codeFile, code.getBytes(StandardCharsets.UTF_8));

            CreateContainerResponse container = dockerClient.createContainerCmd(image)
                    .withHostConfig(HostConfig.newHostConfig()
                            .withBinds(Bind.parse(tempDir.toString() + ":/app:ro"))
                            .withMemory(128 * 1024 * 1024L)
                            .withMemorySwap(128 * 1024 * 1024L)
                            .withCpuCount(1L)
                            .withCpuPeriod(100000L)
                            .withCpuQuota(50000L)
                            .withNetworkMode("none")
                            .withReadonlyRootfs(true))
                    .withWorkingDir("/app")
                    .withCmd("sleep", String.valueOf(maxExecutionTime + 10))
                    .withTty(true)
                    .exec();

            containerId = container.getId();
            dockerClient.startContainerCmd(containerId).exec();

            String[] cmd = LANGUAGE_COMMANDS.get(language.toLowerCase());
            ExecCreateCmdResponse execCreate = dockerClient.execCreateCmd(containerId)
                    .withCmd(cmd)
                    .withAttachStdout(true)
                    .withAttachStderr(true)
                    .exec();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ByteArrayOutputStream errorStream = new ByteArrayOutputStream();

            long startTime = System.currentTimeMillis();

            dockerClient.execStartCmd(execCreate.getId())
                    .exec(new com.github.dockerjava.api.async.ResultCallback.Adapter<com.github.dockerjava.api.model.Frame>() {
                        @Override
                        public void onNext(com.github.dockerjava.api.model.Frame frame) {
                            try {
                                if (frame.getStreamType() == com.github.dockerjava.api.model.StreamType.STDOUT) {
                                    outputStream.write(frame.getPayload());
                                } else {
                                    errorStream.write(frame.getPayload());
                                }
                            } catch (java.io.IOException e) {
                                logger.error("Error writing output", e);
                            }
                        }
                    })
                    .awaitCompletion(maxExecutionTime, java.util.concurrent.TimeUnit.SECONDS);

            long executionTime = System.currentTimeMillis() - startTime;

            String output = outputStream.toString("UTF-8");
            String error = errorStream.toString("UTF-8");

            try {
                Files.deleteIfExists(codeFile);
                Files.deleteIfExists(tempDir);
            } catch (Exception e) {
                logger.warn("Failed to cleanup temp files: {}", e.getMessage());
            }

            if (!error.isEmpty()) {
                return CodeRunResult.error(sanitizeOutput(error));
            }

            return CodeRunResult.success(sanitizeOutput(output), executionTime);

        } catch (Exception e) {
            logger.error("Code execution failed: {}", e.getMessage());
            return CodeRunResult.error("执行失败: " + e.getMessage());
        } finally {
            if (dockerClient != null && containerId != null) {
                try {
                    dockerClient.stopContainerCmd(containerId).exec();
                    dockerClient.removeContainerCmd(containerId).withForce(true).exec();
                } catch (Exception e) {
                    logger.warn("Failed to cleanup container: {}", e.getMessage());
                }
            }
        }
    }

    private CodeRunResult performSecurityCheck(String language, String code) {
        if (code == null || code.trim().isEmpty()) {
            return CodeRunResult.error("代码不能为空");
        }

        if (code.length() > maxCodeLength) {
            return CodeRunResult.error("代码长度超过限制（最大" + maxCodeLength + "字符）");
        }

        String lowerCode = code.toLowerCase();
        List<Pattern> patterns = "python".equalsIgnoreCase(language) ? 
                DANGEROUS_PATTERNS_PYTHON : DANGEROUS_PATTERNS_JAVA;

        for (Pattern pattern : patterns) {
            if (pattern.matcher(code).find()) {
                logger.warn("Dangerous pattern detected: {}", pattern.pattern());
                return CodeRunResult.error("代码包含不允许的操作: " + pattern.pattern());
            }
        }

        if ("python".equalsIgnoreCase(language)) {
            for (String forbidden : FORBIDDEN_IMPORTS_PYTHON) {
                if (lowerCode.contains("import " + forbidden) || 
                    lowerCode.contains("from " + forbidden)) {
                    return CodeRunResult.error("不允许导入模块: " + forbidden);
                }
            }
        }

        return null;
    }

    private String sanitizeOutput(String output) {
        if (output == null) return "";
        return output
                .replaceAll("/app/\\S+", "")
                .replaceAll("/tmp/\\S+", "")
                .replaceAll("nobody@", "")
                .replaceAll("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}", "xxx.xxx.xxx.xxx");
    }

    private DockerClient createDockerClient() {
        DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                .build();

        DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .maxConnections(100)
                .connectionTimeout(Duration.ofSeconds(30))
                .responseTimeout(Duration.ofSeconds(45))
                .build();

        return DockerClientImpl.getInstance(config, httpClient);
    }

    private CodeRunResult simulateRun(String language, String code) {
        long startTime = System.currentTimeMillis();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long executionTime = System.currentTimeMillis() - startTime;

        if ("python".equalsIgnoreCase(language)) {
            String output = simulatePythonOutput(code);
            return CodeRunResult.success(output, executionTime);
        } else if ("java".equalsIgnoreCase(language)) {
            String output = simulateJavaOutput(code);
            return CodeRunResult.success(output, executionTime);
        }

        return CodeRunResult.error("不支持的语言");
    }

    private String simulatePythonOutput(String code) {
        StringBuilder output = new StringBuilder();
        String[] lines = code.split("\n");

        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("print(") && line.endsWith(")")) {
                String content = line.substring(7, line.length() - 1);
                if (content.startsWith("\"") && content.endsWith("\"")) {
                    output.append(content.substring(1, content.length() - 1)).append("\n");
                } else if (content.startsWith("'") && content.endsWith("'")) {
                    output.append(content.substring(1, content.length() - 1)).append("\n");
                } else {
                    output.append(content).append("\n");
                }
            }
        }

        if (output.length() == 0) {
            output.append("代码执行完成（模拟环境）\n");
            output.append("提示：请启用Docker以获得真实的代码执行环境\n");
        }

        return output.toString();
    }

    private String simulateJavaOutput(String code) {
        StringBuilder output = new StringBuilder();

        if (code.contains("System.out.println")) {
            int start = code.indexOf("System.out.println(\"");
            while (start != -1) {
                int end = code.indexOf("\")", start + 21);
                if (end != -1) {
                    output.append(code, start + 21, end).append("\n");
                }
                start = code.indexOf("System.out.println(\"", end + 2);
            }
        }

        if (output.length() == 0) {
            output.append("代码执行完成（模拟环境）\n");
            output.append("提示：请启用Docker以获得真实的代码执行环境\n");
        }

        return output.toString();
    }
}
