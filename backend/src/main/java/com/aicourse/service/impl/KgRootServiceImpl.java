package com.aicourse.service.impl;

import com.aicourse.entity.KgRoot;
import com.aicourse.mapper.KgRootMapper;
import com.aicourse.service.KgRootService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KgRootServiceImpl extends ServiceImpl<KgRootMapper, KgRoot> implements KgRootService {

    @Autowired
    private KgRootMapper kgRootMapper;

    @Override
    public List<KgRoot> getAllWithCount() {
        return kgRootMapper.getAllWithCount();
    }

    @Override
    public KgRoot getRootWithModules(Long id) {
        return getById(id);
    }
}
