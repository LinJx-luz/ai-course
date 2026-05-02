package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tech_article")
public class TechArticle implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String summary;

    private String content;

    private String coverUrl;

    private String category;

    private String tags;

    private String source;

    private String sourceUrl;

    private String author;

    private Long userId;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private Integer status;

    private Integer isOriginal;

    private Integer isTop;

    private Integer rewardPoints;

    private String rejectReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime publishTime;
}
