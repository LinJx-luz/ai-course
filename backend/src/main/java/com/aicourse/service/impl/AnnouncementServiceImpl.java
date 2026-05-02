package com.aicourse.service.impl;

import com.aicourse.entity.Announcement;
import com.aicourse.mapper.AnnouncementMapper;
import com.aicourse.service.AnnouncementService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {
}
