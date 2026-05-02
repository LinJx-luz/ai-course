package com.aicourse.service;

import com.aicourse.entity.AssessmentCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface AssessmentCategoryService extends IService<AssessmentCategory> {

    List<AssessmentCategory> getCategoriesWithScore(Long userId);

    List<Map<String, Object>> getRadarData(Long userId);

    Map<String, Object> getUserAssessmentOverview(Long userId);
}
