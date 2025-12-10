package com.ms.bagutong.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统配置视图对象
 *
 * @author RobustH
 */
@Data
@Schema(description = "系统配置视图对象")
public class SystemConfigVO implements Serializable {

    /**
     * id
     */
    @Schema(description = "配置ID")
    private Long id;

    /**
     * 配置键（唯一）
     */
    @Schema(description = "配置键")
    private String configKey;

    /**
     * 配置值
     */
    @Schema(description = "配置值")
    private String configValue;

    /**
     * 配置类型（STRING/NUMBER/BOOLEAN/JSON）
     */
    @Schema(description = "配置类型")
    private String configType;

    /**
     * 配置描述
     */
    @Schema(description = "配置描述")
    private String description;

    /**
     * 状态（0-禁用 1-启用）
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}
