package com.ms.bagutong.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.*;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.config.AliyunSmsConfig;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class SmsServiceImpl implements SmsService {

    /**
     * 验证码 Redis Key 前缀
     */
    private static final String SMS_CODE_PREFIX = "sms:code:";

    /**
     * 验证码有效期（分钟）
     */
    private static final long CODE_EXPIRE_MINUTES = 1440;

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    @Resource
    private Client dypnsClient;

    @Resource
    private AliyunSmsConfig aliyunSmsConfig;

    @Resource
    private RedissonClient redissonClient;

    @Override
    public boolean sendVerifyCode(String phone, String type) {
        // 1. 参数校验
        if (StringUtils.isBlank(phone)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号不能为空");
        }
        if (!isValidPhone(phone)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号格式不正确");
        }
        if (StringUtils.isBlank(type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "验证码类型不能为空");
        }

        // 2. 检查是否频繁发送（1分钟内只能发送一次）
        String redisKey = SMS_CODE_PREFIX + type + ":" + phone;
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
        // 4. 调用阿里云短信服务发送验证码
        // 注意：dypnsapi 是号码认证服务，如果需要发送短信验证码，
        // 应该使用 dysmsapi（短信服务）的 SDK
        // 这里我们先将验证码存入 Redis，实际发送需要配置短信模板
        try {
            // TODO: 如果使用短信发送功能，需要引入 dysmsapi SDK
            Client client = aliyunSmsConfig.dypnsClient();
            SendSmsVerifyCodeRequest sendSmsVerifyCodeRequest = new SendSmsVerifyCodeRequest()
                    .setSignName("云渚科技验证平台")
                    .setTemplateCode("100001")
                    .setPhoneNumber(phone)
                    .setTemplateParam("{\"code\":\"" + code + "\",\"min\":\"5\"}");
            RuntimeOptions runtime = new RuntimeOptions();
            // 复制代码运行请自行打印 API 的返回值
            client.sendSmsVerifyCodeWithOptions(sendSmsVerifyCodeRequest, runtime);
            log.info("发送验证码到手机号: {}, 验证码: {}, 类型: {}", phone, code, type);

            // 5. 将验证码存入 Redis，设置过期时间
            bucket.set(code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            return true;
        } catch (Exception e) {
            log.error("发送验证码失败, phone: {}, type: {}", phone, type, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "发送验证码失败");
        }
    }

    @Override
    public boolean verifyCode(String phone, String code, String type) {
        // 1. 参数校验
        if (StringUtils.isAnyBlank(phone, code, type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }

        // 2. 从 Redis 获取验证码
        String redisKey = SMS_CODE_PREFIX + type + ":" + phone;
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

    @Override
    public String getPhoneByToken(String accessToken) {
        // 参数校验
        if (StringUtils.isBlank(accessToken)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "accessToken不能为空");
        }

        try {
            // 调用阿里云号码认证服务获取手机号
            GetMobileRequest request = new GetMobileRequest();
            request.setAccessToken(accessToken);

            GetMobileResponse response = dypnsClient.getMobile(request);
            GetMobileResponseBody body = response.getBody();

            if (body == null) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取手机号失败");
            }

            // 检查返回码
            String resultCode = body.getCode();
            if (!"OK".equals(resultCode)) {
                log.error("获取手机号失败, code: {}, message: {}", resultCode, body.getMessage());
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "获取手机号失败: " + body.getMessage());
            }

            // 获取手机号
            GetMobileResponseBody.GetMobileResponseBodyGetMobileResultDTO resultDTO = body.getGetMobileResultDTO();
            if (resultDTO == null || StringUtils.isBlank(resultDTO.getMobile())) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取手机号失败");
            }

            return resultDTO.getMobile();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用阿里云号码认证服务失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取手机号失败");
        }
    }

    /**
     * 校验手机号格式
     *
     * @param phone 手机号
     * @return 是否有效
     */
    private boolean isValidPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        // 中国大陆手机号正则
        return phone.matches("^1[3-9]\\d{9}$");
    }
}
