package com.ms.bagutong.model.dto.userLearningSettings;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询用户学习设置请求
 *
 * @author RobustH
 */
@Schema(description = "用户学习设置查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class UserLearningSettingsQueryRequest extends PageRequest implements Serializable {

    @Schema(description = "设置ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "题库ID（为null表示查询全局设置）", example = "1")
    private Long questionBankId;

    private static final long serialVersionUID = 1L;
}
