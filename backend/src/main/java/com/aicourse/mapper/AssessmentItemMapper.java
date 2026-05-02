package com.aicourse.mapper;

import com.aicourse.entity.AssessmentItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AssessmentItemMapper extends BaseMapper<AssessmentItem> {

    @Select("SELECT i.*, c.name as category_name FROM assessment_item i " +
            "LEFT JOIN assessment_category c ON i.category_id = c.id " +
            "WHERE i.category_id = #{categoryId} AND i.status = 1 ORDER BY i.sort_order")
    List<AssessmentItem> getByCategoryId(@Param("categoryId") Long categoryId);

    @Select("SELECT i.*, c.name as category_name FROM assessment_item i " +
            "LEFT JOIN assessment_category c ON i.category_id = c.id " +
            "WHERE i.status = 1 ORDER BY c.sort_order, i.sort_order")
    List<AssessmentItem> getAllWithCategoryName();
}
