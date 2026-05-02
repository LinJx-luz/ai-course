package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("kg_roadmap_item")
public class RoadmapItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long topicId;

    private String name;

    private Integer orderNum;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}