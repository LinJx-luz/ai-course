package com.aicourse.service;

import com.aicourse.entity.AssessmentItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface AssessmentItemService extends IService<AssessmentItem> {

    List<AssessmentItem> getByCategoryId(Long categoryId);

    List<AssessmentItem> getAllWithCategoryName();
}
