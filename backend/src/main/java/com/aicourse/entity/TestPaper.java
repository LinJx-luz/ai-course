package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("test_paper")
public class TestPaper implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long categoryId;

    private String paperNo;

    private BigDecimal totalScore;

    private BigDecimal earnedScore;

    private Integer choiceCount;

    private Integer judgeCount;

    private Integer essayCount;

    private Integer status;

    private LocalDateTime startTime;

    private LocalDateTime submitTime;

    private Integer duration;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<Map<String, Object>> questions;
}
