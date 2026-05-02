package com.aicourse.service.impl;

import com.aicourse.entity.Quiz;
import com.aicourse.entity.QuizAnswer;
import com.aicourse.entity.QuizQuestion;
import com.aicourse.entity.QuizRecord;
import com.aicourse.mapper.QuizAnswerMapper;
import com.aicourse.mapper.QuizMapper;
import com.aicourse.mapper.QuizQuestionMapper;
import com.aicourse.mapper.QuizRecordMapper;
import com.aicourse.service.QuizService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class QuizServiceImpl extends ServiceImpl<QuizMapper, Quiz> implements QuizService {

    @Autowired
    private QuizMapper quizMapper;

    @Autowired
    private QuizQuestionMapper questionMapper;

    @Autowired
    private QuizRecordMapper recordMapper;

    @Autowired
    private QuizAnswerMapper answerMapper;

    @Override
    public List<Quiz> getAllWithInfo() {
        return quizMapper.selectAllWithInfo();
    }

    @Override
    public List<QuizQuestion> getQuestionsByQuizId(Long quizId) {
        return questionMapper.selectList(
                new LambdaQueryWrapper<QuizQuestion>()
                        .eq(QuizQuestion::getQuizId, quizId)
                        .orderByAsc(QuizQuestion::getOrderNum));
    }

    @Override
    @Transactional
    public Map<String, Object> submitQuiz(Long quizId, Long userId, Map<Long, String> answers) {
        Quiz quiz = getById(quizId);
        if (quiz == null) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "测验不存在");
            return errorResult;
        }

        List<QuizQuestion> questions = getQuestionsByQuizId(quizId);
        int correctCount = 0;
        int totalScore = 0;

        QuizRecord record = new QuizRecord();
        record.setUserId(userId);
        record.setQuizId(quizId);
        record.setTotalScore(quiz.getTotalScore());
        record.setTotalCount(questions.size());
        record.setSubmitTime(LocalDateTime.now());

        for (QuizQuestion question : questions) {
            String userAnswer = answers.get(question.getId());
            boolean isCorrect = question.getAnswer().equals(userAnswer);

            if (isCorrect) {
                correctCount++;
                totalScore += question.getScore();
            }

            QuizAnswer answer = new QuizAnswer();
            answer.setRecordId(record.getId());
            answer.setQuestionId(question.getId());
            answer.setUserAnswer(userAnswer);
            answer.setIsCorrect(isCorrect ? 1 : 0);
            answerMapper.insert(answer);
        }

        record.setScore(totalScore);
        record.setCorrectCount(correctCount);
        recordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("score", totalScore);
        result.put("totalScore", quiz.getTotalScore());
        result.put("correctCount", correctCount);
        result.put("totalCount", questions.size());
        result.put("recordId", record.getId());

        return result;
    }

    @Override
    public List<QuizRecord> getUserRecords(Long userId) {
        List<QuizRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<QuizRecord>()
                        .eq(QuizRecord::getUserId, userId)
                        .orderByDesc(QuizRecord::getSubmitTime));

        for (QuizRecord record : records) {
            Quiz quiz = getById(record.getQuizId());
            if (quiz != null) {
                record.setQuizTitle(quiz.getTitle());
            }
        }

        return records;
    }

    @Override
    public Map<String, Object> getRecordDetail(Long recordId, Long userId) {
        QuizRecord record = recordMapper.selectOne(
                new LambdaQueryWrapper<QuizRecord>()
                        .eq(QuizRecord::getId, recordId)
                        .eq(QuizRecord::getUserId, userId));

        if (record == null) {
            return null;
        }

        List<QuizAnswer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<QuizAnswer>()
                        .eq(QuizAnswer::getRecordId, recordId));

        List<QuizQuestion> questions = getQuestionsByQuizId(record.getQuizId());

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("answers", answers);
        result.put("questions", questions);

        return result;
    }
}
