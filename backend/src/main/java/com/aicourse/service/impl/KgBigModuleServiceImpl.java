package com.aicourse.service.impl;

import com.aicourse.entity.KgBigModule;
import com.aicourse.mapper.KgBigModuleMapper;
import com.aicourse.service.KgBigModuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KgBigModuleServiceImpl extends ServiceImpl<KgBigModuleMapper, KgBigModule> implements KgBigModuleService {

    @Autowired
    private KgBigModuleMapper kgBigModuleMapper;

    @Override
    public List<KgBigModule> getAllWithCount() {
        return kgBigModuleMapper.selectAllWithCount();
    }

    @Override
    public List<KgBigModule> getAllWithRootName() {
        return kgBigModuleMapper.selectAllWithRootName();
    }

    @Override
    public List<KgBigModule> getByRootId(Long rootId) {
        return kgBigModuleMapper.selectByRootId(rootId);
    }
}
