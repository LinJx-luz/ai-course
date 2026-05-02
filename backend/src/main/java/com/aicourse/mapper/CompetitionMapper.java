package com.aicourse.mapper;

import com.aicourse.entity.Competition;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CompetitionMapper extends BaseMapper<Competition> {

    @Select("SELECT * FROM competition ORDER BY create_time DESC")
    List<Competition> getAllCompetitions();

    @Select("SELECT * FROM competition WHERE status = #{status} ORDER BY create_time DESC")
    List<Competition> getByStatus(@Param("status") String status);

    @Select("SELECT * FROM competition WHERE level = #{level} ORDER BY create_time DESC")
    List<Competition> getByLevel(@Param("level") String level);

    @Update("UPDATE competition SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);
}
