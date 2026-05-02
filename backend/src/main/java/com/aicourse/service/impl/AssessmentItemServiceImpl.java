package com.aicourse.service.impl;

import com.aicourse.entity.AssessmentItem;
import com.aicourse.mapper.AssessmentItemMapper;
import com.aicourse.service.AssessmentItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssessmentItemServiceImpl extends ServiceImpl<AssessmentItemMapper, AssessmentItem> implements AssessmentItemService {

    @Autowired
    private AssessmentItemMapper assessmentItemMapper;

    @Override
    public List<AssessmentItem> getByCategoryId(Long categoryId) {
        return assessmentItemMapper.getByCategoryId(categoryId);
    }

    @Override
    public List<AssessmentItem> getAllWithCategoryName() {
        return assessmentItemMapper.getAllWithCategoryName();
    }
}
