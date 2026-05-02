package com.aicourse.mapper;

import com.aicourse.entity.KgResourceSubmission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface KgResourceSubmissionMapper extends BaseMapper<KgResourceSubmission> {

    @Select("SELECT rs.*, kp.name as knowledge_point_name " +
            "FROM kg_resource_submission rs " +
            "LEFT JOIN kg_knowledge_point kp ON rs.knowledge_point_id = kp.id " +
            "WHERE rs.status = #{status} ORDER BY rs.create_time DESC")
    List<KgResourceSubmission> getByStatus(@Param("status") Integer status);

    @Select("SELECT rs.*, kp.name as knowledge_point_name " +
            "FROM kg_resource_submission rs " +
            "LEFT JOIN kg_knowledge_point kp ON rs.knowledge_point_id = kp.id " +
            "ORDER BY rs.create_time DESC")
    List<KgResourceSubmission> getAllWithKnowledgePointName();

    @Select("SELECT rs.*, kp.name as knowledge_point_name " +
            "FROM kg_resource_submission rs " +
            "LEFT JOIN kg_knowledge_point kp ON rs.knowledge_point_id = kp.id " +
            "WHERE rs.knowledge_point_id = #{knowledgePointId} AND rs.status = 1 " +
            "ORDER BY rs.create_time DESC")
    List<KgResourceSubmission> getApprovedByKnowledgePointId(@Param("knowledgePointId") Long knowledgePointId);
}