package com.ms.bagutong.model.dto.email;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 邮箱登录请求
 *
 * @author RobustH
 */
@Schema(description = "邮箱登录请求")
@Data
public class EmailLoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "邮箱地址", example = "user@example.com")
    private String email;

    @Schema(description = "验证码", example = "123456")
    private String code;
}
