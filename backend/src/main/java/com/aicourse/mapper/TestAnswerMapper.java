package com.aicourse.mapper;

import com.aicourse.entity.TestAnswer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface TestAnswerMapper extends BaseMapper<TestAnswer> {

    @Select("SELECT a.*, q.content, q.options, q.answer, q.question_type as questionType, q.analysis, q.score " +
            "FROM test_answer a " +
            "LEFT JOIN question_bank q ON a.question_id = q.id " +
            "WHERE a.paper_id = #{paperId} " +
            "ORDER BY q.question_type, a.id")
    List<Map<String, Object>> getAnswersWithQuestion(@Param("paperId") Long paperId);

    @Select("SELECT a.* FROM test_answer a WHERE a.paper_id = #{paperId}")
    List<TestAnswer> getAnswersByPaperId(@Param("paperId") Long paperId);
}
