package com.aicourse.mapper;

import com.aicourse.entity.Quiz;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface QuizMapper extends BaseMapper<Quiz> {

    @Select("SELECT q.*, s.name as small_module_name, " +
            "(SELECT COUNT(*) FROM quiz_question WHERE quiz_id = q.id) as question_count " +
            "FROM quiz q LEFT JOIN kg_small_module s ON q.small_module_id = s.id " +
            "WHERE q.status = 1 ORDER BY q.create_time DESC")
    List<Quiz> selectAllWithInfo();
}
