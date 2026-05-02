package com.aicourse.controller;

import com.aicourse.common.PageResult;
import com.aicourse.common.Result;
import com.aicourse.entity.Announcement;
import com.aicourse.service.AnnouncementService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/list")
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishTime);
        Page<Announcement> result = announcementService.page(pageParam, wrapper);

        PageResult<Announcement> pageResult = new PageResult<>(
                result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Announcement> getDetail(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement != null && announcement.getStatus() == 1) {
            announcement.setViewCount(announcement.getViewCount() + 1);
            announcementService.updateById(announcement);
            return Result.success(announcement);
        }
        return Result.error("公告不存在");
    }
}
