package com.aicourse.mapper;

import com.aicourse.entity.KgRoot;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface KgRootMapper extends BaseMapper<KgRoot> {

    @Select("SELECT r.*, (SELECT COUNT(*) FROM kg_big_module WHERE root_id = r.id AND status = 1) as big_module_count " +
            "FROM kg_root r WHERE r.status = 1 ORDER BY r.id")
    List<KgRoot> getAllWithCount();
}
