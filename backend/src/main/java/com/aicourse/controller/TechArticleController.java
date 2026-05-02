package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.TechArticle;
import com.aicourse.entity.User;
import com.aicourse.service.TechArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tech")
public class TechArticleController {

    @Autowired
    private TechArticleService techArticleService;

    @GetMapping("/list")
    public Result getList(@RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword) {
        List<TechArticle> articles;
        if (keyword != null && !keyword.isEmpty()) {
            articles = techArticleService.searchArticles(keyword);
        } else if (category != null && !category.isEmpty()) {
            articles = techArticleService.getByCategory(category);
        } else {
            articles = techArticleService.getPublishedArticles();
        }
        return Result.success(articles);
    }

    @GetMapping("/categories")
    public Result getCategories() {
        List<String> categories = techArticleService.getAllCategories();
        return Result.success(categories);
    }

    @GetMapping("/{id}")
    public Result getDetail(@PathVariable Long id) {
        TechArticle article = techArticleService.getArticleDetail(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }

    @PostMapping("/{id}/like")
    public Result like(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        Long userId = user != null ? user.getId() : null;
        
        boolean success = techArticleService.likeArticle(userId, id);
        if (success) {
            return Result.success("点赞成功");
        }
        return Result.error("点赞失败");
    }

    @PostMapping("/submit")
    public Result submit(@RequestBody TechArticle article, javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        if (article.getTitle() == null || article.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (article.getContent() == null || article.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        TechArticle saved = techArticleService.submitArticle(user.getId(), article);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", saved.getId());
        result.put("status", saved.getStatus());
        
        return Result.success("提交成功，等待审核", result);
    }

    @GetMapping("/my-articles")
    public Result getMyArticles(javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<TechArticle> articles = techArticleService.getUserArticles(user.getId());
        return Result.success(articles);
    }

    @GetMapping("/admin/pending")
    public Result getPending(javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            return Result.error("无权限");
        }
        List<TechArticle> articles = techArticleService.getPendingArticles();
        return Result.success(articles);
    }

    @PostMapping("/admin/approve/{id}")
    public Result approve(@PathVariable Long id, 
                          @RequestParam(required = false, defaultValue = "10") Integer rewardPoints,
                          javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            return Result.error("无权限");
        }
        
        techArticleService.approveArticle(id, rewardPoints);
        return Result.success("审核通过，已奖励" + rewardPoints + "积分");
    }

    @PostMapping("/admin/reject/{id}")
    public Result reject(@PathVariable Long id, 
                         @RequestParam(required = false) String reason,
                         javax.servlet.http.HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            return Result.error("无权限");
        }
        
        techArticleService.rejectArticle(id, reason);
        return Result.success("已拒绝");
    }
}
