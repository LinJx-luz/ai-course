package com.aicourse.service.impl;

import com.aicourse.entity.AssessmentSummary;
import com.aicourse.mapper.AssessmentRecordMapper;
import com.aicourse.mapper.AssessmentSummaryMapper;
import com.aicourse.service.AssessmentSummaryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class AssessmentSummaryServiceImpl extends ServiceImpl<AssessmentSummaryMapper, AssessmentSummary> implements AssessmentSummaryService {

    @Autowired
    private AssessmentSummaryMapper assessmentSummaryMapper;

    @Autowired
    private AssessmentRecordMapper assessmentRecordMapper;

    @Override
    public void updateSummary(Long userId, Long categoryId) {
        AssessmentSummary summary = getOne(new LambdaQueryWrapper<AssessmentSummary>()
                .eq(AssessmentSummary::getUserId, userId)
                .eq(AssessmentSummary::getCategoryId, categoryId));

        if (summary == null) {
            summary = new AssessmentSummary();
            summary.setUserId(userId);
            summary.setCategoryId(categoryId);
        }

        BigDecimal totalScore = calculateCategoryTotalScore(userId, categoryId);
        summary.setTotalScore(totalScore);
        summary.setMaxScore(new BigDecimal(100));
        summary.setLevel(calculateLevel(totalScore));

        Integer rank = assessmentSummaryMapper.getRankByScore(categoryId, totalScore);
        summary.setRankInCategory(rank != null ? rank : 1);

        Long totalUsers = count(new LambdaQueryWrapper<AssessmentSummary>()
                .eq(AssessmentSummary::getCategoryId, categoryId));
        summary.setTotalUsers(totalUsers != null ? totalUsers.intValue() : 0);

        assessmentSummaryMapper.insertOrUpdate(summary);
    }

    @Override
    public String calculateLevel(BigDecimal score) {
        if (score == null) {
            return "E";
        }
        int scoreValue = score.intValue();
        if (scoreValue >= 90) {
            return "A";
        } else if (scoreValue >= 80) {
            return "B";
        } else if (scoreValue >= 70) {
            return "C";
        } else if (scoreValue >= 60) {
            return "D";
        } else {
            return "E";
        }
    }

    private BigDecimal calculateCategoryTotalScore(Long userId, Long categoryId) {
        List<Object> records = assessmentRecordMapper.selectObjs(
                new LambdaQueryWrapper<com.aicourse.entity.AssessmentRecord>()
                        .select(com.aicourse.entity.AssessmentRecord::getScore)
                        .eq(com.aicourse.entity.AssessmentRecord::getUserId, userId)
                        .eq(com.aicourse.entity.AssessmentRecord::getCategoryId, categoryId));

        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        for (Object obj : records) {
            if (obj != null) {
                total = total.add((BigDecimal) obj);
                count++;
            }
        }

        if (count > 0) {
            return total.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
