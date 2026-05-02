package com.aicourse.service;

import com.aicourse.entity.KgBigModule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface KgBigModuleService extends IService<KgBigModule> {
    List<KgBigModule> getAllWithCount();
    List<KgBigModule> getAllWithRootName();
    List<KgBigModule> getByRootId(Long rootId);
}
