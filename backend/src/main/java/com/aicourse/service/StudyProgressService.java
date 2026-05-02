package com.aicourse.service;

import com.aicourse.entity.StudyProgress;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface StudyProgressService extends IService<StudyProgress> {
    boolean markAsLearned(Long userId, Long smallModuleId);
    boolean markKnowledgePointLearned(Long userId, Long knowledgePointId);
    Map<String, Object> getUserProgress(Long userId);
    Map<String, Integer> getModuleProgress(Long userId, Long smallModuleId);
}
