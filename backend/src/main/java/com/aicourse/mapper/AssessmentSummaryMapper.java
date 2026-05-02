package com.aicourse.mapper;

import com.aicourse.entity.AssessmentSummary;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface AssessmentSummaryMapper extends BaseMapper<AssessmentSummary> {

    @Update("INSERT INTO assessment_summary (user_id, category_id, total_score, max_score, level, rank_in_category, total_users, last_assess_time) " +
            "VALUES (#{userId}, #{categoryId}, #{totalScore}, #{maxScore}, #{level}, #{rankInCategory}, #{totalUsers}, NOW()) " +
            "ON DUPLICATE KEY UPDATE total_score = #{totalScore}, max_score = #{maxScore}, level = #{level}, " +
            "rank_in_category = #{rankInCategory}, total_users = #{totalUsers}, last_assess_time = NOW()")
    int insertOrUpdate(AssessmentSummary summary);

    @Select("SELECT COUNT(*) + 1 FROM assessment_summary WHERE category_id = #{categoryId} AND total_score > #{score}")
    Integer getRankByScore(@Param("categoryId") Long categoryId, @Param("score") java.math.BigDecimal score);
}
