package com.aicourse.service;

import com.aicourse.entity.AssessmentRanking;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface AssessmentRankingService extends IService<AssessmentRanking> {

    List<AssessmentRanking> getTopRankings(String period, int limit);

    AssessmentRanking getUserRanking(Long userId, String period);

    void updateRanking(Long userId);

    Map<String, Object> getRankingOverview(Long userId);
}
