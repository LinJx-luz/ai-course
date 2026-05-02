package com.aicourse.service;

import com.aicourse.entity.AssessmentRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

public interface AssessmentRecordService extends IService<AssessmentRecord> {

    void recordScore(Long userId, Long categoryId, Long itemId, BigDecimal score, BigDecimal maxScore, String source, Long sourceId);

    void recalculateCategoryScore(Long userId, Long categoryId);
}
