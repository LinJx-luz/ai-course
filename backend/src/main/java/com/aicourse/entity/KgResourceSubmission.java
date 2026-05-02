package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("kg_resource_submission")
public class KgResourceSubmission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long knowledgePointId;

    private Long userId;

    private String userName;

    private String title;

    private String url;

    private String description;

    private String content;

    private String reason;

    private Integer status;

    private Long reviewerId;

    private String reviewerName;

    private String reviewComment;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String knowledgePointName;
}