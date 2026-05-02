package com.aicourse.service.impl;

import com.aicourse.entity.TechArticle;
import com.aicourse.entity.User;
import com.aicourse.mapper.TechArticleMapper;
import com.aicourse.mapper.UserMapper;
import com.aicourse.service.TechArticleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TechArticleServiceImpl extends ServiceImpl<TechArticleMapper, TechArticle> implements TechArticleService {

    @Autowired
    private TechArticleMapper techArticleMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<TechArticle> getPublishedArticles() {
        return techArticleMapper.getPublishedArticles();
    }

    @Override
    public List<TechArticle> getByCategory(String category) {
        return techArticleMapper.getByCategory(category);
    }

    @Override
    public List<TechArticle> getUserArticles(Long userId) {
        return techArticleMapper.getUserArticles(userId);
    }

    @Override
    public List<TechArticle> getPendingArticles() {
        return techArticleMapper.getPendingArticles();
    }

    @Override
    public TechArticle getArticleDetail(Long id) {
        TechArticle article = getById(id);
        if (article != null && article.getStatus() == 1) {
            techArticleMapper.incrementViewCount(id);
            article.setViewCount(article.getViewCount() + 1);
        }
        return article;
    }

    @Override
    public void incrementViewCount(Long id) {
        techArticleMapper.incrementViewCount(id);
    }

    @Override
    @Transactional
    public boolean likeArticle(Long userId, Long articleId) {
        TechArticle article = getById(articleId);
        if (article == null) {
            return false;
        }
        techArticleMapper.incrementLikeCount(articleId);
        return true;
    }

    @Override
    @Transactional
    public boolean unlikeArticle(Long userId, Long articleId) {
        TechArticle article = getById(articleId);
        if (article == null || article.getLikeCount() <= 0) {
            return false;
        }
        techArticleMapper.decrementLikeCount(articleId);
        return true;
    }

    @Override
    @Transactional
    public TechArticle submitArticle(Long userId, TechArticle article) {
        article.setUserId(userId);
        article.setStatus(0);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        article.setIsOriginal(article.getIsOriginal() != null ? article.getIsOriginal() : 0);
        article.setIsTop(0);
        article.setRewardPoints(0);
        
        save(article);
        return article;
    }

    @Override
    @Transactional
    public void approveArticle(Long id, Integer rewardPoints) {
        TechArticle article = getById(id);
        if (article == null) {
            return;
        }
        
        article.setStatus(1);
        article.setRewardPoints(rewardPoints != null ? rewardPoints : 10);
        article.setPublishTime(LocalDateTime.now());
        updateById(article);
        
        if (article.getUserId() != null && article.getRewardPoints() > 0) {
            User user = userMapper.selectById(article.getUserId());
            if (user != null) {
                int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
                user.setPoints(currentPoints + article.getRewardPoints());
                userMapper.updateById(user);
            }
        }
    }

    @Override
    @Transactional
    public void rejectArticle(Long id, String reason) {
        TechArticle article = getById(id);
        if (article == null) {
            return;
        }
        
        article.setStatus(2);
        article.setRejectReason(reason);
        updateById(article);
    }

    @Override
    public List<String> getAllCategories() {
        return techArticleMapper.getAllCategories();
    }

    @Override
    public List<TechArticle> searchArticles(String keyword) {
        String searchKeyword = "%" + keyword + "%";
        return techArticleMapper.searchArticles(searchKeyword);
    }
}
