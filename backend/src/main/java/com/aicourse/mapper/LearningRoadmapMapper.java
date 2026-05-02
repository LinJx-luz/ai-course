package com.aicourse.mapper;

import com.aicourse.entity.LearningRoadmap;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LearningRoadmapMapper extends BaseMapper<LearningRoadmap> {

    @Select("SELECT * FROM kg_learning_roadmap WHERE status = 1 ORDER BY order_num ASC")
    List<LearningRoadmap> getActiveRoadmaps();

    @Select("SELECT * FROM kg_learning_roadmap ORDER BY order_num ASC")
    List<LearningRoadmap> getAllRoadmaps();

    @Insert("INSERT INTO kg_learning_roadmap (name, description, icon, color, bg_color, order_num, status) " +
            "VALUES (#{name}, #{description}, #{icon}, #{color}, #{bgColor}, #{orderNum}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRoadmap(LearningRoadmap roadmap);

    @Update("UPDATE kg_learning_roadmap SET name=#{name}, description=#{description}, icon=#{icon}, " +
            "color=#{color}, bg_color=#{bgColor}, order_num=#{orderNum}, status=#{status} WHERE id=#{id}")
    int updateRoadmap(LearningRoadmap roadmap);

    @Delete("DELETE FROM kg_learning_roadmap WHERE id=#{id}")
    int deleteRoadmap(Long id);
}