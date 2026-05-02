package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.config.RateLimitConfig;
import com.aicourse.dto.CodeRunRequest;
import com.aicourse.dto.CodeRunResult;
import com.aicourse.entity.CodeRecord;
import com.aicourse.service.CodeRunService;
import com.aicourse.service.CodeRecordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/code")
public class CodeController {

    @Autowired
    private CodeRunService codeRunService;

    @Autowired
    private CodeRecordService codeRecordService;

    @Autowired
    private RateLimitConfig rateLimitConfig;

    @PostMapping("/run")
    public Result<CodeRunResult> runCode(
            @RequestBody CodeRunRequest request,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        
        if (userId == null) {
            return Result.error("请先登录后再运行代码");
        }

        if (!rateLimitConfig.allowRequest(userId)) {
            return Result.error("请求过于频繁，请稍后再试");
        }

        CodeRunResult result = codeRunService.runCode(request.getLanguage(), request.getCode());
        return Result.success(result);
    }

    @PostMapping("/save")
    public Result<Void> saveCode(@RequestBody CodeRecord codeRecord,
                                 @RequestAttribute("userId") Long userId) {
        codeRecord.setUserId(userId);
        codeRecordService.save(codeRecord);
        return Result.success("保存成功", null);
    }

    @GetMapping("/records")
    public Result<List<CodeRecord>> getRecords(@RequestAttribute("userId") Long userId) {
        List<CodeRecord> records = codeRecordService.list(
                new LambdaQueryWrapper<CodeRecord>()
                        .eq(CodeRecord::getUserId, userId)
                        .orderByDesc(CodeRecord::getUpdateTime));
        return Result.success(records);
    }

    @GetMapping("/record/{id}")
    public Result<CodeRecord> getRecord(@PathVariable Long id,
                                        @RequestAttribute("userId") Long userId) {
        CodeRecord record = codeRecordService.getOne(
                new LambdaQueryWrapper<CodeRecord>()
                        .eq(CodeRecord::getId, id)
                        .eq(CodeRecord::getUserId, userId));
        return Result.success(record);
    }

    @DeleteMapping("/record/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id,
                                     @RequestAttribute("userId") Long userId) {
        codeRecordService.remove(
                new LambdaQueryWrapper<CodeRecord>()
                        .eq(CodeRecord::getId, id)
                        .eq(CodeRecord::getUserId, userId));
        return Result.success();
    }
}
