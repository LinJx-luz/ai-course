package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.service.StudyProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 学习进度控制器
 * 处理用户学习进度相关的API请求
 */
@RestController
@RequestMapping("/progress")
public class ProgressController {

    @Autowired
    private StudyProgressService studyProgressService;

    /**
     * 获取当前用户的学习进度统计
     * @param userId 用户ID（从拦截器获取）
     * @return 包含已完成知识点数、代码运行次数、总学习时长、平均测验分数的Map
     */
    @GetMapping("/user")
    public Result<Map<String, Object>> getUserProgress(
            @RequestAttribute(value = "userId", required = false) Long userId) {
        // 未登录用户返回空数据
        if (userId == null) {
            Map<String, Object> emptyProgress = new java.util.HashMap<>();
            emptyProgress.put("completedPoints", 0);
            emptyProgress.put("codeRuns", 0);
            emptyProgress.put("totalStudyTime", 0);
            emptyProgress.put("avgScore", 0);
            return Result.success(emptyProgress);
        }
        Map<String, Object> progress = studyProgressService.getUserProgress(userId);
        return Result.success(progress);
    }
}