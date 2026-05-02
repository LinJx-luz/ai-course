package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 评测排名实体类
 * 对应数据库中的 assessment_ranking 表
 * 存储用户的综合评测排名信息
 */
@Data
@TableName("assessment_ranking")
public class AssessmentRanking {

    /**
     * 排名记录ID（自增主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 综合评测总分
     */
    private BigDecimal totalScore;

    /**
     * 用户在所有用户中的排名（1为最高）
     */
    private Integer overallRank;

    /**
     * 参与排名的总用户数
     */
    private Integer totalUsers;

    /**
     * 评测周期（如：all表示全部时间段）
     */
    private String assessPeriod;

    /**
     * 评测周期开始日期
     */
    private LocalDate periodStart;

    /**
     * 评测周期结束日期
     */
    private LocalDate periodEnd;

    /**
     * 创建时间（自动填充）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间（自动填充）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ========== 以下为非数据库字段（用于关联查询） ==========

    /**
     * 用户名（非数据库字段，用于排行榜展示）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 用户头像（非数据库字段，用于排行榜展示）
     */
    @TableField(exist = false)
    private String avatar;
}