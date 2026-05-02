package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.KgBigModule;
import com.aicourse.entity.KgKnowledgePoint;
import com.aicourse.entity.KgRoot;
import com.aicourse.entity.KgSmallModule;
import com.aicourse.entity.KgResourceSubmission;
import com.aicourse.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识图谱控制器
 * 处理知识图谱相关的API请求，包括根节点、大模块、小模块、知识点等
 */
@RestController
@RequestMapping("/kg")
public class KnowledgeGraphController {

    @Autowired
    private KgRootService kgRootService;

    @Autowired
    private KgBigModuleService kgBigModuleService;

    @Autowired
    private KgSmallModuleService kgSmallModuleService;

    @Autowired
    private KgKnowledgePointService kgKnowledgePointService;

    @Autowired
    private StudyProgressService studyProgressService;

    @Autowired
    private KgResourceSubmissionService resourceSubmissionService;

    /**
     * 获取根节点列表
     * @return 所有根节点列表（带知识点数量）
     */
    @GetMapping("/roots")
    public Result<List<KgRoot>> getRoots() {
        List<KgRoot> roots = kgRootService.getAllWithCount();
        return Result.success(roots);
    }

    /**
     * 获取大模块列表
     * @param rootId 可选的根节点ID，用于筛选特定根节点下的大模块
     * @return 大模块列表
     */
    @GetMapping("/big-modules")
    public Result<List<KgBigModule>> getBigModules(
            @RequestParam(required = false) Long rootId) {
        List<KgBigModule> modules;
        if (rootId != null) {
            modules = kgBigModuleService.getByRootId(rootId);
        } else {
            modules = kgBigModuleService.getAllWithCount();
        }
        return Result.success(modules);
    }

    /**
     * 获取小模块列表
     * @param bigModuleId 大模块ID（可选）
     * @param userId 用户ID（可选，用于获取学习状态）
     * @return 小模块列表
     */
    @GetMapping("/small-modules")
    public Result<List<KgSmallModule>> getSmallModules(
            @RequestParam(required = false) Long bigModuleId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        List<KgSmallModule> modules;
        if (bigModuleId != null) {
            modules = kgSmallModuleService.getByBigModuleId(bigModuleId);
        } else if (userId != null) {
            modules = kgSmallModuleService.getAllWithStudyStatus(userId);
        } else {
            modules = kgSmallModuleService.getAllWithBigModuleName();
        }
        return Result.success(modules);
    }

    /**
     * 获取知识点列表
     * @param smallModuleId 小模块ID（可选）
     * @param userId 用户ID（可选，用于获取学习状态）
     * @return 知识点列表
     */
    @GetMapping("/knowledge-points")
    public Result<List<KgKnowledgePoint>> getKnowledgePoints(
            @RequestParam(required = false) Long smallModuleId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        List<KgKnowledgePoint> points;
        if (smallModuleId != null) {
            if (userId != null) {
                points = kgKnowledgePointService.getBySmallModuleIdWithStudyStatus(smallModuleId, userId);
            } else {
                points = kgKnowledgePointService.getBySmallModuleId(smallModuleId);
            }
        } else if (userId != null) {
            points = kgKnowledgePointService.getAllWithStudyStatus(userId);
        } else {
            points = kgKnowledgePointService.getAllWithModuleName();
        }
        return Result.success(points);
    }

    /**
     * 获取知识点详情
     * @param id 知识点ID
     * @param userId 用户ID（可选）
     * @return 包含知识点详情、关联知识点、模块进度的Map
     */
    @GetMapping("/knowledge-point/{id}")
    public Result<Map<String, Object>> getKnowledgePointDetail(
            @PathVariable Long id,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        KgKnowledgePoint point = kgKnowledgePointService.getDetailById(id, userId);
        if (point == null) {
            return Result.error("知识点不存在");
        }

        Map<String, Object> result = new HashMap<>();
        // 基础信息
        result.put("id", point.getId());
        result.put("name", point.getName());
        result.put("description", point.getDescription());
        result.put("content", point.getContent());
        result.put("videoUrl", point.getVideoUrl());
        result.put("codeExample", point.getCodeExample());
        result.put("difficulty", point.getDifficulty());
        result.put("estimatedTime", point.getEstimatedTime());
        result.put("smallModuleName", point.getSmallModuleName());
        result.put("bigModuleName", point.getBigModuleName());
        result.put("rootName", point.getRootName());
        result.put("studyStatus", point.getStudyStatus());
        result.put("resourceType", point.getResourceType());
        result.put("externalLinks", point.getExternalLinks());
        result.put("introduction", point.getIntroduction());
        result.put("evaluation", point.getEvaluation());

        // 获取关联知识点
        List<KgKnowledgePoint> relatedPoints = kgKnowledgePointService.getRelatedPoints(id, userId);
        result.put("relatedPoints", relatedPoints);

        // 获取模块进度
        if (userId != null && point.getSmallModuleId() != null) {
            Map<String, Integer> progress = studyProgressService.getModuleProgress(userId, point.getSmallModuleId());
            result.put("completedCount", progress.get("completed"));
            result.put("totalCount", progress.get("total"));
        } else {
            result.put("completedCount", 0);
            result.put("totalCount", 0);
        }

        return Result.success(result);
    }

