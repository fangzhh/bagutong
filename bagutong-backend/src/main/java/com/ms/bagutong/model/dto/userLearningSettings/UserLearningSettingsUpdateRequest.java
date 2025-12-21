package com.ms.bagutong.model.dto.userLearningSettings;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新用户学习设置请求
 *
 * @author RobustH
 */
@Schema(description = "用户学习设置更新请求")
@Data
public class UserLearningSettingsUpdateRequest implements Serializable {

    @Schema(description = "设置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "每日学习卡片总数量", example = "50")
    private Integer dailyLearningLimit;

    private static final long serialVersionUID = 1L;
}
