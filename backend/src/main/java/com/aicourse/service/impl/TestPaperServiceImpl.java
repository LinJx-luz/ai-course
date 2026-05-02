package com.aicourse.service.impl;

import com.aicourse.entity.QuestionBank;
import com.aicourse.entity.TestAnswer;
import com.aicourse.entity.TestPaper;
import com.aicourse.mapper.QuestionBankMapper;
import com.aicourse.mapper.TestAnswerMapper;
import com.aicourse.mapper.TestPaperMapper;
import com.aicourse.service.AssessmentRecordService;
import com.aicourse.service.QuestionBankService;
import com.aicourse.service.TestPaperService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TestPaperServiceImpl extends ServiceImpl<TestPaperMapper, TestPaper> implements TestPaperService {

    @Autowired
    private TestPaperMapper testPaperMapper;

    @Autowired
    private TestAnswerMapper testAnswerMapper;

    @Autowired
    private QuestionBankMapper questionBankMapper;

    @Autowired
    private QuestionBankService questionBankService;

    @Autowired
    private AssessmentRecordService assessmentRecordService;

    @Override
    @Transactional
    public TestPaper createPaper(Long userId, Long categoryId, int choiceCount, int judgeCount, int essayCount) {
        TestPaper paper = new TestPaper();
        paper.setUserId(userId);
        paper.setCategoryId(categoryId);
        paper.setPaperNo("TEST" + System.currentTimeMillis());
        paper.setTotalScore(BigDecimal.ZERO);
        paper.setEarnedScore(BigDecimal.ZERO);
        paper.setChoiceCount(choiceCount);
        paper.setJudgeCount(judgeCount);
        paper.setEssayCount(essayCount);
        paper.setStatus(0);
        paper.setStartTime(LocalDateTime.now());
        paper.setDuration(0);
        
        save(paper);

        List<QuestionBank> choiceQuestions = questionBankService.getRandomQuestions(categoryId, "choice", choiceCount);
        List<QuestionBank> judgeQuestions = questionBankService.getRandomQuestions(categoryId, "judge", judgeCount);
        List<QuestionBank> essayQuestions = questionBankService.getRandomQuestions(categoryId, "essay", essayCount);

        BigDecimal totalScore = BigDecimal.ZERO;
        List<TestAnswer> answers = new ArrayList<>();

        for (QuestionBank q : choiceQuestions) {
            TestAnswer answer = new TestAnswer();
            answer.setPaperId(paper.getId());
            answer.setQuestionId(q.getId());
            answer.setEarnedScore(BigDecimal.ZERO);
            answers.add(answer);
            totalScore = totalScore.add(new BigDecimal(q.getScore()));
        }

        for (QuestionBank q : judgeQuestions) {
            TestAnswer answer = new TestAnswer();
            answer.setPaperId(paper.getId());
            answer.setQuestionId(q.getId());
            answer.setEarnedScore(BigDecimal.ZERO);
            answers.add(answer);
            totalScore = totalScore.add(new BigDecimal(q.getScore()));
        }

        for (QuestionBank q : essayQuestions) {
            TestAnswer answer = new TestAnswer();
            answer.setPaperId(paper.getId());
            answer.setQuestionId(q.getId());
            answer.setEarnedScore(BigDecimal.ZERO);
            answers.add(answer);
            totalScore = totalScore.add(new BigDecimal(q.getScore()));
        }

        for (TestAnswer answer : answers) {
            testAnswerMapper.insert(answer);
        }

        paper.setTotalScore(totalScore);
        updateById(paper);

        return paper;
    }

    @Override
    public TestPaper getPaperWithAnswers(Long paperId) {
        TestPaper paper = getById(paperId);
        if (paper != null) {
            List<Map<String, Object>> answers = testAnswerMapper.getAnswersWithQuestion(paperId);
            List<Map<String, Object>> questions = new ArrayList<>();
            
            for (Map<String, Object> answer : answers) {
                Map<String, Object> item = new HashMap<>();
                item.put("answerId", answer.get("id"));
                item.put("questionId", answer.get("question_id"));
                item.put("userAnswer", answer.get("user_answer"));
                item.put("isCorrect", answer.get("is_correct"));
                item.put("earnedScore", answer.get("earned_score"));
                item.put("comment", answer.get("comment"));
                item.put("content", answer.get("content"));
                item.put("options", answer.get("options"));
                item.put("questionType", answer.get("questionType"));
                item.put("score", answer.get("score"));
                item.put("analysis", answer.get("analysis"));
                if (paper.getStatus() == 2) {
                    item.put("answer", answer.get("answer"));
                }
                questions.add(item);
            }
            
            paper.setQuestions(questions);
        }
        return paper;
    }

    @Override
    public List<TestPaper> getUserPapers(Long userId) {
        return testPaperMapper.getUserPapers(userId);
    }

    @Override
    public TestPaper getLatestPaper(Long userId, Long categoryId) {
        return testPaperMapper.getLatestPaper(userId, categoryId);
    }

    @Override
    @Transactional
    public void submitPaper(Long paperId, Map<Long, String> answers) {
        TestPaper paper = getById(paperId);
        if (paper == null || paper.getStatus() != 0) {
            throw new RuntimeException("试卷不存在或已提交");
        }

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            String userAnswer = entry.getValue();

            TestAnswer answer = testAnswerMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TestAnswer>()
                            .eq(TestAnswer::getPaperId, paperId)
                            .eq(TestAnswer::getQuestionId, questionId));

            if (answer != null) {
                answer.setUserAnswer(userAnswer);
                testAnswerMapper.updateById(answer);
            }
        }

        paper.setStatus(1);
        paper.setSubmitTime(LocalDateTime.now());
        paper.setDuration((int) java.time.Duration.between(paper.getStartTime(), paper.getSubmitTime()).getSeconds());
        updateById(paper);

        gradePaper(paperId);
    }

    @Override
    @Transactional
    public void gradePaper(Long paperId) {
        TestPaper paper = getById(paperId);
        if (paper == null || paper.getStatus() == 0) {
            throw new RuntimeException("试卷不存在或未提交");
        }

        List<TestAnswer> answers = testAnswerMapper.getAnswersByPaperId(paperId);
        BigDecimal earnedScore = BigDecimal.ZERO;

        for (TestAnswer answer : answers) {
            QuestionBank question = questionBankMapper.selectById(answer.getQuestionId());
            if (question == null) continue;

            if ("choice".equals(question.getQuestionType()) || "judge".equals(question.getQuestionType())) {
                String correctAnswer = question.getAnswer();
                String userAnswer = answer.getUserAnswer();

                if (userAnswer != null && userAnswer.trim().equals(correctAnswer != null ? correctAnswer.trim() : "")) {
                    answer.setIsCorrect(1);
                    answer.setEarnedScore(new BigDecimal(question.getScore()));
                } else {
                    answer.setIsCorrect(0);
                    answer.setEarnedScore(BigDecimal.ZERO);
                }
            } else {
                answer.setIsCorrect(null);
                answer.setEarnedScore(BigDecimal.ZERO);
            }

            earnedScore = earnedScore.add(answer.getEarnedScore());
            testAnswerMapper.updateById(answer);
        }

        paper.setEarnedScore(earnedScore);
        paper.setStatus(2);
        updateById(paper);

        assessmentRecordService.recordScore(
                paper.getUserId(),
                paper.getCategoryId(),
                null,
                earnedScore,
                paper.getTotalScore(),
                "test",
                paperId
        );
    }

    @Override
    public Map<String, Object> getPaperStatistics(Long paperId) {
        TestPaper paper = getById(paperId);
        if (paper == null) {
            return null;
        }

        List<TestAnswer> answers = testAnswerMapper.getAnswersByPaperId(paperId);
        
        int choiceCorrect = 0, choiceTotal = 0;
        int judgeCorrect = 0, judgeTotal = 0;
        int essayTotal = 0;

        for (TestAnswer answer : answers) {
            QuestionBank question = questionBankMapper.selectById(answer.getQuestionId());
            if (question == null) continue;

            if ("choice".equals(question.getQuestionType())) {
                choiceTotal++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect() == 1) {
                    choiceCorrect++;
                }
            } else if ("judge".equals(question.getQuestionType())) {
                judgeTotal++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect() == 1) {
                    judgeCorrect++;
                }
            } else if ("essay".equals(question.getQuestionType())) {
                essayTotal++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("choiceCorrect", choiceCorrect);
        stats.put("choiceTotal", choiceTotal);
        stats.put("choiceRate", choiceTotal > 0 ? (choiceCorrect * 100 / choiceTotal) : 0);
        stats.put("judgeCorrect", judgeCorrect);
        stats.put("judgeTotal", judgeTotal);
        stats.put("judgeRate", judgeTotal > 0 ? (judgeCorrect * 100 / judgeTotal) : 0);
        stats.put("essayTotal", essayTotal);
        stats.put("earnedScore", paper.getEarnedScore());
        stats.put("totalScore", paper.getTotalScore());
        stats.put("scoreRate", paper.getTotalScore().compareTo(BigDecimal.ZERO) > 0 
                ? paper.getEarnedScore().multiply(new BigDecimal(100)).divide(paper.getTotalScore(), 0, BigDecimal.ROUND_HALF_UP)
                : 0);

        return stats;
    }
}
