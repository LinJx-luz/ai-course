package com.aicourse.service.impl;

import com.aicourse.entity.ChatHistory;
import com.aicourse.mapper.ChatHistoryMapper;
import com.aicourse.service.ChatHistoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {
}
