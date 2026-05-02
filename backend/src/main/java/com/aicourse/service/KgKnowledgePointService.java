package com.aicourse.service;

import com.aicourse.entity.KgKnowledgePoint;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface KgKnowledgePointService extends IService<KgKnowledgePoint> {

    List<KgKnowledgePoint> getAllWithModuleName();

    List<KgKnowledgePoint> getBySmallModuleId(Long smallModuleId);

    List<KgKnowledgePoint> getBySmallModuleIdWithStudyStatus(Long smallModuleId, Long userId);

    List<KgKnowledgePoint> getAllWithStudyStatus(Long userId);

    KgKnowledgePoint getDetailById(Long id, Long userId);

    List<KgKnowledgePoint> getRelatedPoints(Long id, Long userId);

    void updateOrder(List<Long> ids);
}
