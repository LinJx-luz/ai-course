package com.aicourse.service.impl;

import com.aicourse.entity.KgKnowledgePoint;
import com.aicourse.entity.KgSmallModule;
import com.aicourse.entity.StudyProgress;
import com.aicourse.mapper.KgKnowledgePointMapper;
import com.aicourse.mapper.KgSmallModuleMapper;
import com.aicourse.mapper.StudyProgressMapper;
import com.aicourse.service.StudyProgressService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学习进度服务实现类
 * 处理用户学习进度相关的业务逻辑，包括标记学习状态、获取学习统计等
 */
@Service
public class StudyProgressServiceImpl extends ServiceImpl<StudyProgressMapper, StudyProgress> implements StudyProgressService {

    @Autowired
    private StudyProgressMapper studyProgressMapper;

    @Autowired
    private KgSmallModuleMapper kgSmallModuleMapper;

    @Autowired
    private KgKnowledgePointMapper kgKnowledgePointMapper;

    /**
     * 标记整个小模块为已学习
     * @param userId 用户ID
     * @param smallModuleId 小模块ID
     * @return 是否成功
     */
    @Override
    public boolean markAsLearned(Long userId, Long smallModuleId) {
        // 查找是否已有该模块的学习记录（知识点ID为空的记录表示整个模块）
        StudyProgress progress = getOne(new LambdaQueryWrapper<StudyProgress>()
                .eq(StudyProgress::getUserId, userId)
                .eq(StudyProgress::getSmallModuleId, smallModuleId)
                .isNull(StudyProgress::getKnowledgePointId));

        if (progress == null) {
            // 没有记录，创建新记录
            progress = new StudyProgress();
            progress.setUserId(userId);
            progress.setSmallModuleId(smallModuleId);
            progress.setStatus(2);  // 2表示已完成
            progress.setStudyTime(0);
            progress.setLastVisitTime(LocalDateTime.now());
            return save(progress);
        } else {
            // 已有记录，更新状态
            progress.setStatus(2);
            progress.setLastVisitTime(LocalDateTime.now());
            return updateById(progress);
        }
    }

    /**
     * 标记单个知识点为已学习
     * @param userId 用户ID
     * @param knowledgePointId 知识点ID
     * @return 是否成功
     */
    @Override
    public boolean markKnowledgePointLearned(Long userId, Long knowledgePointId) {
        // 先获取知识点信息以获取所属模块ID
        KgKnowledgePoint point = kgKnowledgePointMapper.selectById(knowledgePointId);
        if (point == null) {
            return false;
        }

        // 查找该知识点的学习记录
        StudyProgress progress = getOne(new LambdaQueryWrapper<StudyProgress>()
                .eq(StudyProgress::getUserId, userId)
                .eq(StudyProgress::getKnowledgePointId, knowledgePointId));

        if (progress == null) {
            // 没有记录，创建新记录
            progress = new StudyProgress();
            progress.setUserId(userId);
            progress.setSmallModuleId(point.getSmallModuleId());
            progress.setKnowledgePointId(knowledgePointId);
            progress.setStatus(2);  // 2表示已完成
            progress.setStudyTime(0);
            progress.setLastVisitTime(LocalDateTime.now());
            return save(progress);
        } else {
            // 已有记录，更新状态
            progress.setStatus(2);
            progress.setLastVisitTime(LocalDateTime.now());
            return updateById(progress);
        }
    }

    /**
     * 获取用户的学习进度统计
     * @param userId 用户ID
     * @return 包含总模块数、已完成模块数、总学习时长、总知识点数、已完成知识点数等
     */
    @Override
    public Map<String, Object> getUserProgress(Long userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取所有小模块数量
            List<KgSmallModule> allModules = kgSmallModuleMapper.selectList(
                    new LambdaQueryWrapper<KgSmallModule>().eq(KgSmallModule::getStatus, 1));
            int totalModules = allModules != null ? allModules.size() : 0;

            // 获取已完成的模块数量
            int completedCount = studyProgressMapper.getCompletedCount(userId);

            // 获取总学习时长（分钟）
            Integer totalStudyTime = studyProgressMapper.getTotalStudyTime(userId);
            if (totalStudyTime == null) {
                totalStudyTime = 0;
            }

            // 获取所有知识点数量
            List<KgKnowledgePoint> allPoints = kgKnowledgePointMapper.selectList(
                    new LambdaQueryWrapper<KgKnowledgePoint>().eq(KgKnowledgePoint::getStatus, 1));
            int totalPoints = allPoints != null ? allPoints.size() : 0;

            // 获取已完成的知识点数量（状态为2且知识点ID不为空）
            long completedPoints = 0;
            try {
                completedPoints = count(new LambdaQueryWrapper<StudyProgress>()
                        .eq(StudyProgress::getUserId, userId)
                        .eq(StudyProgress::getStatus, 2)
                        .isNotNull(StudyProgress::getKnowledgePointId));
            } catch (Exception e) {
                completedPoints = 0;
            }

            // 组装结果
            result.put("totalModules", totalModules);
            result.put("completedModules", completedCount);
            result.put("totalStudyTime", totalStudyTime);
            result.put("progress", totalModules > 0 ? (completedCount * 100.0 / totalModules) : 0);
            result.put("totalPoints", totalPoints);
            result.put("completedPoints", completedPoints);
            result.put("pointsProgress", totalPoints > 0 ? (completedPoints * 100.0 / totalPoints) : 0);
        } catch (Exception e) {
            // 发生异常时返回空数据
            result.put("totalModules", 0);
            result.put("completedModules", 0);
            result.put("totalStudyTime", 0);
            result.put("progress", 0);
            result.put("totalPoints", 0);
            result.put("completedPoints", 0);
            result.put("pointsProgress", 0);
        }

        return result;
    }

    /**
     * 获取指定模块的学习进度
     * @param userId 用户ID
     * @param smallModuleId 小模块ID
     * @return 包含该模块的总知识点数和已完成知识点数
     */
    @Override
    public Map<String, Integer> getModuleProgress(Long userId, Long smallModuleId) {
        Map<String, Integer> result = new HashMap<>();

        // 获取该模块的知识点总数
        Long totalLong = kgKnowledgePointMapper.selectCount(
                new LambdaQueryWrapper<KgKnowledgePoint>()
                        .eq(KgKnowledgePoint::getSmallModuleId, smallModuleId)
                        .eq(KgKnowledgePoint::getStatus, 1));
        int total = totalLong != null ? totalLong.intValue() : 0;

        // 获取该模块已完成的知识点数
        Integer completedInt = studyProgressMapper.getCompletedCountByModule(userId, smallModuleId);
        int completed = completedInt != null ? completedInt : 0;

        result.put("total", total);
        result.put("completed", completed);

        return result;
    }
}