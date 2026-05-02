package com.aicourse.service;

import com.aicourse.entity.AssessmentSummary;
import com.baomidou.mybatisplus.extension.service.IService;

public interface AssessmentSummaryService extends IService<AssessmentSummary> {

    void updateSummary(Long userId, Long categoryId);

    String calculateLevel(java.math.BigDecimal score);
}
