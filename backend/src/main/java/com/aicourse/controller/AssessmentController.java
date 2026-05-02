package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.AssessmentCategory;
import com.aicourse.entity.AssessmentItem;
import com.aicourse.entity.AssessmentRanking;
import com.aicourse.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 能力评测控制器
 * 处理能力评测相关的API请求，包括雷达图数据、评测分类、排行榜等
 */
@RestController
@RequestMapping("/assessment")
public class AssessmentController {

    @Autowired
    private AssessmentCategoryService assessmentCategoryService;

    @Autowired
    private AssessmentItemService assessmentItemService;

    @Autowired
    private AssessmentRecordService assessmentRecordService;

    @Autowired
    private AssessmentRankingService assessmentRankingService;

    /**
     * 获取评测概览
     * 包含雷达图数据、评测汇总和排名信息
     * @param userId 用户ID（从拦截器获取，可为空）
     * @return 包含雷达图数据、评测汇总和排名信息的Map
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(@RequestAttribute(value = "userId", required = false) Long userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (userId != null) {
                // 获取雷达图数据
                try {
                    List<Map<String, Object>> radarData = assessmentCategoryService.getRadarData(userId);
                    result.put("radarData", radarData);
                } catch (Exception e) {
                    result.put("radarData", new ArrayList<>());
                }

                // 获取用户评测汇总
                try {
                    Map<String, Object> assessmentOverview = assessmentCategoryService.getUserAssessmentOverview(userId);
                    result.put("assessment", assessmentOverview);
                } catch (Exception e) {
                    result.put("assessment", new HashMap<>());
                }

                // 获取排名概览
                try {
                    Map<String, Object> rankingOverview = assessmentRankingService.getRankingOverview(userId);
                    result.put("ranking", rankingOverview);
                } catch (Exception e) {
                    result.put("ranking", new HashMap<>());
                }
            } else {
                // 未登录用户返回空数据
                result.put("radarData", new ArrayList<>());
                result.put("assessment", new HashMap<>());
                result.put("ranking", new HashMap<>());
            }
        } catch (Exception e) {
            result.put("radarData", new ArrayList<>());
            result.put("assessment", new HashMap<>());
            result.put("ranking", new HashMap<>());
        }

        return Result.success(result);
    }

    /**
     * 获取评测分类列表
     * @param userId 用户ID（可为空）
     * @return 评测分类列表
     */
    @GetMapping("/categories")
    public Result<List<AssessmentCategory>> getCategories(@RequestAttribute(value = "userId", required = false) Long userId) {
        List<AssessmentCategory> categories;
        if (userId != null) {
            // 已登录用户获取带分数的分类
            categories = assessmentCategoryService.getCategoriesWithScore(userId);
        } else {
            // 未登录用户获取所有分类
            categories = assessmentCategoryService.list();
        }
        return Result.success(categories);
    }

    /**
     * 获取指定分类下的评测项
     * @param id 分类ID
     * @return 评测项列表
     */
    @GetMapping("/category/{id}/items")
    public Result<List<AssessmentItem>> getCategoryItems(@PathVariable Long id) {
        List<AssessmentItem> items = assessmentItemService.getByCategoryId(id);
        return Result.success(items);
    }

    /**
     * 获取所有评测项
     * @return 所有评测项列表
     */
    @GetMapping("/items")
    public Result<List<AssessmentItem>> getAllItems() {
        List<AssessmentItem> items = assessmentItemService.getAllWithCategoryName();
        return Result.success(items);
    }

    /**
     * 获取雷达图数据
     * @param userId 用户ID
     * @return 雷达图数据列表
     */
    @GetMapping("/radar")
    public Result<List<Map<String, Object>>> getRadarData(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> radarData = assessmentCategoryService.getRadarData(userId);
        return Result.success(radarData);
    }

    /**
     * 获取排行榜
     * @param userId 用户ID
     * @param period 统计周期（默认all）
     * @return 包含排行榜和用户排名的Map
     */
    @GetMapping("/ranking")
    public Result<Map<String, Object>> getRanking(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "all") String period) {
        Map<String, Object> result = new HashMap<>();

        // 获取Top10排行榜
        List<AssessmentRanking> topRankings = assessmentRankingService.getTopRankings(period, 10);
        result.put("topRankings", topRankings);

        // 获取当前用户排名
        AssessmentRanking userRanking = assessmentRankingService.getUserRanking(userId, period);
        result.put("userRanking", userRanking);

        return Result.success(result);
    }

    /**
     * 获取评测详情
     * @param userId 用户ID
     * @return 包含分类、评测项和排名的完整评测详情
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> getDetail(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();

        // 获取用户评测分类（带分数）
        List<AssessmentCategory> categories = assessmentCategoryService.getCategoriesWithScore(userId);
        result.put("categories", categories);

        // 获取每个分类下的评测项
        Map<Long, List<AssessmentItem>> categoryItems = new HashMap<>();
        for (AssessmentCategory category : categories) {
            List<AssessmentItem> items = assessmentItemService.getByCategoryId(category.getId());
            categoryItems.put(category.getId(), items);
        }
        result.put("categoryItems", categoryItems);

        // 获取排名概览
        Map<String, Object> rankingOverview = assessmentRankingService.getRankingOverview(userId);
        result.put("ranking", rankingOverview);

        return Result.success(result);
    }

    /**
     * 刷新评测数据
     * 根据用户最新的评测记录重新计算排名
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/refresh")
    public Result<Void> refreshAssessment(@RequestAttribute("userId") Long userId) {
        assessmentRankingService.updateRanking(userId);
        return Result.success("评测数据已更新", null);
    }
}