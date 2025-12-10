package com.ms.bagutong.model.dto.questionBankQuestion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建题库题目关联请求
 *
 * @author RobustH
 */
@Schema(description = "题库题目关联创建请求")
@Data
public class QuestionBankQuestionAddRequest implements Serializable {

    /**
     * 题库id
     */
    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionBankId;

    /**
     * 题目id
     */
    @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionId;

    private static final long serialVersionUID = 1L;
}