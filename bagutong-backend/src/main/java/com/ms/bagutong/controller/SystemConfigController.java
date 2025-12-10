package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.annotation.AuthCheck;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.DeleteRequest;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.constant.UserConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.systemconfig.SystemConfigAddRequest;
import com.ms.bagutong.model.dto.systemconfig.SystemConfigQueryRequest;
import com.ms.bagutong.model.dto.systemconfig.SystemConfigUpdateRequest;
import com.ms.bagutong.model.entity.SystemConfig;
import com.ms.bagutong.model.vo.SystemConfigVO;
import com.ms.bagutong.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置接口（仅管理员可操作）
 *
 * @author RobustH
 */
@Tag(name = "系统配置管理", description = "系统全局配置管理接口（仅管理员）")
@RestController
@RequestMapping("/system/config")
@Slf4j
public class SystemConfigController {

    @Resource
    private SystemConfigService systemConfigService;

    // region 增删改查

    /**
     * 创建系统配置
     */
    @Operation(summary = "创建系统配置", description = "管理员创建新的系统配置项")
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addSystemConfig(
            @Parameter(description = "系统配置创建请求", required = true)
            @RequestBody SystemConfigAddRequest addRequest,
            HttpServletRequest request) {
        if (addRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        SystemConfig systemConfig = new SystemConfig();
        BeanUtils.copyProperties(addRequest, systemConfig);
        // 参数校验
        systemConfigService.validSystemConfig(systemConfig, true);
        boolean result = systemConfigService.save(systemConfig);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        // 刷新缓存
        systemConfigService.refreshCache();
        return ResultUtils.success(systemConfig.getId());
    }

    /**
     * 删除系统配置
     */
    @Operation(summary = "删除系统配置", description = "管理员根据ID删除系统配置")
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteSystemConfig(
            @Parameter(description = "删除请求", required = true)
            @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = systemConfigService.removeById(deleteRequest.getId());
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        // 刷新缓存
        systemConfigService.refreshCache();
        return ResultUtils.success(true);
    }

    /**
     * 更新系统配置
     */
    @Operation(summary = "更新系统配置", description = "管理员更新系统配置")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateSystemConfig(
            @Parameter(description = "系统配置更新请求", required = true)
            @RequestBody SystemConfigUpdateRequest updateRequest,
            HttpServletRequest request) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        SystemConfig systemConfig = new SystemConfig();
        BeanUtils.copyProperties(updateRequest, systemConfig);
        // 参数校验
        systemConfigService.validSystemConfig(systemConfig, false);
        boolean result = systemConfigService.updateById(systemConfig);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        // 刷新缓存
        systemConfigService.refreshCache();
        return ResultUtils.success(true);
    }

    /**
     * 根据ID获取系统配置
     */
    @Operation(summary = "根据ID获取系统配置", description = "管理员根据ID获取系统配置详情")
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<SystemConfig> getSystemConfigById(
            @Parameter(description = "配置ID", required = true, example = "1")
            @RequestParam long id,
            HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        SystemConfig systemConfig = systemConfigService.getById(id);
        ThrowUtils.throwIf(systemConfig == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(systemConfig);
    }

    /**
     * 根据配置键获取系统配置
     */
    @Operation(summary = "根据配置键获取系统配置", description = "管理员根据配置键获取系统配置详情")
    @GetMapping("/get/key")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<SystemConfig> getSystemConfigByKey(
            @Parameter(description = "配置键", required = true, example = "user_register_enabled")
            @RequestParam String configKey,
            HttpServletRequest request) {
        SystemConfig systemConfig = systemConfigService.getByConfigKey(configKey);
        ThrowUtils.throwIf(systemConfig == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(systemConfig);
    }

    /**
     * 分页获取系统配置列表
     */
    @Operation(summary = "分页获取系统配置列表", description = "管理员分页查询系统配置列表")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<SystemConfig>> listSystemConfigByPage(
            @Parameter(description = "系统配置查询请求", required = true)
            @RequestBody SystemConfigQueryRequest queryRequest,
            HttpServletRequest request) {
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        Page<SystemConfig> page = systemConfigService.page(new Page<>(current, size),
                systemConfigService.getQueryWrapper(queryRequest));
        return ResultUtils.success(page);
    }

    /**
     * 分页获取系统配置视图列表
     */
    @Operation(summary = "分页获取系统配置视图列表", description = "管理员分页查询系统配置视图列表")
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<SystemConfigVO>> listSystemConfigVOByPage(
            @Parameter(description = "系统配置查询请求", required = true)
            @RequestBody SystemConfigQueryRequest queryRequest,
            HttpServletRequest request) {
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();
        Page<SystemConfig> page = systemConfigService.page(new Page<>(current, size),
                systemConfigService.getQueryWrapper(queryRequest));
        Page<SystemConfigVO> voPage = new Page<>(current, size, page.getTotal());
        List<SystemConfigVO> voList = systemConfigService.getSystemConfigVO(page.getRecords());
        voPage.setRecords(voList);
        return ResultUtils.success(voPage);
    }

    // endregion

    // region 便捷操作

    /**
     * 获取配置值（公开接口，用于前端获取某些公开配置）
     */
    @Operation(summary = "获取配置值", description = "根据配置键获取配置值（仅返回启用状态的配置）")
    @GetMapping("/value")
    public BaseResponse<String> getConfigValue(
            @Parameter(description = "配置键", required = true, example = "site_notice")
            @RequestParam String configKey) {
        String value = systemConfigService.getConfigValue(configKey);
        return ResultUtils.success(value);
    }

    /**
     * 快速更新配置值
     */
    @Operation(summary = "快速更新配置值", description = "管理员根据配置键快速更新配置值")
    @PostMapping("/update/value")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateConfigValue(
            @Parameter(description = "配置键", required = true)
            @RequestParam String configKey,
            @Parameter(description = "配置值", required = true)
            @RequestParam String configValue,
            HttpServletRequest request) {
        boolean result = systemConfigService.setConfigValue(configKey, configValue);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "配置不存在或更新失败");
        return ResultUtils.success(true);
    }

    /**
     * 刷新配置缓存
     */
    @Operation(summary = "刷新配置缓存", description = "管理员手动刷新系统配置缓存")
    @PostMapping("/refresh")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> refreshCache(HttpServletRequest request) {
        systemConfigService.refreshCache();
        return ResultUtils.success(true);
    }

    // endregion
}
