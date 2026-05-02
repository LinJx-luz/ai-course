package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("wechat_account")
public class WechatAccount implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String description;

    private String qrCodeUrl;

    private String accountId;

    private String category;

    private String tags;

    private String recommendReason;

    private Integer articleCount;

    private Integer followerCount;

    private Integer viewCount;

    private Integer likeCount;

    private Integer status;

    private Integer isOfficial;

    private Long userId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
