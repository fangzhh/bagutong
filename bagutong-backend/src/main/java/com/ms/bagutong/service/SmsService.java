package com.ms.bagutong.service;

/**
 * 短信服务接口
 *
 * @author RobustH
 */
public interface SmsService {

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param type  验证码类型：login-登录, register-注册, reset-重置密码
     * @return 是否发送成功
     */
    boolean sendVerifyCode(String phone, String type);

    /**
     * 验证短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @param type  验证码类型
     * @return 是否验证成功
     */
    boolean verifyCode(String phone, String code, String type);

    /**
     * 一键登录 - 获取手机号
     * 通过阿里云号码认证服务获取手机号
     *
     * @param accessToken 客户端SDK获取的token
     * @return 手机号
     */
    String getPhoneByToken(String accessToken);
}
