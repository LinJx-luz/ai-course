package com.aicourse.service;

import com.aicourse.entity.Quiz;
import com.aicourse.entity.QuizQuestion;
import com.aicourse.entity.QuizRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface QuizService extends IService<Quiz> {
    List<Quiz> getAllWithInfo();
    List<QuizQuestion> getQuestionsByQuizId(Long quizId);
    Map<String, Object> submitQuiz(Long quizId, Long userId, Map<Long, String> answers);
    List<QuizRecord> getUserRecords(Long userId);
    Map<String, Object> getRecordDetail(Long recordId, Long userId);
}
