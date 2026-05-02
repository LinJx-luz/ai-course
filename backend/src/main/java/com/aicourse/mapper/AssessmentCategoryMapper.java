package com.aicourse.mapper;

import com.aicourse.entity.AssessmentCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AssessmentCategoryMapper extends BaseMapper<AssessmentCategory> {

    @Select("SELECT c.*, s.total_score as score, s.max_score, s.rank_in_category as `rank`, s.total_users " +
            "FROM assessment_category c " +
            "LEFT JOIN assessment_summary s ON c.id = s.category_id AND s.user_id = #{userId} " +
            "WHERE c.status = 1 ORDER BY c.sort_order")
    List<AssessmentCategory> getCategoriesWithScore(@Param("userId") Long userId);
}
