package com.aicourse.service.impl;

import com.aicourse.entity.KgSmallModule;
import com.aicourse.entity.StudyProgress;
import com.aicourse.mapper.KgSmallModuleMapper;
import com.aicourse.mapper.StudyProgressMapper;
import com.aicourse.service.KgSmallModuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KgSmallModuleServiceImpl extends ServiceImpl<KgSmallModuleMapper, KgSmallModule> implements KgSmallModuleService {

    @Autowired
    private KgSmallModuleMapper kgSmallModuleMapper;

    @Autowired
    private StudyProgressMapper studyProgressMapper;

    @Override
    public List<KgSmallModule> getAllWithBigModuleName() {
        return kgSmallModuleMapper.selectAllWithBigModuleName();
    }

    @Override
    public List<KgSmallModule> getByBigModuleId(Long bigModuleId) {
        return kgSmallModuleMapper.selectByBigModuleId(bigModuleId);
    }

    @Override
    public List<KgSmallModule> getAllWithStudyStatus(Long userId) {
        return kgSmallModuleMapper.selectAllWithStudyStatus(userId);
    }

    @Override
    public KgSmallModule getDetailById(Long id, Long userId) {
        KgSmallModule module = getById(id);
        if (module != null && userId != null) {
            StudyProgress progress = studyProgressMapper.selectOne(
                    new LambdaQueryWrapper<StudyProgress>()
                            .eq(StudyProgress::getUserId, userId)
                            .eq(StudyProgress::getSmallModuleId, id)
            );
            if (progress == null) {
                progress = new StudyProgress();
                progress.setUserId(userId);
                progress.setSmallModuleId(id);
                progress.setStatus(1);
                progress.setStudyTime(0);
                progress.setLastVisitTime(LocalDateTime.now());
                studyProgressMapper.insert(progress);
            } else {
                progress.setLastVisitTime(LocalDateTime.now());
                if (progress.getStatus() == 0) {
                    progress.setStatus(1);
                }
                studyProgressMapper.updateById(progress);
            }
            module.setStudyStatus(progress.getStatus());
        }
        return module;
    }
}
