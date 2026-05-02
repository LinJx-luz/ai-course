package com.aicourse.mapper;

import com.aicourse.entity.RoadmapItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoadmapItemMapper extends BaseMapper<RoadmapItem> {

    @Select("SELECT * FROM kg_roadmap_item WHERE topic_id = #{topicId} ORDER BY order_num ASC")
    List<RoadmapItem> getByTopicId(Long topicId);

    @Insert("INSERT INTO kg_roadmap_item (topic_id, name, order_num) VALUES (#{topicId}, #{name}, #{orderNum})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertItem(RoadmapItem item);

    @Update("UPDATE kg_roadmap_item SET name=#{name}, order_num=#{orderNum} WHERE id=#{id}")
    int updateItem(RoadmapItem item);

    @Delete("DELETE FROM kg_roadmap_item WHERE id=#{id}")
    int deleteItem(Long id);

    @Delete("DELETE FROM kg_roadmap_item WHERE topic_id=#{topicId}")
    int deleteByTopicId(Long topicId);
}