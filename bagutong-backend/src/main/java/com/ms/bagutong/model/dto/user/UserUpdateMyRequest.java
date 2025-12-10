package com.ms.bagutong.model.dto.user;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户更新个人信息请求
 *
 * @author RobustH
 */
@Schema(description = "用户更新个人信息请求")
@Data
public class UserUpdateMyRequest implements Serializable {

    @Schema(description = "用户昵称", example = "张三")
    private String userName;

    @Schema(description = "用户头像URL", example = "https://example.com/avatar.jpg")
    private String userAvatar;

    @Schema(description = "用户简介", example = "这是我的个人简介")
    private String userProfile;

    private static final long serialVersionUID = 1L;
}