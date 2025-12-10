package com.ms.bagutong.model.dto.questionBankQuestion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 更新题库题目关联请求
 *
 * @author RobustH
 */
@Schema(description = "题库题目关联更新请求")
@Data
public class QuestionBankQuestionUpdateRequest implements Serializable {

    /**
     * id
     */
    @Schema(description = "关联ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 标题
     */
    @Schema(description = "标题", example = "什么是Java多态？")
    private String title;

    /**
     * 内容
     */
    @Schema(description = "内容", example = "请详细说明Java中的多态性及其实现方式")
    private String content;

    /**
     * 标签列表
     */
    @Schema(description = "标签列表", example = "[\"Java\", \"面向对象\"]")
    private List<String> tags;

    private static final long serialVersionUID = 1L;
}