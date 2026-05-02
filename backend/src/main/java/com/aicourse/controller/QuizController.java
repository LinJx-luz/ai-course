package com.aicourse.controller;

import com.aicourse.common.PageResult;
import com.aicourse.common.Result;
import com.aicourse.entity.Quiz;
import com.aicourse.entity.QuizQuestion;
import com.aicourse.entity.QuizRecord;
import com.aicourse.service.QuizService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @GetMapping("/list")
    public Result<List<Quiz>> list() {
        List<Quiz> quizzes = quizService.getAllWithInfo();
        return Result.success(quizzes);
    }

    @GetMapping("/{id}")
    public Result<Quiz> getQuiz(@PathVariable Long id) {
        Quiz quiz = quizService.getById(id);
        if (quiz == null) {
            return Result.error("测验不存在");
        }
        return Result.success(quiz);
    }

    @GetMapping("/{id}/questions")
    public Result<List<QuizQuestion>> getQuestions(@PathVariable Long id) {
        List<QuizQuestion> questions = quizService.getQuestionsByQuizId(id);
        for (QuizQuestion question : questions) {
            question.setAnswer(null);
            question.setExplanation(null);
        }
        return Result.success(questions);
    }

    @PostMapping("/submit")
    public Result<Map<String, Object>> submitQuiz(
            @PathVariable Long id,
            @RequestBody Map<Long, String> answers,
            @RequestAttribute("userId") Long userId) {
        Map<String, Object> result = quizService.submitQuiz(id, userId, answers);
        return Result.success(result);
    }

    @GetMapping("/records")
    public Result<List<QuizRecord>> getRecords(@RequestAttribute("userId") Long userId) {
        List<QuizRecord> records = quizService.getUserRecords(userId);
        return Result.success(records);
    }

    @GetMapping("/record/{id}")
    public Result<Map<String, Object>> getRecordDetail(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        Map<String, Object> detail = quizService.getRecordDetail(id, userId);
        return Result.success(detail);
    }
}
