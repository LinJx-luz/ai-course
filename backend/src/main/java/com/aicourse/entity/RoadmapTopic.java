package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("kg_roadmap_topic")
public class RoadmapTopic {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roadmapId;

    private String name;

    private Integer orderNum;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<RoadmapItem> items;
}