    /**
     * 获取小模块详情
     * @param id 小模块ID
     * @param userId 用户ID（可选）
     * @return 小模块详情
     */
    @GetMapping("/small-module/{id}")
    public Result<KgSmallModule> getSmallModuleDetail(
            @PathVariable Long id,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        KgSmallModule module = kgSmallModuleService.getDetailById(id, userId);
        if (module == null) {
            return Result.error("模块不存在");
        }
        return Result.success(module);
    }

    /**
     * 标记模块或知识点为已学习
     * @param moduleId 模块ID
     * @param knowledgePointId 知识点ID（可选，指定则只标记知识点）
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/mark-learned/{moduleId}")
    public Result<Void> markAsLearned(
            @PathVariable Long moduleId,
            @RequestParam(required = false) Long knowledgePointId,
            @RequestAttribute("userId") Long userId) {
        boolean success;
        if (knowledgePointId != null) {
            success = studyProgressService.markKnowledgePointLearned(userId, knowledgePointId);
        } else {
            success = studyProgressService.markAsLearned(userId, moduleId);
        }
        if (success) {
            return Result.success("标记成功", null);
        }
        return Result.error("标记失败");
    }

    /**
     * 获取知识图谱完整数据
     * @param userId 用户ID（可选，用于获取学习状态）
     * @return 包含所有层级节点和边的完整图谱数据
     */
    @GetMapping("/graph-data")
    public Result<Map<String, Object>> getGraphData(
            @RequestAttribute(value = "userId", required = false) Long userId) {
        Map<String, Object> graphData = new HashMap<>();

        // 获取所有根节点
        List<KgRoot> roots = kgRootService.getAllWithCount();
        // 获取所有大模块
        List<KgBigModule> bigModules = kgBigModuleService.getAllWithCount();

        List<KgSmallModule> smallModules;
        List<KgKnowledgePoint> knowledgePoints;

        if (userId != null) {
            // 已登录用户获取带学习状态的模块和知识点
            smallModules = kgSmallModuleService.getAllWithStudyStatus(userId);
            knowledgePoints = kgKnowledgePointService.getAllWithStudyStatus(userId);
        } else {
            smallModules = kgSmallModuleService.getAllWithBigModuleName();
            knowledgePoints = kgKnowledgePointService.getAllWithModuleName();
        }

        graphData.put("roots", roots);
        graphData.put("bigModules", bigModules);
        graphData.put("smallModules", smallModules);
        graphData.put("knowledgePoints", knowledgePoints);

        return Result.success(graphData);
    }

    /**
     * 更新知识点排序
     * @param ids 按顺序排列的知识点ID列表
     * @return 操作结果
     */
    @PostMapping("/knowledge-points/order")
    public Result<Void> updateKnowledgePointOrder(@RequestBody List<Long> ids) {
        kgKnowledgePointService.updateOrder(ids);
        return Result.success();
    }

    /**
     * 标记单个知识点为已学习
     * @param id 知识点ID
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/knowledge-point/{id}/learn")
    public Result<Void> markKnowledgePointLearned(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        boolean success = studyProgressService.markKnowledgePointLearned(userId, id);
        if (success) {
            return Result.success("标记成功", null);
        }
        return Result.error("标记失败");
    }

    /**
     * 提交知识点学习资源
     * @param submission 资源提交信息
     * @param userId 用户ID
     * @param userName 用户名（可选）
     * @return 提交结果
     */
    @PostMapping("/resource-submission")
    public Result<Void> submitResource(
            @RequestBody KgResourceSubmission submission,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute(value = "userName", required = false) String userName) {
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = resourceSubmissionService.submitResource(userId, userName, submission);
        if (success) {
            return Result.success("提交成功，等待管理员审核", null);
        }
        return Result.error("提交失败");
    }

    /**
     * 获取知识点已审核通过的资源
     * @param knowledgePointId 知识点ID
     * @return 已通过的资源列表
     */
    @GetMapping("/resource-submission/approved/{knowledgePointId}")
    public Result<List<KgResourceSubmission>> getApprovedResources(@PathVariable Long knowledgePointId) {
        List<KgResourceSubmission> resources = resourceSubmissionService.getApprovedByKnowledgePointId(knowledgePointId);
        return Result.success(resources);
    }

    /**
     * 获取待审核的资源提交列表（管理员接口）
     * @return 待审核的资源列表
     */
    @GetMapping("/resource-submission/pending")
    public Result<List<KgResourceSubmission>> getPendingSubmissions() {
        List<KgResourceSubmission> submissions = resourceSubmissionService.getByStatus(0);
        return Result.success(submissions);
    }

    /**
     * 审核资源提交（管理员接口）
     * @param id 提交记录ID
     * @param status 审核状态（1通过，2拒绝）
     * @param comment 审核意见（可选）
     * @param userId 管理员用户ID
     * @param userName 管理员用户名（可选）
     * @return 审核结果
     */
    @PostMapping("/resource-submission/{id}/review")
    public Result<Void> reviewResource(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String comment,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute(value = "userName", required = false) String userName) {
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean success = resourceSubmissionService.reviewResource(userId, userName, id, status, comment);
        if (success) {
            return Result.success("审核完成", null);
        }
        return Result.error("审核失败");
    }
}