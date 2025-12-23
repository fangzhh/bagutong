package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.annotation.AuthCheck;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.DeleteRequest;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.config.WxOpenConfig;
import com.ms.bagutong.constant.UserConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.sms.SendSmsRequest;
import com.ms.bagutong.model.dto.sms.SmsLoginRequest;
import com.ms.bagutong.model.dto.email.SendEmailRequest;
import com.ms.bagutong.model.dto.email.EmailLoginRequest;
import com.ms.bagutong.model.dto.email.EmailRegisterRequest;
import com.ms.bagutong.model.dto.user.UserAddRequest;
import com.ms.bagutong.model.dto.user.UserLoginRequest;
import com.ms.bagutong.model.dto.user.UserQueryRequest;
import com.ms.bagutong.model.dto.user.UserRegisterRequest;
import com.ms.bagutong.model.dto.user.UserUpdateMyRequest;
import com.ms.bagutong.model.dto.user.UserUpdateRequest;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.LoginUserVO;
import com.ms.bagutong.model.vo.UserVO;
import com.ms.bagutong.service.SmsService;
import com.ms.bagutong.service.EmailService;
import com.ms.bagutong.service.UserService;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.mp.api.WxMpService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.ms.bagutong.service.impl.UserServiceImpl.SALT;

/**
 * 用户接口
 *
 * @author RobustH
 */
