package com.aicourse.service;

import com.aicourse.entity.TechArticle;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface TechArticleService extends IService<TechArticle> {

    List<TechArticle> getPublishedArticles();

    List<TechArticle> getByCategory(String category);

    List<TechArticle> getUserArticles(Long userId);

    List<TechArticle> getPendingArticles();

    TechArticle getArticleDetail(Long id);

    void incrementViewCount(Long id);

    boolean likeArticle(Long userId, Long articleId);

    boolean unlikeArticle(Long userId, Long articleId);

    TechArticle submitArticle(Long userId, TechArticle article);

    void approveArticle(Long id, Integer rewardPoints);

    void rejectArticle(Long id, String reason);

    List<String> getAllCategories();

    List<TechArticle> searchArticles(String keyword);
}
