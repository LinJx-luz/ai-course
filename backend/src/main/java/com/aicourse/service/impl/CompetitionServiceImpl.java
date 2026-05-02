package com.aicourse.service.impl;

import com.aicourse.entity.Competition;
import com.aicourse.mapper.CompetitionMapper;
import com.aicourse.service.CompetitionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition> implements CompetitionService {

    @Autowired
    private CompetitionMapper competitionMapper;

    @Override
    public List<Competition> getAllCompetitions() {
        return competitionMapper.getAllCompetitions();
    }

    @Override
    public List<Competition> getByStatus(String status) {
        return competitionMapper.getByStatus(status);
    }

    @Override
    public List<Competition> getByLevel(String level) {
        return competitionMapper.getByLevel(level);
    }

    @Override
    public Competition getDetail(Long id) {
        competitionMapper.incrementViewCount(id);
        return getById(id);
    }

    @Override
    public Competition createCompetition(Competition competition) {
        competition.setCreateTime(LocalDateTime.now());
        competition.setUpdateTime(LocalDateTime.now());
        competition.setViewCount(0);
        save(competition);
        return competition;
    }

    @Override
    public Competition updateCompetition(Long id, Competition competition) {
        Competition existing = getById(id);
        if (existing == null) {
            throw new RuntimeException("竞赛不存在");
        }
        competition.setId(id);
        competition.setUpdateTime(LocalDateTime.now());
        competition.setCreateTime(existing.getCreateTime());
        competition.setViewCount(existing.getViewCount());
        updateById(competition);
        return competition;
    }

    @Override
    public void deleteCompetition(Long id) {
        removeById(id);
    }
}
