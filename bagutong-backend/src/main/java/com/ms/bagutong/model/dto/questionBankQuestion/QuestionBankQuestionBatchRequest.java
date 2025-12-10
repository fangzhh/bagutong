package com.ms.bagutong.model.dto.questionBankQuestion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量修改题目所属题库请求
 *
 * @author RobustH
 */
@Schema(description = "批量修改题目所属题库请求")
@Data
public class QuestionBankQuestionBatchRequest implements Serializable {

    /**
     * 题目ID列表
     */
    @Schema(description = "题目ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    private List<Long> questionIdList;

    /**
     * 题库ID
     */
    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionBankId;

    private static final long serialVersionUID = 1L;
}

