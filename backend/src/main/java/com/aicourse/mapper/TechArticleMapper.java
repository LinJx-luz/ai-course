package com.aicourse.mapper;

import com.aicourse.entity.TechArticle;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface TechArticleMapper extends BaseMapper<TechArticle> {

    @Select("SELECT * FROM tech_article WHERE status = 1 ORDER BY is_top DESC, publish_time DESC")
    List<TechArticle> getPublishedArticles();

    @Select("SELECT * FROM tech_article WHERE status = 1 AND category = #{category} ORDER BY is_top DESC, publish_time DESC")
    List<TechArticle> getByCategory(@Param("category") String category);

    @Select("SELECT * FROM tech_article WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<TechArticle> getUserArticles(@Param("userId") Long userId);

    @Select("SELECT * FROM tech_article WHERE status = 0 ORDER BY create_time DESC")
    List<TechArticle> getPendingArticles();

    @Update("UPDATE tech_article SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);

    @Update("UPDATE tech_article SET like_count = like_count + 1 WHERE id = #{id}")
    void incrementLikeCount(@Param("id") Long id);

    @Update("UPDATE tech_article SET like_count = like_count - 1 WHERE id = #{id} AND like_count > 0")
    void decrementLikeCount(@Param("id") Long id);

    @Select("SELECT DISTINCT category FROM tech_article WHERE status = 1")
    List<String> getAllCategories();

    @Select("SELECT * FROM tech_article WHERE status = 1 AND (title LIKE #{keyword} OR summary LIKE #{keyword} OR tags LIKE #{keyword}) ORDER BY publish_time DESC")
    List<TechArticle> searchArticles(@Param("keyword") String keyword);
}
