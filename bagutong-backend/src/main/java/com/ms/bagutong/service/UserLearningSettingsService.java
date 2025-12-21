package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.userLearningSettings.UserLearningSettingsQueryRequest;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserLearningSettings;
import com.ms.bagutong.model.vo.UserLearningSettingsVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 用户学习设置服务
 *
 * @author RobustH
 */
public interface UserLearningSettingsService extends IService<UserLearningSettings> {

    /**
     * 校验数据
     *
     * @param userLearningSettings 学习设置数据
     * @param add                  是否为创建校验
     */
    void validUserLearningSettings(UserLearningSettings userLearningSettings, boolean add);

    /**
     * 获取查询条件
     *
     * @param userLearningSettingsQueryRequest 查询请求
     * @return QueryWrapper
     */
    QueryWrapper<UserLearningSettings> getQueryWrapper(UserLearningSettingsQueryRequest userLearningSettingsQueryRequest);

    /**
     * 获取学习设置封装
     *
     * @param userLearningSettings 学习设置实体
     * @param request              HTTP请求
     * @return 学习设置VO
     */
    UserLearningSettingsVO getUserLearningSettingsVO(UserLearningSettings userLearningSettings, HttpServletRequest request);

    /**
     * 分页获取学习设置封装
     *
     * @param userLearningSettingsPage 学习设置分页
     * @param request                  HTTP请求
     * @return 学习设置VO分页
     */
    Page<UserLearningSettingsVO> getUserLearningSettingsVOPage(Page<UserLearningSettings> userLearningSettingsPage, HttpServletRequest request);

    /**
     * 获取用户的全局学习设置
     *
     * @param userId 用户ID
     * @return 全局学习设置
     */
    UserLearningSettings getGlobalSettings(Long userId);

    /**
     * 获取用户针对某个题库的学习设置
     *
     * @param userId         用户ID
     * @param questionBankId 题库ID
     * @return 题库学习设置
     */
    UserLearningSettings getQuestionBankSettings(Long userId, Long questionBankId);

    /**
     * 获取用户的所有学习设置（包括全局和各题库）
     *
     * @param userId 用户ID
     * @return 学习设置列表
     */
    List<UserLearningSettingsVO> getUserAllSettings(Long userId);

    /**
     * 设置或更新学习设置
     *
     * @param userId            用户ID
     * @param questionBankId    题库ID（为null表示全局设置）
     * @param dailyLearningLimit 每日学习卡片总数量
     * @return 设置ID
     */
    Long setLearningSettings(Long userId, Long questionBankId, Integer dailyLearningLimit);

    /**
     * 删除学习设置
     *
     * @param id        设置ID
     * @param loginUser 当前登录用户
     * @return 是否成功
     */
    boolean deleteUserLearningSettings(long id, User loginUser);
}
