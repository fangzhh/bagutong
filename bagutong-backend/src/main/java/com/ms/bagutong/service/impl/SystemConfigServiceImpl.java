package com.ms.bagutong.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.constant.CommonConstant;
import com.ms.bagutong.constant.SystemConfigConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.mapper.SystemConfigMapper;
import com.ms.bagutong.model.dto.systemconfig.SystemConfigQueryRequest;
import com.ms.bagutong.model.entity.SystemConfig;
import com.ms.bagutong.model.vo.SystemConfigVO;
import com.ms.bagutong.service.SystemConfigService;
import com.ms.bagutong.utils.SqlUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 系统配置服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig>
        implements SystemConfigService {

    /**
     * 配置缓存
     */
    private final Map<String, SystemConfig> configCache = new ConcurrentHashMap<>();

    /**
     * 初始化时加载配置到缓存
     */
    @PostConstruct
    public void init() {
        refreshCache();
    }

    @Override
    public void refreshCache() {
        try {
            LambdaQueryWrapper<SystemConfig> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SystemConfig::getStatus, SystemConfigConstant.STATUS_ENABLED);
            List<SystemConfig> configList = this.list(queryWrapper);
            configCache.clear();
            for (SystemConfig config : configList) {
                configCache.put(config.getConfigKey(), config);
            }
            log.info("系统配置缓存刷新成功，共加载 {} 条配置", configList.size());
        } catch (Exception e) {
            log.error("系统配置缓存刷新失败", e);
        }
    }

    @Override
    public String getConfigValue(String configKey) {
        return getConfigValue(configKey, null);
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        if (StringUtils.isBlank(configKey)) {
            return defaultValue;
        }
        // 先从缓存获取
        SystemConfig config = configCache.get(configKey);
        if (config != null) {
            return config.getConfigValue();
        }
        // 缓存没有则从数据库获取
        config = getByConfigKey(configKey);
        if (config != null && SystemConfigConstant.STATUS_ENABLED.equals(config.getStatus())) {
            configCache.put(configKey, config);
            return config.getConfigValue();
        }
        return defaultValue;
    }

    @Override
    public boolean getBooleanValue(String configKey, boolean defaultValue) {
        String value = getConfigValue(configKey);
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    @Override
    public int getIntValue(String configKey, int defaultValue) {
        String value = getConfigValue(configKey);
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public long getLongValue(String configKey, long defaultValue) {
        String value = getConfigValue(configKey);
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public boolean setConfigValue(String configKey, String configValue) {
        if (StringUtils.isBlank(configKey)) {
            return false;
        }
        SystemConfig config = getByConfigKey(configKey);
        if (config == null) {
            return false;
        }
        config.setConfigValue(configValue);
        boolean result = this.updateById(config);
        if (result) {
            // 更新缓存
            configCache.put(configKey, config);
        }
        return result;
    }

    @Override
    public SystemConfig getByConfigKey(String configKey) {
        if (StringUtils.isBlank(configKey)) {
            return null;
        }
        LambdaQueryWrapper<SystemConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfig::getConfigKey, configKey);
        return this.getOne(queryWrapper);
    }

    @Override
    public QueryWrapper<SystemConfig> getQueryWrapper(SystemConfigQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = queryRequest.getId();
        String configKey = queryRequest.getConfigKey();
        String configType = queryRequest.getConfigType();
        String description = queryRequest.getDescription();
        Integer status = queryRequest.getStatus();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();

        QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.eq(StringUtils.isNotBlank(configKey), "config_key", configKey);
        queryWrapper.eq(StringUtils.isNotBlank(configType), "config_type", configType);
        queryWrapper.eq(status != null, "status", status);
        queryWrapper.like(StringUtils.isNotBlank(description), "description", description);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
                CommonConstant.SORT_ORDER_ASC.equals(sortOrder), sortField);
        return queryWrapper;
    }

    @Override
    public SystemConfigVO getSystemConfigVO(SystemConfig systemConfig) {
        if (systemConfig == null) {
            return null;
        }
        SystemConfigVO vo = new SystemConfigVO();
        BeanUtils.copyProperties(systemConfig, vo);
        return vo;
    }

    @Override
    public List<SystemConfigVO> getSystemConfigVO(List<SystemConfig> systemConfigList) {
        if (CollUtil.isEmpty(systemConfigList)) {
            return new ArrayList<>();
        }
        return systemConfigList.stream()
                .map(this::getSystemConfigVO)
                .collect(Collectors.toList());
    }

    @Override
    public void validSystemConfig(SystemConfig systemConfig, boolean add) {
        if (systemConfig == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String configKey = systemConfig.getConfigKey();
        String configValue = systemConfig.getConfigValue();
        String configType = systemConfig.getConfigType();

        // 新增时必须有配置键
        if (add) {
            ThrowUtils.throwIf(StringUtils.isBlank(configKey), ErrorCode.PARAMS_ERROR, "配置键不能为空");
            ThrowUtils.throwIf(StringUtils.isBlank(configValue), ErrorCode.PARAMS_ERROR, "配置值不能为空");
        }

        // 配置键长度校验
        if (StringUtils.isNotBlank(configKey)) {
            ThrowUtils.throwIf(configKey.length() > 128, ErrorCode.PARAMS_ERROR, "配置键过长");
            // 配置键只能包含字母、数字、下划线
            ThrowUtils.throwIf(!configKey.matches("^[a-zA-Z0-9_]+$"),
                    ErrorCode.PARAMS_ERROR, "配置键只能包含字母、数字、下划线");
        }

        // 配置值长度校验
        if (StringUtils.isNotBlank(configValue)) {
            ThrowUtils.throwIf(configValue.length() > 1024, ErrorCode.PARAMS_ERROR, "配置值过长");
        }

        // 配置类型校验
        if (StringUtils.isNotBlank(configType)) {
            boolean validType = SystemConfigConstant.TYPE_STRING.equals(configType)
                    || SystemConfigConstant.TYPE_NUMBER.equals(configType)
                    || SystemConfigConstant.TYPE_BOOLEAN.equals(configType)
                    || SystemConfigConstant.TYPE_JSON.equals(configType);
            ThrowUtils.throwIf(!validType, ErrorCode.PARAMS_ERROR, "配置类型不合法");
        }

        // 新增时检查配置键是否已存在
        if (add && StringUtils.isNotBlank(configKey)) {
            SystemConfig existConfig = getByConfigKey(configKey);
            ThrowUtils.throwIf(existConfig != null, ErrorCode.PARAMS_ERROR, "配置键已存在");
        }
    }
}
