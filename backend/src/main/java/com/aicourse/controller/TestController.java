package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.QuestionBank;
import com.aicourse.entity.TestPaper;
import com.aicourse.entity.User;
import com.aicourse.service.QuestionBankService;
import com.aicourse.service.TestPaperService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private QuestionBankService questionBankService;

    @Autowired
    private TestPaperService testPaperService;

    @GetMapping("/questions")
    public Result getQuestions(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type,
            HttpServletRequest request) {
        
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        List<QuestionBank> questions;
        if (categoryId != null) {
            questions = questionBankService.getByCategoryId(categoryId);
        } else {
            questions = questionBankService.list(new LambdaQueryWrapper<QuestionBank>()
                    .eq(QuestionBank::getStatus, 1));
        }

        return Result.success(questions);
    }

    @GetMapping("/questions/{id}")
    public Result getQuestion(@PathVariable Long id, HttpServletRequest request) {
        QuestionBank question = questionBankService.getById(id);
        if (question == null) {
            return Result.error("题目不存在");
        }
        return Result.success(question);
    }

    @GetMapping("/questions/count")
    public Result getQuestionCount(@RequestParam Long categoryId, HttpServletRequest request) {
        int choiceCount = questionBankService.countByCategoryAndType(categoryId, "choice");
        int judgeCount = questionBankService.countByCategoryAndType(categoryId, "judge");
        int essayCount = questionBankService.countByCategoryAndType(categoryId, "essay");

        Map<String, Object> counts = new HashMap<>();
        counts.put("choice", choiceCount);
        counts.put("judge", judgeCount);
        counts.put("essay", essayCount);
        counts.put("total", choiceCount + judgeCount + essayCount);

        return Result.success(counts);
    }

    @PostMapping("/paper/create")
    public Result createPaper(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "10") int choiceCount,
            @RequestParam(defaultValue = "10") int judgeCount,
            @RequestParam(defaultValue = "1") int essayCount,
            HttpServletRequest request) {
        
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        int availableChoice = questionBankService.countByCategoryAndType(categoryId, "choice");
        int availableJudge = questionBankService.countByCategoryAndType(categoryId, "judge");
        int availableEssay = questionBankService.countByCategoryAndType(categoryId, "essay");

        if (availableChoice < choiceCount || availableJudge < judgeCount || availableEssay < essayCount) {
            return Result.error("题库题目不足，无法生成试卷");
        }

        TestPaper paper = testPaperService.createPaper(user.getId(), categoryId, choiceCount, judgeCount, essayCount);
        
        Map<String, Object> result = new HashMap<>();
        result.put("paperId", paper.getId());
        result.put("paperNo", paper.getPaperNo());
        
        return Result.success("试卷创建成功", result);
    }

    @GetMapping("/paper/{paperId}")
    public Result getPaper(@PathVariable Long paperId, HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        TestPaper paper = testPaperService.getPaperWithAnswers(paperId);
        if (paper == null) {
            return Result.error("试卷不存在");
        }

        if (!paper.getUserId().equals(user.getId())) {
            return Result.error("无权访问此试卷");
        }

        return Result.success(paper);
    }

    @GetMapping("/papers")
    public Result getUserPapers(HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        List<TestPaper> papers = testPaperService.getUserPapers(user.getId());
        return Result.success(papers);
    }

    @PostMapping("/paper/{paperId}/submit")
    public Result submitPaper(
            @PathVariable Long paperId,
            @RequestBody Map<Long, String> answers,
            HttpServletRequest request) {
        
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        TestPaper paper = testPaperService.getById(paperId);
        if (paper == null) {
            return Result.error("试卷不存在");
        }

        if (!paper.getUserId().equals(user.getId())) {
            return Result.error("无权提交此试卷");
        }

        try {
            testPaperService.submitPaper(paperId, answers);
            return Result.success("提交成功");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    @GetMapping("/paper/{paperId}/statistics")
    public Result getPaperStatistics(@PathVariable Long paperId, HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        TestPaper paper = testPaperService.getById(paperId);
        if (paper == null) {
            return Result.error("试卷不存在");
        }

        if (!paper.getUserId().equals(user.getId())) {
            return Result.error("无权访问此试卷");
        }

        Map<String, Object> stats = testPaperService.getPaperStatistics(paperId);
        return Result.success(stats);
    }
}
