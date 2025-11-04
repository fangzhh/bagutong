package com.ms.bagutong.model.dto.questionBankQuestion;

import com.ms.bagutong.common.PageRequest;
import com.sun.jdi.LongValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询题库题目关联请求
 *
 * @author RobustH
 */
@Schema(description = "题库题目关联查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionBankQuestionQueryRequest extends PageRequest implements Serializable {

    @Schema(description = "关联ID", example = "1")
    private Long id;

    @Schema(description = "排除的关联ID", example = "1")
    private Long notId;

    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionBankId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;


    private static final long serialVersionUID = 1L;
}