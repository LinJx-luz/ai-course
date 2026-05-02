package com.aicourse.service.impl;

import com.aicourse.entity.AssessmentCategory;
import com.aicourse.entity.AssessmentRanking;
import com.aicourse.entity.AssessmentSummary;
import com.aicourse.mapper.AssessmentCategoryMapper;
import com.aicourse.mapper.AssessmentRankingMapper;
import com.aicourse.mapper.AssessmentSummaryMapper;
import com.aicourse.service.AssessmentRankingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评测排名服务实现类
 * 处理能力评测排名相关的业务逻辑，包括获取排行榜、计算排名、百分位数等
 */
@Service
public class AssessmentRankingServiceImpl extends ServiceImpl<AssessmentRankingMapper, AssessmentRanking> implements AssessmentRankingService {

    @Autowired
    private AssessmentRankingMapper assessmentRankingMapper;

    @Autowired
    private AssessmentSummaryMapper assessmentSummaryMapper;

    @Autowired
    private AssessmentCategoryMapper assessmentCategoryMapper;

    /**
     * 获取排行榜前几名
     * @param period 统计周期（如"all"表示全部）
     * @param limit 返回数量限制
     * @return 排名列表
     */
    @Override
    public List<AssessmentRanking> getTopRankings(String period, int limit) {
        return assessmentRankingMapper.getTopRankings(period, limit);
    }

    /**
     * 获取指定用户的排名信息
     * @param userId 用户ID
     * @param period 统计周期
     * @return 用户的排名信息
     */
    @Override
    public AssessmentRanking getUserRanking(Long userId, String period) {
        return assessmentRankingMapper.getUserRanking(userId, period);
    }

    /**
     * 更新指定用户的排名
     * 根据用户在各评测分类的得分，计算加权总分并更新排名
     * @param userId 用户ID
     */
    @Override
    public void updateRanking(Long userId) {
        // 获取所有评测分类
        List<AssessmentCategory> categories = assessmentCategoryMapper.selectList(
                new LambdaQueryWrapper<AssessmentCategory>().eq(AssessmentCategory::getStatus, 1));

        // 计算加权总分
        BigDecimal totalWeightedScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (AssessmentCategory category : categories) {
            // 获取用户在当前分类的得分
            AssessmentSummary summary = assessmentSummaryMapper.selectOne(
                    new LambdaQueryWrapper<AssessmentSummary>()
                            .eq(AssessmentSummary::getUserId, userId)
                            .eq(AssessmentSummary::getCategoryId, category.getId()));

            // 累加加权得分
            if (summary != null && summary.getTotalScore() != null) {
                BigDecimal weightedScore = summary.getTotalScore().multiply(category.getWeight());
                totalWeightedScore = totalWeightedScore.add(weightedScore);
            }
            totalWeight = totalWeight.add(category.getWeight());
        }

        // 计算最终得分（加权平均）
        BigDecimal finalScore = BigDecimal.ZERO;
        if (totalWeight.compareTo(BigDecimal.ZERO) > 0) {
            finalScore = totalWeightedScore.divide(totalWeight, 2, RoundingMode.HALF_UP);
        }

        // 获取或创建排名记录
        AssessmentRanking ranking = getOne(new LambdaQueryWrapper<AssessmentRanking>()
                .eq(AssessmentRanking::getUserId, userId)
                .eq(AssessmentRanking::getAssessPeriod, "all"));

        if (ranking == null) {
            ranking = new AssessmentRanking();
            ranking.setUserId(userId);
            ranking.setAssessPeriod("all");
        }

        // 更新排名得分和周期
        ranking.setTotalScore(finalScore);
        ranking.setPeriodStart(LocalDate.of(2024, 1, 1));
        ranking.setPeriodEnd(LocalDate.now());

        // 保存排名记录
        saveOrUpdate(ranking);

        // 更新所有用户的排名
        updateAllRankings();
    }

    /**
     * 更新所有用户的排名
     * 按总分降序排列，为每个用户设置排名序号和总人数
     */
    private void updateAllRankings() {
        // 获取所有排名记录，按总分降序排列
        List<AssessmentRanking> rankings = list(new LambdaQueryWrapper<AssessmentRanking>()
                .eq(AssessmentRanking::getAssessPeriod, "all")
                .orderByDesc(AssessmentRanking::getTotalScore));

        // 为每个用户设置排名
        for (int i = 0; i < rankings.size(); i++) {
            AssessmentRanking r = rankings.get(i);
            r.setOverallRank(i + 1);      // 排名从1开始
            r.setTotalUsers(rankings.size());  // 设置总人数
            updateById(r);
        }
    }

    /**
     * 获取排名概览
     * 包含排行榜和用户的百分位数信息
     * @param userId 用户ID
     * @return 包含Top10排行榜、用户排名和百分位数的Map
     */
    @Override
    public Map<String, Object> getRankingOverview(Long userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取Top10排行榜
            List<AssessmentRanking> top10 = getTopRankings("all", 10);
            result.put("topRankings", top10);
        } catch (Exception e) {
            result.put("topRankings", new java.util.ArrayList<>());
        }

        try {
            // 获取用户排名
            AssessmentRanking userRanking = getUserRanking(userId, "all");
            result.put("userRanking", userRanking);

            // 计算百分位数（击败了百分之多少的用户）
            if (userRanking != null) {
                result.put("percentile", calculatePercentile(userRanking));
            } else {
                result.put("percentile", "0");
            }
        } catch (Exception e) {
            result.put("userRanking", null);
            result.put("percentile", "0");
        }

        return result;
    }

    /**
     * 计算百分位数
     * @param ranking 用户的排名信息
     * @return 百分位数字符串（如"85"表示击败了85%的用户）
     */
    private String calculatePercentile(AssessmentRanking ranking) {
        // 如果没有排名信息，返回0
        if (ranking.getOverallRank() == null || ranking.getTotalUsers() == null || ranking.getTotalUsers() == 0) {
            return "0";
        }
        // 计算公式：100 - (排名 * 100 / 总人数)
        int percentile = 100 - (ranking.getOverallRank() * 100 / ranking.getTotalUsers());
        return String.valueOf(Math.max(0, percentile));  // 确保返回值不小于0
    }
}