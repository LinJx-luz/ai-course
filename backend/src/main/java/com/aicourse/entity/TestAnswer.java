package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("test_answer")
public class TestAnswer implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long paperId;

    private Long questionId;

    private String userAnswer;

    private Integer isCorrect;

    private BigDecimal earnedScore;

    private String comment;

    private LocalDateTime answerTime;

    @TableField(exist = false)
    private QuestionBank question;
}
