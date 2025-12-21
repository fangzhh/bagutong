package com.ms.bagutong.model.dto.userLearningSettings;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建用户学习设置请求
 *
 * @author RobustH
 */
@Schema(description = "用户学习设置创建请求")
@Data
public class UserLearningSettingsAddRequest implements Serializable {

    @Schema(description = "题库ID（为null表示全局设置）", example = "1")
    private Long questionBankId;

    @Schema(description = "每日学习卡片总数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
    private Integer dailyLearningLimit;

    private static final long serialVersionUID = 1L;
}
