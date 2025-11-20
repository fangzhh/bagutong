package com.ms.bagutong.model.dto.user;

import com.ms.bagutong.common.PageRequest;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询请求
 *
 * @author RobustH
 */
@Schema(description = "用户查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "微信开放平台ID")
    private String unionId;

    @Schema(description = "微信公众号OpenID")
    private String mpOpenId;

    @Schema(description = "用户昵称", example = "张三")
    private String userName;

    @Schema(description = "用户简介")
    private String userProfile;

    @Schema(description = "用户角色", example = "user", allowableValues = {"user", "admin", "ban"})
    private String userRole;

    private static final long serialVersionUID = 1L;
}