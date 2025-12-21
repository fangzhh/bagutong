package com.ms.bagutong.model.dto.userQuestionCard;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询用户题目卡片请求
 *
 * @author RobustH
 */
@Schema(description = "用户题目卡片查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQuestionCardQueryRequest extends PageRequest implements Serializable {

    @Schema(description = "卡片ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "题目ID", example = "1")
    private Long questionId;

    @Schema(description = "题库ID", example = "1")
    private Long questionBankId;

    @Schema(description = "卡片类型：0新题/1学习中/2复习中/3重新学习", example = "0")
    private Integer cardType;

    @Schema(description = "队列状态：0新题队列/1学习队列/2复习队列/-1暂停/-2埋藏", example = "0")
    private Integer queueStatus;

    @Schema(description = "到期时间小于等于（用于查询到期卡片）", example = "20231225")
    private Integer dueDateLe;

    @Schema(description = "标记位", example = "1")
    private Integer flags;

    private static final long serialVersionUID = 1L;
}
