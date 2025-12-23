package com.ms.bagutong.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.service.EmailService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 邮件服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    /**
     * 验证码 Redis Key 前缀
     */
    private static final String EMAIL_CODE_PREFIX = "email:code:";

    /**
     * 验证码有效期（分钟）
     */
    private static final long CODE_EXPIRE_MINUTES = 5;

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    @Resource
    private RedissonClient redissonClient;

    @Value("${spring.mail.host}")
    private String mailHost;

    @Value("${spring.mail.port}")
    private Integer mailPort;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Override
    public boolean sendVerifyCode(String email, String type) {
        // 1. 参数校验
        if (StringUtils.isBlank(email)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱地址不能为空");
        }
        if (!isValidEmail(email)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱地址格式不正确");
        }
        if (StringUtils.isBlank(type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "验证码类型不能为空");
        }

        // 2. 检查是否频繁发送（1分钟内只能发送一次）
        String redisKey = EMAIL_CODE_PREFIX + type + ":" + email;
        RBucket<String> bucket = redissonClient.getBucket(redisKey);
        String existingCode = bucket.get();
        if (StringUtils.isNotBlank(existingCode)) {
            long ttl = bucket.remainTimeToLive() / 1000; // 转换为秒
            if (ttl > (CODE_EXPIRE_MINUTES - 1) * 60) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "验证码发送过于频繁，请稍后再试");
            }
        }

        // 3. 生成6位随机验证码
        String code = RandomUtil.randomNumbers(CODE_LENGTH);

        // 4. 使用 Hutool 发送邮件
        try {
            // 创建邮件账户配置
            MailAccount account = new MailAccount();
            account.setHost(mailHost);
            account.setPort(mailPort);
            account.setAuth(true);
            account.setFrom(mailUsername);
            account.setUser(mailUsername);
            account.setPass(mailPassword);
            account.setStarttlsEnable(true);
            account.setSslEnable(false);        // 必须设为 false

            // 根据类型设置邮件主题和内容
            String subject = getEmailSubject(type);
            String content = getEmailContent(code, type);

            // 发送邮件
            MailUtil.send(account, email, subject, content, true);
            
            log.info("发送验证码到邮箱: {}, 验证码: {}, 类型: {}", email, code, type);

            // 5. 将验证码存入 Redis，设置过期时间
            bucket.set(code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            return true;
        } catch (Exception e) {
            log.error("发送验证码失败, email: {}, type: {}", email, type, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "发送验证码失败");
        }
    }

    @Override
    public boolean verifyCode(String email, String code, String type) {
        // 1. 参数校验
        if (StringUtils.isAnyBlank(email, code, type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }

        // 2. 从 Redis 获取验证码
        String redisKey = EMAIL_CODE_PREFIX + type + ":" + email;
        RBucket<String> bucket = redissonClient.getBucket(redisKey);
        String savedCode = bucket.get();

        if (StringUtils.isBlank(savedCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "验证码已过期，请重新获取");
        }

        // 3. 验证码比对
        if (!savedCode.equals(code)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "验证码错误");
        }

        // 4. 验证成功后删除验证码
        bucket.delete();

        return true;
    }

    /**
     * 校验邮箱格式
     *
     * @param email 邮箱地址
     * @return 是否有效
     */
    private boolean isValidEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        // 邮箱正则
        return email.matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    }

    /**
     * 获取邮件主题
     *
     * @param type 验证码类型
     * @return 邮件主题
     */
    private String getEmailSubject(String type) {
        return switch (type) {
            case "login" -> "【八股通】登录验证码";
            case "register" -> "【八股通】注册验证码";
            case "reset" -> "【八股通】重置密码验证码";
            default -> "【八股通】验证码";
        };
    }

    /**
     * 获取邮件内容
     *
     * @param code 验证码
     * @param type 验证码类型
     * @return 邮件内容
     */
    private String getEmailContent(String code, String type) {
        String action = switch (type) {
            case "login" -> "登录";
            case "register" -> "注册";
            case "reset" -> "重置密码";
            default -> "验证";
        };

        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f9f9f9; border-radius: 10px;">
                        <h2 style="color: #3b82f6; text-align: center;">八股通</h2>
                        <div style="background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                            <p>您好，</p>
                            <p>您正在进行<strong>%s</strong>操作，您的验证码是：</p>
                            <div style="text-align: center; margin: 30px 0;">
                                <span style="display: inline-block; padding: 15px 30px; background: linear-gradient(135deg, #3b82f6 0%%, #9333ea 100%%); color: white; font-size: 24px; font-weight: bold; letter-spacing: 5px; border-radius: 8px;">%s</span>
                            </div>
                            <p style="color: #666;">验证码有效期为 <strong>%d 分钟</strong>，请尽快完成验证。</p>
                            <p style="color: #999; font-size: 14px; margin-top: 30px;">如果这不是您本人的操作，请忽略此邮件。</p>
                        </div>
                        <p style="text-align: center; color: #999; font-size: 12px; margin-top: 20px;">
                            此邮件由系统自动发送，请勿回复。
                        </p>
                    </div>
                </body>
                </html>
                """, action, code, CODE_EXPIRE_MINUTES);
    }
}
