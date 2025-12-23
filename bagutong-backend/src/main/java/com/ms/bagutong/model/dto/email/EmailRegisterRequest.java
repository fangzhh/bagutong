package com.ms.bagutong.model.dto.email;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 邮箱注册请求
 *
 * @author RobustH
 */
@Schema(description = "邮箱注册请求")
@Data
public class EmailRegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱地址", example = "user@example.com")
    private String email;

    @Schema(description = "验证码", example = "123456")
    private String verifyCode;

    @Schema(description = "用户密码", example = "12345678")
    private String userPassword;

    @Schema(description = "确认密码", example = "12345678")
    private String checkPassword;
}
