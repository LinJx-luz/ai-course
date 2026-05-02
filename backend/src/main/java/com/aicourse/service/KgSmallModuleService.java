package com.aicourse.service;

import com.aicourse.entity.KgSmallModule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface KgSmallModuleService extends IService<KgSmallModule> {
    List<KgSmallModule> getAllWithBigModuleName();
    List<KgSmallModule> getByBigModuleId(Long bigModuleId);
    List<KgSmallModule> getAllWithStudyStatus(Long userId);
    KgSmallModule getDetailById(Long id, Long userId);
}
