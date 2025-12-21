package com.ms.bagutong.model.dto.userQuestionCard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建用户题目卡片请求
 *
 * @author RobustH
 */
@Schema(description = "用户题目卡片创建请求")
@Data
public class UserQuestionCardAddRequest implements Serializable {

    @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionId;

    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionBankId;

    private static final long serialVersionUID = 1L;
}
