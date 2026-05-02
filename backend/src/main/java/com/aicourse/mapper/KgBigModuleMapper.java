package com.aicourse.mapper;

import com.aicourse.entity.KgBigModule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KgBigModuleMapper extends BaseMapper<KgBigModule> {

    @Select("SELECT b.*, (SELECT COUNT(*) FROM kg_small_module s WHERE s.big_module_id = b.id) as small_module_count " +
            "FROM kg_big_module b WHERE b.status = 1 ORDER BY b.order_num")
    List<KgBigModule> selectAllWithCount();

    @Select("SELECT b.*, r.name as root_name, " +
            "(SELECT COUNT(*) FROM kg_small_module s WHERE s.big_module_id = b.id) as small_module_count " +
            "FROM kg_big_module b " +
            "LEFT JOIN kg_root r ON b.root_id = r.id " +
            "WHERE b.status = 1 ORDER BY b.root_id, b.order_num")
    List<KgBigModule> selectAllWithRootName();

    @Select("SELECT b.*, r.name as root_name, " +
            "(SELECT COUNT(*) FROM kg_small_module s WHERE s.big_module_id = b.id) as small_module_count " +
            "FROM kg_big_module b " +
            "LEFT JOIN kg_root r ON b.root_id = r.id " +
            "WHERE b.root_id = #{rootId} AND b.status = 1 ORDER BY b.order_num")
    List<KgBigModule> selectByRootId(Long rootId);
}
