package com.aicourse.mapper;

import com.aicourse.entity.AssessmentRanking;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AssessmentRankingMapper extends BaseMapper<AssessmentRanking> {

    @Select("SELECT r.*, u.username as user_name, u.avatar FROM assessment_ranking r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.assess_period = #{period} " +
            "ORDER BY r.overall_rank LIMIT #{limit}")
    List<AssessmentRanking> getTopRankings(@Param("period") String period, @Param("limit") int limit);

    @Select("SELECT r.*, u.username as user_name, u.avatar FROM assessment_ranking r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.user_id = #{userId} AND r.assess_period = #{period}")
    AssessmentRanking getUserRanking(@Param("userId") Long userId, @Param("period") String period);
}
