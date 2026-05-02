package com.aicourse.service.impl;

import com.aicourse.entity.KgKnowledgePoint;
import com.aicourse.mapper.KgKnowledgePointMapper;
import com.aicourse.service.KgKnowledgePointService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KgKnowledgePointServiceImpl extends ServiceImpl<KgKnowledgePointMapper, KgKnowledgePoint> implements KgKnowledgePointService {

    @Autowired
    private KgKnowledgePointMapper kgKnowledgePointMapper;

    @Override
    public List<KgKnowledgePoint> getAllWithModuleName() {
        return kgKnowledgePointMapper.getAllWithModuleName();
    }

    @Override
    public List<KgKnowledgePoint> getBySmallModuleId(Long smallModuleId) {
        return kgKnowledgePointMapper.getBySmallModuleId(smallModuleId);
    }

    @Override
    public List<KgKnowledgePoint> getBySmallModuleIdWithStudyStatus(Long smallModuleId, Long userId) {
        return kgKnowledgePointMapper.getBySmallModuleIdWithStudyStatus(smallModuleId, userId);
    }

    @Override
    public List<KgKnowledgePoint> getAllWithStudyStatus(Long userId) {
        return kgKnowledgePointMapper.getAllWithStudyStatus(userId);
    }

    @Override
    public KgKnowledgePoint getDetailById(Long id, Long userId) {
        KgKnowledgePoint point = kgKnowledgePointMapper.getDetailById(id, userId);
        if (point == null) {
            return null;
        }
        return point;
    }

    @Override
    public List<KgKnowledgePoint> getRelatedPoints(Long id, Long userId) {
        return kgKnowledgePointMapper.getRelatedPoints(id, userId);
    }

    @Override
    public void updateOrder(List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            KgKnowledgePoint point = new KgKnowledgePoint();
            point.setId(ids.get(i));
            point.setOrderNum(i + 1);
            updateById(point);
        }
    }
}
