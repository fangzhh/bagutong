package com.ms.bagutong.model.dto.user;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户创建请求
 *
 * @author RobustH
 */
@Schema(description = "用户创建请求")
@Data
public class UserAddRequest implements Serializable {

    @Schema(description = "用户昵称", example = "张三")
    private String userName;

    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "zhangsan")
    private String userAccount;

    @Schema(description = "用户头像URL", example = "https://example.com/avatar.jpg")
    private String userAvatar;

    @Schema(description = "用户角色", requiredMode = Schema.RequiredMode.REQUIRED, example = "user", allowableValues = {"user", "admin"})
    private String userRole;

    private static final long serialVersionUID = 1L;
}