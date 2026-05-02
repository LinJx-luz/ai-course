package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("quiz_record")
public class QuizRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long quizId;

    private Integer score;

    private Integer totalScore;

    private Integer correctCount;

    private Integer totalCount;

    private Integer duration;

    private LocalDateTime submitTime;

    @TableField(exist = false)
    private String quizTitle;
}
