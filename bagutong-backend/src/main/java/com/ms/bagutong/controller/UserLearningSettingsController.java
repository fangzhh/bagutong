package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.DeleteRequest;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.userLearningSettings.UserLearningSettingsAddRequest;
import com.ms.bagutong.model.dto.userLearningSettings.UserLearningSettingsQueryRequest;
import com.ms.bagutong.model.dto.userLearningSettings.UserLearningSettingsUpdateRequest;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserLearningSettings;
import com.ms.bagutong.model.vo.UserLearningSettingsVO;
import com.ms.bagutong.service.UserLearningSettingsService;
import com.ms.bagutong.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户学习设置接口
 *
 * @author RobustH
 */
@Tag(name = "用户学习设置管理", description = "用户每日学习量设置的增删改查接口")
@RestController
@RequestMapping("/userLearningSettings")
@Slf4j
public class UserLearningSettingsController {

    @Resource
    private UserLearningSettingsService userLearningSettingsService;

    @Resource
    private UserService userService;

    @Operation(summary = "创建或更新学习设置", description = "设置全局或针对题库的每日学习量")
    @PostMapping("/set")
    public BaseResponse<Long> setLearningSettings(
            @Parameter(description = "学习设置请求参数", required = true) @RequestBody UserLearningSettingsAddRequest request,
            HttpServletRequest httpRequest) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(httpRequest);

        Long settingsId = userLearningSettingsService.setLearningSettings(
                loginUser.getId(),
                request.getQuestionBankId(),
                request.getDailyLearningLimit()
        );

        return ResultUtils.success(settingsId);
    }

    @Operation(summary = "更新学习设置", description = "更新已有的学习设置")
    @PostMapping("/update")
    public BaseResponse<Boolean> updateLearningSettings(
            @Parameter(description = "学习设置更新请求参数", required = true) @RequestBody UserLearningSettingsUpdateRequest request,
            HttpServletRequest httpRequest) {
        ThrowUtils.throwIf(request == null || request.getId() == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(httpRequest);

        UserLearningSettings oldSettings = userLearningSettingsService.getById(request.getId());
        ThrowUtils.throwIf(oldSettings == null, ErrorCode.NOT_FOUND_ERROR);

        if (!oldSettings.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        UserLearningSettings settings = new UserLearningSettings();
        settings.setId(request.getId());
        settings.setDailyLearningLimit(request.getDailyLearningLimit());
        settings.setUpdatedAt(System.currentTimeMillis());

        userLearningSettingsService.validUserLearningSettings(settings, false);

        boolean result = userLearningSettingsService.updateById(settings);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return ResultUtils.success(true);
    }

    @Operation(summary = "删除学习设置", description = "删除指定的学习设置")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteLearningSettings(
            @Parameter(description = "删除请求参数", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        boolean result = userLearningSettingsService.deleteUserLearningSettings(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "获取全局学习设置", description = "获取用户的全局学习设置")
    @GetMapping("/global")
    public BaseResponse<UserLearningSettingsVO> getGlobalSettings(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        UserLearningSettings settings = userLearningSettingsService.getGlobalSettings(loginUser.getId());

        if (settings == null) {
            return ResultUtils.success(null);
        }

        return ResultUtils.success(userLearningSettingsService.getUserLearningSettingsVO(settings, request));
    }

    @Operation(summary = "获取题库学习设置", description = "获取用户针对某个题库的学习设置")
    @GetMapping("/question-bank")
    public BaseResponse<UserLearningSettingsVO> getQuestionBankSettings(
            @Parameter(description = "题库ID", required = true) @RequestParam Long questionBankId,
            HttpServletRequest request) {
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        UserLearningSettings settings = userLearningSettingsService.getQuestionBankSettings(loginUser.getId(), questionBankId);

        if (settings == null) {
            return ResultUtils.success(null);
        }

        return ResultUtils.success(userLearningSettingsService.getUserLearningSettingsVO(settings, request));
    }

    @Operation(summary = "获取所有学习设置", description = "获取用户的所有学习设置（包括全局和各题库）")
    @GetMapping("/all")
    public BaseResponse<List<UserLearningSettingsVO>> getAllSettings(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<UserLearningSettingsVO> settingsList = userLearningSettingsService.getUserAllSettings(loginUser.getId());
        return ResultUtils.success(settingsList);
    }

    @Operation(summary = "根据ID获取学习设置", description = "根据设置ID获取学习设置详情")
    @GetMapping("/get/vo")
    public BaseResponse<UserLearningSettingsVO> getUserLearningSettingsVOById(
            @Parameter(description = "设置ID", required = true) long id,
            HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);

        UserLearningSettings settings = userLearningSettingsService.getById(id);
        ThrowUtils.throwIf(settings == null, ErrorCode.NOT_FOUND_ERROR);

        if (!settings.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        return ResultUtils.success(userLearningSettingsService.getUserLearningSettingsVO(settings, request));
    }

    @Operation(summary = "分页获取我的学习设置列表", description = "分页查询当前登录用户的学习设置列表")
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<UserLearningSettingsVO>> listMyUserLearningSettingsVOByPage(
            @Parameter(description = "学习设置查询请求参数", required = true) @RequestBody UserLearningSettingsQueryRequest queryRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(queryRequest == null, ErrorCode.PARAMS_ERROR);

        User loginUser = userService.getLoginUser(request);
        queryRequest.setUserId(loginUser.getId());

        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        ThrowUtils.throwIf(size > 50, ErrorCode.PARAMS_ERROR);

        Page<UserLearningSettings> settingsPage = userLearningSettingsService.page(
                new Page<>(current, size),
                userLearningSettingsService.getQueryWrapper(queryRequest));

        return ResultUtils.success(userLearningSettingsService.getUserLearningSettingsVOPage(settingsPage, request));
    }
}
