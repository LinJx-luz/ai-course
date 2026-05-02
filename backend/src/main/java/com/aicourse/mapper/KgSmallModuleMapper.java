package com.aicourse.mapper;

import com.aicourse.entity.KgSmallModule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KgSmallModuleMapper extends BaseMapper<KgSmallModule> {

    @Select("SELECT s.*, b.name as big_module_name FROM kg_small_module s " +
            "LEFT JOIN kg_big_module b ON s.big_module_id = b.id " +
            "WHERE s.status = 1 ORDER BY s.big_module_id, s.order_num")
    List<KgSmallModule> selectAllWithBigModuleName();

    @Select("SELECT s.*, b.name as big_module_name FROM kg_small_module s " +
            "LEFT JOIN kg_big_module b ON s.big_module_id = b.id " +
            "WHERE s.big_module_id = #{bigModuleId} AND s.status = 1 ORDER BY s.order_num")
    List<KgSmallModule> selectByBigModuleId(@Param("bigModuleId") Long bigModuleId);

    @Select("SELECT s.*, b.name as big_module_name, " +
            "COALESCE(p.status, 0) as study_status FROM kg_small_module s " +
            "LEFT JOIN kg_big_module b ON s.big_module_id = b.id " +
            "LEFT JOIN study_progress p ON s.id = p.small_module_id AND p.user_id = #{userId} " +
            "WHERE s.status = 1 ORDER BY s.big_module_id, s.order_num")
    List<KgSmallModule> selectAllWithStudyStatus(@Param("userId") Long userId);
}
