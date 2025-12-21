package com.ms.bagutong.model.dto.userQuestionCard;

import io.github.openspacedrepetition.Rating;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户题目卡片复习请求（FSRS算法评分）
 *
 * @author RobustH
 */
@Schema(description = "用户题目卡片复习请求")
@Data
public class UserQuestionCardReviewRequest implements Serializable {

    @Schema(description = "卡片ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "评分：1-不会/2-模糊/4-掌握", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Rating rating;

    private static final long serialVersionUID = 1L;
}