@Tag(name = "用户管理", description = "用户注册、登录、信息管理相关接口")
@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private SmsService smsService;

    @Resource
    private EmailService emailService;

    @Resource
    private WxOpenConfig wxOpenConfig;

    // region 登录相关

    @Operation(summary = "用户注册", description = "新用户注册账号，需要提供账号、密码和确认密码")
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(
            @Parameter(description = "用户注册请求参数", required = true) @RequestBody UserRegisterRequest userRegisterRequest) {
        if (userRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword)) {
            return null;
        }
        long result = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    @Operation(summary = "用户登录", description = "用户通过账号密码登录系统")
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(
            @Parameter(description = "用户登录请求参数", required = true) @RequestBody UserLoginRequest userLoginRequest,
            HttpServletRequest request) {
        if (userLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    @Operation(summary = "微信登录", description = "通过微信开放平台进行登录")
    @GetMapping("/login/wx_open")
    public BaseResponse<LoginUserVO> userLoginByWxOpen(
            HttpServletRequest request,
            HttpServletResponse response,
            @Parameter(description = "微信授权码", required = true) @RequestParam("code") String code) {
        WxOAuth2AccessToken accessToken;
        try {
            WxMpService wxService = wxOpenConfig.getWxMpService();
            accessToken = wxService.getOAuth2Service().getAccessToken(code);
            WxOAuth2UserInfo userInfo = wxService.getOAuth2Service().getUserInfo(accessToken, code);
            String unionId = userInfo.getUnionId();
            String mpOpenId = userInfo.getOpenid();
            if (StringUtils.isAnyBlank(unionId, mpOpenId)) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败，系统错误");
            }
            return ResultUtils.success(userService.userLoginByMpOpen(userInfo, request));
        } catch (Exception e) {
            log.error("userLoginByWxOpen error", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败，系统错误");
        }
    }

    /**
     * 发送短信验证码
     */
    @Operation(summary = "发送短信验证码", description = "向指定手机号发送短信验证码")
    @PostMapping("/sms/send")
    public BaseResponse<Boolean> sendSmsCode(
            @Parameter(description = "发送短信请求参数", required = true) @RequestBody SendSmsRequest sendSmsRequest) {
        if (sendSmsRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String phone = sendSmsRequest.getPhone();
        String type = sendSmsRequest.getType();
        if (StringUtils.isAnyBlank(phone, type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号和验证码类型不能为空");
        }
        boolean result = smsService.sendVerifyCode(phone, type);
        return ResultUtils.success(result);
    }

    /**
     * 短信验证码登录
     */
    @Operation(summary = "短信验证码登录", description = "使用手机号和短信验证码进行登录")
    @PostMapping("/login/sms")
    public BaseResponse<LoginUserVO> smsLogin(
            @Parameter(description = "短信登录请求参数", required = true) @RequestBody SmsLoginRequest smsLoginRequest,
            HttpServletRequest request) {
        if (smsLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String phone = smsLoginRequest.getPhone();
        String code = smsLoginRequest.getCode();
        if (StringUtils.isAnyBlank(phone, code)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号和验证码不能为空");
        }
        // 1. 验证短信验证码
        boolean verified = smsService.verifyCode(phone, code, "login");
        ThrowUtils.throwIf(!verified, ErrorCode.PARAMS_ERROR, "验证码错误");
        // 2. 根据手机号查询或创建用户并登录
        LoginUserVO loginUserVO = userService.userLoginByPhone(phone, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 发送邮箱验证码
     */
    @Operation(summary = "发送邮箱验证码", description = "向指定邮箱发送验证码")
    @PostMapping("/email/send")
    public BaseResponse<Boolean> sendEmailCode(
            @Parameter(description = "发送邮箱验证码请求参数", required = true) @RequestBody SendEmailRequest sendEmailRequest) {
        if (sendEmailRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String email = sendEmailRequest.getEmail();
        String type = sendEmailRequest.getType();
        if (StringUtils.isAnyBlank(email, type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱地址和验证码类型不能为空");
        }
        boolean result = emailService.sendVerifyCode(email, type);
        return ResultUtils.success(result);
    }

    /**
     * 邮箱验证码登录
     */
    @Operation(summary = "邮箱验证码登录", description = "使用邮箱和验证码进行登录")
    @PostMapping("/login/email")
    public BaseResponse<LoginUserVO> emailLogin(
            @Parameter(description = "邮箱登录请求参数", required = true) @RequestBody EmailLoginRequest emailLoginRequest,
            HttpServletRequest request) {
        if (emailLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String email = emailLoginRequest.getEmail();
        String code = emailLoginRequest.getCode();
        if (StringUtils.isAnyBlank(email, code)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱地址和验证码不能为空");
        }
        // 1. 验证邮箱验证码
        boolean verified = emailService.verifyCode(email, code, "login");
        ThrowUtils.throwIf(!verified, ErrorCode.PARAMS_ERROR, "验证码错误");
        // 2. 根据邮箱查询或创建用户并登录
        LoginUserVO loginUserVO = userService.userLoginByEmail(email, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 邮箱注册
     */
    @Operation(summary = "邮箱注册", description = "使用邮箱注册新账号")
    @PostMapping("/register/email")
    public BaseResponse<Long> emailRegister(
            @Parameter(description = "邮箱注册请求参数", required = true) @RequestBody EmailRegisterRequest emailRegisterRequest) {
        if (emailRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String email = emailRegisterRequest.getEmail();
        String verifyCode = emailRegisterRequest.getVerifyCode();
        String userPassword = emailRegisterRequest.getUserPassword();
        String checkPassword = emailRegisterRequest.getCheckPassword();
        if (StringUtils.isAnyBlank(email, verifyCode, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        // 1. 验证邮箱验证码
        boolean verified = emailService.verifyCode(email, verifyCode, "register");
        ThrowUtils.throwIf(!verified, ErrorCode.PARAMS_ERROR, "验证码错误");
        // 2. 注册用户
        long result = userService.userRegisterByEmail(email, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    @Operation(summary = "用户注销", description = "退出当前登录状态")
    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = userService.userLogout(request);
        return ResultUtils.success(result);
    }

    @Operation(summary = "获取当前登录用户", description = "获取当前登录用户的详细信息")
    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(user));
    }

    // endregion

    // region 增删改查

    @Operation(summary = "创建用户", description = "管理员创建新用户，默认密码为12345678")
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addUser(
            @Parameter(description = "用户创建请求参数", required = true) @RequestBody UserAddRequest userAddRequest,
            HttpServletRequest request) {
        if (userAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userAddRequest, user);
        // 默认密码 12345678
        String defaultPassword = "12345678";
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + defaultPassword).getBytes());
        user.setUserPassword(encryptPassword);
        boolean result = userService.save(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(user.getId());
    }

    @Operation(summary = "删除用户", description = "管理员根据用户ID删除用户")
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteUser(
            @Parameter(description = "删除请求参数，包含要删除的用户ID", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean b = userService.removeById(deleteRequest.getId());
        return ResultUtils.success(b);
    }

    @Operation(summary = "更新用户", description = "管理员更新用户信息")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateUser(
            @Parameter(description = "用户更新请求参数", required = true) @RequestBody UserUpdateRequest userUpdateRequest,
            HttpServletRequest request) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    @Operation(summary = "根据ID获取用户", description = "管理员根据用户ID获取用户完整信息")
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<User> getUserById(
            @Parameter(description = "用户ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getById(id);
        ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(user);
    }

    @Operation(summary = "根据ID获取用户视图", description = "根据用户ID获取用户脱敏信息")
    @GetMapping("/get/vo")
    public BaseResponse<UserVO> getUserVOById(
            @Parameter(description = "用户ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        BaseResponse<User> response = getUserById(id, request);
        User user = response.getData();
        return ResultUtils.success(userService.getUserVO(user));
    }

    @Operation(summary = "分页获取用户列表", description = "管理员分页查询用户列表，支持多条件筛选")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<User>> listUserByPage(
            @Parameter(description = "用户查询请求参数", required = true) @RequestBody UserQueryRequest userQueryRequest,
            HttpServletRequest request) {
        long current = userQueryRequest.getCurrent();
        long size = userQueryRequest.getPageSize();
        Page<User> userPage = userService.page(new Page<>(current, size),
                userService.getQueryWrapper(userQueryRequest));
        return ResultUtils.success(userPage);
    }

    @Operation(summary = "分页获取用户视图列表", description = "分页查询用户脱敏信息列表，支持多条件筛选")
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<UserVO>> listUserVOByPage(
            @Parameter(description = "用户查询请求参数", required = true) @RequestBody UserQueryRequest userQueryRequest,
            HttpServletRequest request) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long current = userQueryRequest.getCurrent();
        long size = userQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<User> userPage = userService.page(new Page<>(current, size),
                userService.getQueryWrapper(userQueryRequest));
        Page<UserVO> userVOPage = new Page<>(current, size, userPage.getTotal());
        List<UserVO> userVO = userService.getUserVO(userPage.getRecords());
        userVOPage.setRecords(userVO);
        return ResultUtils.success(userVOPage);
    }

    // endregion

    @Operation(summary = "更新个人信息", description = "当前登录用户更新自己的个人信息")
    @PostMapping("/update/my")
    public BaseResponse<Boolean> updateMyUser(
            @Parameter(description = "个人信息更新请求参数", required = true) @RequestBody UserUpdateMyRequest userUpdateMyRequest,
            HttpServletRequest request) {
        if (userUpdateMyRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        User user = new User();
        BeanUtils.copyProperties(userUpdateMyRequest, user);
        user.setId(loginUser.getId());
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }
}
