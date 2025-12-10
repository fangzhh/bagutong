package com.ms.bagutong.model.dto.systemconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 系统配置创建请求
 *
 * @author RobustH
 */
@Data
@Schema(description = "系统配置创建请求")
public class SystemConfigAddRequest implements Serializable {

    /**
     * 配置键（唯一）
     */
    @Schema(description = "配置键（唯一）", example = "feature_enabled")
    private String configKey;

    /**
     * 配置值
     */
    @Schema(description = "配置值", example = "true")
    private String configValue;

    /**
     * 配置类型（STRING/NUMBER/BOOLEAN/JSON）
     */
    @Schema(description = "配置类型", example = "BOOLEAN")
    private String configType;

    /**
     * 配置描述
     */
    @Schema(description = "配置描述", example = "是否开启某功能")
    private String description;

    /**
     * 状态（0-禁用 1-启用）
     */
    @Schema(description = "状态（0-禁用 1-启用）", example = "1")
    private Integer status;

    private static final long serialVersionUID = 1L;
}
