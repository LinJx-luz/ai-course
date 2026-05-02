package com.aicourse.service.impl;

import com.aicourse.entity.AssessmentCategory;
import com.aicourse.mapper.AssessmentCategoryMapper;
import com.aicourse.service.AssessmentCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 评测分类服务实现类
 * 处理能力评测分类相关的业务逻辑，包括获取雷达图数据、评测概览等
 */
@Service
public class AssessmentCategoryServiceImpl extends ServiceImpl<AssessmentCategoryMapper, AssessmentCategory> implements AssessmentCategoryService {

    @Autowired
    private AssessmentCategoryMapper assessmentCategoryMapper;

    /**
     * 获取用户评测分类（带分数）
     * @param userId 用户ID
     * @return 评测分类列表，包含用户的分数和排名信息
     */
    @Override
    public List<AssessmentCategory> getCategoriesWithScore(Long userId) {
        return assessmentCategoryMapper.getCategoriesWithScore(userId);
    }

    /**
     * 获取雷达图数据
     * @param userId 用户ID
     * @return 包含能力名称、能力代码、最大值、用户得分的列表
     */
    @Override
    public List<Map<String, Object>> getRadarData(Long userId) {
        // 获取用户已评测的分类
        List<AssessmentCategory> categories = getCategoriesWithScore(userId);
        List<Map<String, Object>> radarData = new ArrayList<>();

        // 将分类数据转换为雷达图所需格式
        for (AssessmentCategory category : categories) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", category.getName());      // 能力名称
            item.put("code", category.getCode());      // 能力代码
            item.put("max", 100);                      // 最大值固定为100

            // 计算得分百分比
            BigDecimal score = category.getScore();
            BigDecimal maxScore = category.getMaxScore();

            double value = 0;
            if (score != null && maxScore != null && maxScore.compareTo(BigDecimal.ZERO) > 0) {
                // 得分 = (实际分数 / 满分) * 100
                value = score.multiply(new BigDecimal(100)).divide(maxScore, 2, RoundingMode.HALF_UP).doubleValue();
            }
            item.put("value", value);

            radarData.add(item);
        }

        // 如果用户没有评测数据，返回所有分类的空数据（用于显示雷达图框架）
        if (radarData.isEmpty()) {
            List<AssessmentCategory> allCategories = this.list();
            for (AssessmentCategory category : allCategories) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", category.getName());
                item.put("code", category.getCode());
                item.put("max", 100);
                item.put("value", 0);  // 未评测的分类显示为0
                radarData.add(item);
            }
        }

        return radarData;
    }

    /**
     * 获取用户评测概览
     * @param userId 用户ID
     * @return 包含评测分类列表和平均分的Map
     */
    @Override
    public Map<String, Object> getUserAssessmentOverview(Long userId) {
        Map<String, Object> result = new HashMap<>();

        // 获取用户已评测的分类
        List<AssessmentCategory> categories = getCategoriesWithScore(userId);
        result.put("categories", categories);

        // 计算平均分
        BigDecimal totalScore = BigDecimal.ZERO;
        int count = 0;
        for (AssessmentCategory category : categories) {
            if (category.getScore() != null) {
                totalScore = totalScore.add(category.getScore());
                count++;
            }
        }

        // 计算平均分数
        if (count > 0) {
            result.put("averageScore", totalScore.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
        } else {
            result.put("averageScore", BigDecimal.ZERO);
        }

        return result;
    }
}