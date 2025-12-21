package com.ms.bagutong.model.dto.userQuestionCard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新用户题目卡片请求
 *
 * @author RobustH
 */
@Schema(description = "用户题目卡片更新请求")
@Data
public class UserQuestionCardUpdateRequest implements Serializable {

    @Schema(description = "卡片ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "卡片类型：0新题/1学习中/2复习中/3重新学习", example = "1")
    private Integer cardType;

    @Schema(description = "队列状态：0新题队列/1学习队列/2复习队列/-1暂停/-2埋藏", example = "1")
    private Integer queueStatus;

    @Schema(description = "到期时间", example = "20231225")
    private Integer dueDate;

    @Schema(description = "当前间隔（天）", example = "1")
    private Integer intervalDays;

    @Schema(description = "难度系数（千分比）", example = "2500")
    private Integer easeFactor;

    @Schema(description = "总复习次数", example = "5")
    private Integer reviewCount;

    @Schema(description = "遗忘次数", example = "1")
    private Integer lapseCount;

    @Schema(description = "剩余学习步骤", example = "2")
    private Integer remainingSteps;

    @Schema(description = "FSRS核心数据（JSON格式）", example = "{\"stability\":2.5,\"difficulty\":4.0}")
    private String fsrsCardJson;

    @Schema(description = "标记位（收藏/重点等）", example = "1")
    private Integer flags;

    private static final long serialVersionUID = 1L;
}
