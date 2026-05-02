package com.aicourse.service.impl;

import com.aicourse.entity.AssessmentItem;
import com.aicourse.entity.AssessmentRecord;
import com.aicourse.mapper.AssessmentItemMapper;
import com.aicourse.mapper.AssessmentRecordMapper;
import com.aicourse.service.AssessmentRecordService;
import com.aicourse.service.AssessmentSummaryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class AssessmentRecordServiceImpl extends ServiceImpl<AssessmentRecordMapper, AssessmentRecord> implements AssessmentRecordService {

    @Autowired
    private AssessmentRecordMapper assessmentRecordMapper;

    @Autowired
    private AssessmentItemMapper assessmentItemMapper;

    @Autowired
    private AssessmentSummaryService assessmentSummaryService;

    @Override
    public void recordScore(Long userId, Long categoryId, Long itemId, BigDecimal score, BigDecimal maxScore, String source, Long sourceId) {
        if (itemId == null) {
            AssessmentItem defaultItem = assessmentItemMapper.selectOne(
                    new LambdaQueryWrapper<AssessmentItem>()
                            .eq(AssessmentItem::getCategoryId, categoryId)
                            .orderByAsc(AssessmentItem::getSortOrder)
                            .last("LIMIT 1"));
            if (defaultItem != null) {
                itemId = defaultItem.getId();
            } else {
                return;
            }
        }

        AssessmentRecord record = getOne(new LambdaQueryWrapper<AssessmentRecord>()
                .eq(AssessmentRecord::getUserId, userId)
                .eq(AssessmentRecord::getItemId, itemId)
                .eq(AssessmentRecord::getSource, source)
                .eq(sourceId != null, AssessmentRecord::getSourceId, sourceId));

        if (record == null) {
            record = new AssessmentRecord();
            record.setUserId(userId);
            record.setCategoryId(categoryId);
            record.setItemId(itemId);
            record.setSource(source);
            record.setSourceId(sourceId);
        }

        record.setScore(score);
        record.setMaxScore(maxScore != null ? maxScore : new BigDecimal(100));

        saveOrUpdate(record);

        recalculateCategoryScore(userId, categoryId);
    }

    @Override
    public void recalculateCategoryScore(Long userId, Long categoryId) {
        List<AssessmentItem> items = assessmentItemMapper.getByCategoryId(categoryId);
        if (items.isEmpty()) {
            return;
        }

        BigDecimal totalWeightedScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (AssessmentItem item : items) {
            AssessmentRecord record = getOne(new LambdaQueryWrapper<AssessmentRecord>()
                    .eq(AssessmentRecord::getUserId, userId)
                    .eq(AssessmentRecord::getItemId, item.getId())
                    .orderByDesc(AssessmentRecord::getCreateTime)
                    .last("LIMIT 1"));

            if (record != null && record.getScore() != null) {
                BigDecimal normalizedScore = record.getScore()
                        .multiply(new BigDecimal(100))
                        .divide(record.getMaxScore(), 4, RoundingMode.HALF_UP);
                
                BigDecimal weightedScore = normalizedScore.multiply(item.getWeight());
                totalWeightedScore = totalWeightedScore.add(weightedScore);
            }
            
            totalWeight = totalWeight.add(item.getWeight());
        }

        BigDecimal categoryScore = BigDecimal.ZERO;
        if (totalWeight.compareTo(BigDecimal.ZERO) > 0) {
            categoryScore = totalWeightedScore.divide(totalWeight, 2, RoundingMode.HALF_UP);
        }

        assessmentSummaryService.updateSummary(userId, categoryId);
    }
}
