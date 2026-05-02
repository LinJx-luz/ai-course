package com.aicourse.service.impl;

import com.aicourse.entity.QuestionBank;
import com.aicourse.mapper.QuestionBankMapper;
import com.aicourse.service.QuestionBankService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionBankServiceImpl extends ServiceImpl<QuestionBankMapper, QuestionBank> implements QuestionBankService {

    @Autowired
    private QuestionBankMapper questionBankMapper;

    @Override
    public List<QuestionBank> getAllWithCategoryName() {
        return questionBankMapper.getAllWithCategoryName();
    }

    @Override
    public List<QuestionBank> getRandomQuestions(Long categoryId, String type, int limit) {
        return questionBankMapper.getRandomQuestions(categoryId, type, limit);
    }

    @Override
    public int countByCategoryAndType(Long categoryId, String type) {
        return questionBankMapper.countByCategoryAndType(categoryId, type);
    }

    @Override
    public List<QuestionBank> getByCategoryId(Long categoryId) {
        return list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QuestionBank>()
                .eq(QuestionBank::getCategoryId, categoryId)
                .eq(QuestionBank::getStatus, 1)
                .orderByAsc(QuestionBank::getQuestionType)
                .orderByAsc(QuestionBank::getId));
    }
}
