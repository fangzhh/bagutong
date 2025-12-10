package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.systemconfig.SystemConfigQueryRequest;
import com.ms.bagutong.model.entity.SystemConfig;
import com.ms.bagutong.model.vo.SystemConfigVO;

import java.util.List;

/**
 * 系统配置服务
 *
 * @author RobustH
 */
public interface SystemConfigService extends IService<SystemConfig> {

    /**
     * 根据配置键获取配置值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);

    /**
     * 根据配置键获取配置值（带默认值）
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getConfigValue(String configKey, String defaultValue);

    /**
     * 根据配置键获取布尔值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 布尔值
     */
    boolean getBooleanValue(String configKey, boolean defaultValue);

    /**
     * 根据配置键获取整数值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 整数值
     */
    int getIntValue(String configKey, int defaultValue);

    /**
     * 根据配置键获取长整数值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 长整数值
     */
    long getLongValue(String configKey, long defaultValue);

    /**
     * 设置配置值
     *
     * @param configKey   配置键
     * @param configValue 配置值
     * @return 是否成功
     */
    boolean setConfigValue(String configKey, String configValue);

    /**
     * 根据配置键获取配置
     *
     * @param configKey 配置键
     * @return 配置对象
     */
    SystemConfig getByConfigKey(String configKey);

    /**
     * 获取查询条件
     *
     * @param queryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<SystemConfig> getQueryWrapper(SystemConfigQueryRequest queryRequest);

    /**
     * 获取配置视图对象
     *
     * @param systemConfig 配置对象
     * @return 配置视图对象
     */
    SystemConfigVO getSystemConfigVO(SystemConfig systemConfig);

    /**
     * 获取配置视图对象列表
     *
     * @param systemConfigList 配置对象列表
     * @return 配置视图对象列表
     */
    List<SystemConfigVO> getSystemConfigVO(List<SystemConfig> systemConfigList);

    /**
     * 校验配置参数
     *
     * @param systemConfig 配置对象
     * @param add          是否为新增
     */
    void validSystemConfig(SystemConfig systemConfig, boolean add);

    /**
     * 刷新配置缓存
     */
    void refreshCache();
}
