package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("competition")
public class Competition implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String level;

    private String organizer;

    private String description;

    private String content;

    private String requirements;

    private String awards;

    private LocalDateTime registrationStart;

    private LocalDateTime registrationEnd;

    private LocalDateTime competitionStart;

    private LocalDateTime competitionEnd;

    private String status;

    private String coverImage;

    private String attachmentUrl;

    private Integer viewCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
