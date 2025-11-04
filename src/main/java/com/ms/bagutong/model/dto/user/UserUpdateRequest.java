package com.ms.bagutong.model.dto.user;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户更新请求
 *
 * @author RobustH
 */
@Schema(description = "用户更新请求")
@Data
public class UserUpdateRequest implements Serializable {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "用户昵称", example = "张三")
    private String userName;

    @Schema(description = "用户头像URL", example = "https://example.com/avatar.jpg")
    private String userAvatar;

    @Schema(description = "用户简介", example = "这是我的个人简介")
    private String userProfile;

    @Schema(description = "用户角色", example = "user", allowableValues = {"user", "admin", "ban"})
    private String userRole;

    private static final long serialVersionUID = 1L;
}