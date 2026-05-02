package com.aicourse.mapper;

import com.aicourse.entity.QuestionBank;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QuestionBankMapper extends BaseMapper<QuestionBank> {

    @Select("SELECT q.*, c.name as category_name FROM question_bank q " +
            "LEFT JOIN assessment_category c ON q.category_id = c.id " +
            "WHERE q.status = 1 ORDER BY q.category_id, q.question_type")
    List<QuestionBank> getAllWithCategoryName();

    @Select("SELECT * FROM question_bank WHERE category_id = #{categoryId} AND question_type = #{type} AND status = 1 ORDER BY RAND() LIMIT #{limit}")
    List<QuestionBank> getRandomQuestions(@Param("categoryId") Long categoryId, @Param("type") String type, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM question_bank WHERE category_id = #{categoryId} AND question_type = #{type} AND status = 1")
    int countByCategoryAndType(@Param("categoryId") Long categoryId, @Param("type") String type);
}
