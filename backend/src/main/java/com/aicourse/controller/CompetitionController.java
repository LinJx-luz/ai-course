package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.Competition;
import com.aicourse.service.CompetitionService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/competition")
public class CompetitionController {

    @Autowired
    private CompetitionService competitionService;

    @GetMapping("/list")
    public Result<List<Competition>> list(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String status) {
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        if (level != null && !level.isEmpty()) {
            wrapper.eq("level", level);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        List<Competition> list = competitionService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        if (level != null && !level.isEmpty()) {
            wrapper.eq("level", level);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("name", keyword);
        }
        wrapper.orderByDesc("create_time");
        Page<Competition> page = competitionService.page(new Page<>(pageNum, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Competition> detail(@PathVariable Long id) {
        Competition competition = competitionService.getDetail(id);
        if (competition == null) {
            return Result.error("竞赛不存在");
        }
        return Result.success(competition);
    }

    @PostMapping
    public Result<Competition> create(@RequestBody Competition competition) {
        Competition created = competitionService.createCompetition(competition);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result<Competition> update(@PathVariable Long id, @RequestBody Competition competition) {
        Competition updated = competitionService.updateCompetition(id, competition);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        competitionService.deleteCompetition(id);
        return Result.success(null);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", competitionService.count());
        stats.put("national", competitionService.count(new QueryWrapper<Competition>().eq("level", "national")));
        stats.put("provincial", competitionService.count(new QueryWrapper<Competition>().eq("level", "provincial")));
        stats.put("school", competitionService.count(new QueryWrapper<Competition>().eq("level", "school")));
        stats.put("registering", competitionService.count(new QueryWrapper<Competition>().eq("status", "registering")));
        stats.put("ongoing", competitionService.count(new QueryWrapper<Competition>().eq("status", "ongoing")));
        return Result.success(stats);
    }
}
