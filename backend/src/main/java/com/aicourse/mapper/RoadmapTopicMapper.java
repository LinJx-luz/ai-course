package com.aicourse.mapper;

import com.aicourse.entity.RoadmapTopic;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoadmapTopicMapper extends BaseMapper<RoadmapTopic> {

    @Select("SELECT * FROM kg_roadmap_topic WHERE roadmap_id = #{roadmapId} ORDER BY order_num ASC")
    List<RoadmapTopic> getByRoadmapId(Long roadmapId);

    @Insert("INSERT INTO kg_roadmap_topic (roadmap_id, name, order_num) VALUES (#{roadmapId}, #{name}, #{orderNum})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertTopic(RoadmapTopic topic);

    @Update("UPDATE kg_roadmap_topic SET name=#{name}, order_num=#{orderNum} WHERE id=#{id}")
    int updateTopic(RoadmapTopic topic);

    @Delete("DELETE FROM kg_roadmap_topic WHERE id=#{id}")
    int deleteTopic(Long id);

    @Delete("DELETE FROM kg_roadmap_topic WHERE roadmap_id=#{roadmapId}")
    int deleteByRoadmapId(Long roadmapId);
}