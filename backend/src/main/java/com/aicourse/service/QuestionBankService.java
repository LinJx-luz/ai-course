package com.aicourse.service;

import com.aicourse.entity.QuestionBank;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface QuestionBankService extends IService<QuestionBank> {

    List<QuestionBank> getAllWithCategoryName();

    List<QuestionBank> getRandomQuestions(Long categoryId, String type, int limit);

    int countByCategoryAndType(Long categoryId, String type);

    List<QuestionBank> getByCategoryId(Long categoryId);
}
