package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评测分类实体类
 * 对应数据库中的 assessment_category 表
 * 定义能力评测的分类维度，如专业知识、实践应用等
 */
@Data
@TableName("assessment_category")
public class AssessmentCategory {

    /**
     * 分类ID（自增主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类名称（如：专业知识能力、实践应用能力等）
     */
    private String name;

    /**
     * 分类代码（如：professional_knowledge、practical_ability等）
     */
    private String code;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 权重（用于计算综合评测得分）
     */
    private BigDecimal weight;

    /**
     * 图标类名
     */
    private String icon;

    /**
     * 颜色值（用于前端显示）
     */
    private String color;

    /**
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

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
     * 用户在当前分类的得分（非数据库字段）
     */
    @TableField(exist = false)
    private BigDecimal score;

    /**
     * 当前分类的满分（非数据库字段）
     */
    @TableField(exist = false)
    private BigDecimal maxScore;

    /**
     * 用户在当前分类的排名（非数据库字段）
     */
    @TableField(exist = false)
    private Integer rank;

    /**
     * 当前分类的总用户数（非数据库字段）
     */
    @TableField(exist = false)
    private Integer totalUsers;
}