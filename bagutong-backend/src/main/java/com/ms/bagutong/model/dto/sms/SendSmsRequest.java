package com.ms.bagutong.model.dto.sms;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 发送短信验证码请求
 *
 * @author RobustH
 */
@Data
public class SendSmsRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 国家代码（如 +86）
     */
    private String countryCode;

    /**
     * 验证码类型：login-登录, register-注册, reset-重置密码
     */
    private String type;
}
