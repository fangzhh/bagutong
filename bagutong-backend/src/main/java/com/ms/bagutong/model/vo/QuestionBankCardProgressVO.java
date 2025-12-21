package com.ms.bagutong.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 题库卡片进度视图
 *
 * @author RobustH
 */
@Schema(description = "题库卡片进度视图")
@Data
public class QuestionBankCardProgressVO implements Serializable {

    @Schema(description = "题库ID")
    private Long questionBankId;

    @Schema(description = "题库标题")
    private String title;

    @Schema(description = "题库描述")
    private String description;

    @Schema(description = "题库图片")
    private String picture;

    @Schema(description = "题库中的总题目数")
    private Long totalQuestions;

    @Schema(description = "已创建的卡片总数")
    private Long totalCards;

    @Schema(description = "新卡片数量（不计入进度）")
    private Long newCards;

    @Schema(description = "已学习卡片数量（学习中+复习中，计入进度）")
    private Long learnedCards;

    @Schema(description = "学习进度百分比（0-100）")
    private Double progressPercentage;

    private static final long serialVersionUID = 1L;
}
