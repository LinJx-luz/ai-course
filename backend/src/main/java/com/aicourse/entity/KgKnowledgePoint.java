package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识点实体类
 * 对应数据库中的 kg_knowledge_point 表
 * 存储知识图谱中最细粒度的知识点信息
 */
@Data
@TableName("kg_knowledge_point")
public class KgKnowledgePoint {

    /**
     * 知识点ID（自增主键）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属小模块ID
     */
    private Long smallModuleId;

    /**
     * 知识点名称
     */
    private String name;

    /**
     * 知识点简要描述
     */
    private String description;

    /**
     * 知识点详细内容（Markdown格式）
     */
    private String content;

    /**
     * 推荐资源类型（如：video、article、course等）
     */
    private String resourceType;

    /**
     * 外部链接（JSON数组格式）
     */
    private String externalLinks;

    /**
     * 知识点简介/导学
     */
    private String introduction;

    /**
     * 评测建议/评价方式
     */
    private String evaluation;

    /**
     * 视频URL
     */
    private String videoUrl;

    /**
     * 视频标题
     */
    private String videoTitle;

    /**
     * 推荐资源URL
     */
    private String resourceUrl;

    /**
     * 代码示例（Markdown格式）
     */
    private String codeExample;

    /**
     * 难度等级（1-5，5为最难）
     */
    private Integer difficulty;

    /**
     * 预估学习时长（分钟）
     */
    private Integer estimatedTime;

    /**
     * 排序序号
     */
    private Integer orderNum;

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
     * 所属小模块名称（非数据库字段）
     */
    @TableField(exist = false)
    private String smallModuleName;

    /**
     * 所属大模块名称（非数据库字段）
     */
    @TableField(exist = false)
    private String bigModuleName;

    /**
     * 所属根节点名称（非数据库字段）
     */
    @TableField(exist = false)
    private String rootName;

    /**
     * 用户学习状态（非数据库字段，0-未学习，1-学习中，2-已完成）
     */
    @TableField(exist = false)
    private Integer studyStatus;

    /**
     * 用户学习时长（非数据库字段，单位：分钟）
     */
    @TableField(exist = false)
    private Integer studyTime;

    /**
     * 关联知识点列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<KgKnowledgePoint> relatedPoints;

    /**
     * 已完成数量（非数据库字段，用于统计）
     */
    @TableField(exist = false)
    private Integer completedCount;

    /**
     * 总数量（非数据库字段，用于统计）
     */
    @TableField(exist = false)
    private Integer totalCount;
}