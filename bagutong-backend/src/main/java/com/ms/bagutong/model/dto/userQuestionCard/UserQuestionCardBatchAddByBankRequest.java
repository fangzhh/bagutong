package com.ms.bagutong.model.dto.userQuestionCard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 根据题库批量添加用户题目卡片请求
 *
 * @author RobustH
 */
@Schema(description = "根据题库批量添加用户题目卡片请求")
@Data
public class UserQuestionCardBatchAddByBankRequest implements Serializable {

    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long questionBankId;

    private static final long serialVersionUID = 1L;
}
