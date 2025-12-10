package com.ms.bagutong.model.dto.systemconfig;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 系统配置查询请求
 *
 * @author RobustH
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统配置查询请求")
public class SystemConfigQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    @Schema(description = "配置ID", example = "1")
    private Long id;

    /**
     * 配置键
     */
    @Schema(description = "配置键", example = "feature_enabled")
    private String configKey;

    /**
     * 配置类型
     */
    @Schema(description = "配置类型", example = "BOOLEAN")
    private String configType;

    /**
     * 配置描述（模糊搜索）
     */
    @Schema(description = "配置描述", example = "功能")
    private String description;

    /**
     * 状态（0-禁用 1-启用）
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

    private static final long serialVersionUID = 1L;
}
