package com.aicourse.service.impl;

import com.aicourse.entity.CodeRecord;
import com.aicourse.mapper.CodeRecordMapper;
import com.aicourse.service.CodeRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class CodeRecordServiceImpl extends ServiceImpl<CodeRecordMapper, CodeRecord> implements CodeRecordService {
}
