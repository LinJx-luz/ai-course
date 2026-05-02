package com.aicourse.service;

import com.aicourse.entity.Competition;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CompetitionService extends IService<Competition> {

    List<Competition> getAllCompetitions();

    List<Competition> getByStatus(String status);

    List<Competition> getByLevel(String level);

    Competition getDetail(Long id);

    Competition createCompetition(Competition competition);

    Competition updateCompetition(Long id, Competition competition);

    void deleteCompetition(Long id);
}
