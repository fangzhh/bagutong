package com.ms.bagutong.model.dto.sms;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 验证短信验证码请求
 *
 * @author RobustH
 */
@Data
public class VerifySmsRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 验证码
     */
    private String code;

    /**
     * 验证码类型：login-登录, register-注册, reset-重置密码
     */
    private String type;
}
