package com.aicourse.mapper;

import com.aicourse.entity.KgKnowledgePoint;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface KgKnowledgePointMapper extends BaseMapper<KgKnowledgePoint> {

    @Select("SELECT kp.*, sm.name as small_module_name " +
            "FROM kg_knowledge_point kp " +
            "LEFT JOIN kg_small_module sm ON kp.small_module_id = sm.id " +
            "WHERE kp.status = 1 ORDER BY kp.order_num")
    List<KgKnowledgePoint> getAllWithModuleName();

    @Select("SELECT kp.*, sm.name as small_module_name FROM kg_knowledge_point kp " +
            "LEFT JOIN kg_small_module sm ON kp.small_module_id = sm.id " +
            "WHERE kp.small_module_id = #{smallModuleId} AND kp.status = 1 " +
            "ORDER BY kp.order_num")
    List<KgKnowledgePoint> getBySmallModuleId(@Param("smallModuleId") Long smallModuleId);

    @Select("SELECT kp.*, sp.status as study_status, sp.study_time " +
            "FROM kg_knowledge_point kp " +
            "LEFT JOIN study_progress sp ON kp.id = sp.knowledge_point_id AND sp.user_id = #{userId} " +
            "WHERE kp.small_module_id = #{smallModuleId} AND kp.status = 1 " +
            "ORDER BY kp.order_num")
    List<KgKnowledgePoint> getBySmallModuleIdWithStudyStatus(@Param("smallModuleId") Long smallModuleId, @Param("userId") Long userId);

    @Select("SELECT kp.*, sm.name as small_module_name, sp.status as study_status, sp.study_time " +
            "FROM kg_knowledge_point kp " +
            "LEFT JOIN kg_small_module sm ON kp.small_module_id = sm.id " +
            "LEFT JOIN study_progress sp ON kp.id = sp.knowledge_point_id AND sp.user_id = #{userId} " +
            "WHERE kp.status = 1 ORDER BY sm.order_num, kp.order_num")
    List<KgKnowledgePoint> getAllWithStudyStatus(@Param("userId") Long userId);

    @Select("SELECT kp.*, sm.name as small_module_name, bm.name as big_module_name, r.name as root_name, " +
            "sp.status as study_status, sp.study_time " +
            "FROM kg_knowledge_point kp " +
            "LEFT JOIN kg_small_module sm ON kp.small_module_id = sm.id " +
            "LEFT JOIN kg_big_module bm ON sm.big_module_id = bm.id " +
            "LEFT JOIN kg_root r ON bm.root_id = r.id " +
            "LEFT JOIN study_progress sp ON kp.id = sp.knowledge_point_id AND sp.user_id = #{userId} " +
            "WHERE kp.id = #{id} AND kp.status = 1")
    KgKnowledgePoint getDetailById(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT kp.id, kp.name, kp.difficulty, sp.status as study_status " +
            "FROM kg_knowledge_point kp " +
            "LEFT JOIN study_progress sp ON kp.id = sp.knowledge_point_id AND sp.user_id = #{userId} " +
            "WHERE kp.small_module_id = (SELECT small_module_id FROM kg_knowledge_point WHERE id = #{id}) " +
            "AND kp.id != #{id} AND kp.status = 1 " +
            "ORDER BY kp.order_num LIMIT 5")
    List<KgKnowledgePoint> getRelatedPoints(@Param("id") Long id, @Param("userId") Long userId);
}
