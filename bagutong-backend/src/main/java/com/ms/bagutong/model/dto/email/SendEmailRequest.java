package com.ms.bagutong.model.dto.email;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 发送邮箱验证码请求
 *
 * @author RobustH
 */
@Schema(description = "发送邮箱验证码请求")
@Data
public class SendEmailRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱地址", example = "user@example.com")
    private String email;

    @Schema(description = "验证码类型：login-登录, register-注册, reset-重置密码", example = "login")
    private String type;
}
