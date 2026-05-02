package com.aicourse.service;

import com.aicourse.entity.KgRoot;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface KgRootService extends IService<KgRoot> {

    List<KgRoot> getAllWithCount();

    KgRoot getRootWithModules(Long id);
}
