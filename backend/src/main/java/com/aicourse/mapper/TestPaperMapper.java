package com.aicourse.mapper;

import com.aicourse.entity.TestPaper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TestPaperMapper extends BaseMapper<TestPaper> {

    @Select("SELECT p.*, c.name as category_name FROM test_paper p " +
            "LEFT JOIN assessment_category c ON p.category_id = c.id " +
            "WHERE p.user_id = #{userId} ORDER BY p.create_time DESC")
    List<TestPaper> getUserPapers(@Param("userId") Long userId);

    @Select("SELECT p.*, c.name as category_name FROM test_paper p " +
            "LEFT JOIN assessment_category c ON p.category_id = c.id " +
            "WHERE p.user_id = #{userId} AND p.category_id = #{categoryId} " +
            "ORDER BY p.create_time DESC LIMIT 1")
    TestPaper getLatestPaper(@Param("userId") Long userId, @Param("categoryId") Long categoryId);
}
