package com.ms.bagutong.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.constant.CommonConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.mapper.UserLearningSettingsMapper;
import com.ms.bagutong.model.dto.userLearningSettings.UserLearningSettingsQueryRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserLearningSettings;
import com.ms.bagutong.model.vo.UserLearningSettingsVO;
import com.ms.bagutong.service.QuestionBankService;
import com.ms.bagutong.service.UserLearningSettingsService;
import com.ms.bagutong.utils.SqlUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户学习设置服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class UserLearningSettingsServiceImpl extends ServiceImpl<UserLearningSettingsMapper, UserLearningSettings> implements UserLearningSettingsService {

    @Resource
    private QuestionBankService questionBankService;

    @Override
    public void validUserLearningSettings(UserLearningSettings userLearningSettings, boolean add) {
        ThrowUtils.throwIf(userLearningSettings == null, ErrorCode.PARAMS_ERROR);

        Integer dailyLearningLimit = userLearningSettings.getDailyLearningLimit();

        if (add) {
            ThrowUtils.throwIf(dailyLearningLimit == null || dailyLearningLimit < 0, ErrorCode.PARAMS_ERROR, "每日学习卡片数量不能为空且不能小于0");
        }

        if (dailyLearningLimit != null) {
            ThrowUtils.throwIf(dailyLearningLimit < 0 || dailyLearningLimit > 9999, ErrorCode.PARAMS_ERROR, "每日学习卡片数量应在0-9999之间");
        }
    }

    @Override
    public QueryWrapper<UserLearningSettings> getQueryWrapper(UserLearningSettingsQueryRequest userLearningSettingsQueryRequest) {
        QueryWrapper<UserLearningSettings> queryWrapper = new QueryWrapper<>();
        if (userLearningSettingsQueryRequest == null) {
            return queryWrapper;
        }

        Long id = userLearningSettingsQueryRequest.getId();
        Long userId = userLearningSettingsQueryRequest.getUserId();
        Long questionBankId = userLearningSettingsQueryRequest.getQuestionBankId();
        String sortField = userLearningSettingsQueryRequest.getSortField();
        String sortOrder = userLearningSettingsQueryRequest.getSortOrder();

        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "user_id", userId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(questionBankId), "question_bank_id", questionBankId);

        if (SqlUtils.validSortField(sortField)) {
            boolean isAsc = sortOrder.equals(CommonConstant.SORT_ORDER_ASC);
            queryWrapper.orderBy(true, isAsc, sortField);
        } else {
            queryWrapper.orderByDesc("updated_at");
        }

        return queryWrapper;
    }

    @Override
    public UserLearningSettingsVO getUserLearningSettingsVO(UserLearningSettings userLearningSettings, HttpServletRequest request) {
        UserLearningSettingsVO vo = UserLearningSettingsVO.objToVo(userLearningSettings);

        if (vo != null && vo.getQuestionBankId() != null) {
            QuestionBank questionBank = questionBankService.getById(vo.getQuestionBankId());
            if (questionBank != null) {
                vo.setQuestionBankTitle(questionBank.getTitle());
            }
        }

        return vo;
    }

    @Override
    public Page<UserLearningSettingsVO> getUserLearningSettingsVOPage(Page<UserLearningSettings> userLearningSettingsPage, HttpServletRequest request) {
        List<UserLearningSettings> userLearningSettingsList = userLearningSettingsPage.getRecords();
        Page<UserLearningSettingsVO> userLearningSettingsVOPage = new Page<>(
                userLearningSettingsPage.getCurrent(),
                userLearningSettingsPage.getSize(),
                userLearningSettingsPage.getTotal()
        );

        if (CollUtil.isEmpty(userLearningSettingsList)) {
            return userLearningSettingsVOPage;
        }

        Set<Long> questionBankIds = userLearningSettingsList.stream()
                .map(UserLearningSettings::getQuestionBankId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());

        Map<Long, QuestionBank> questionBankMap = questionBankService.listByIds(questionBankIds).stream()
                .collect(Collectors.toMap(QuestionBank::getId, bank -> bank));

        List<UserLearningSettingsVO> voList = userLearningSettingsList.stream().map(settings -> {
            UserLearningSettingsVO vo = UserLearningSettingsVO.objToVo(settings);
            if (vo.getQuestionBankId() != null) {
                QuestionBank questionBank = questionBankMap.get(vo.getQuestionBankId());
                if (questionBank != null) {
                    vo.setQuestionBankTitle(questionBank.getTitle());
                }
            }
            return vo;
        }).collect(Collectors.toList());

        userLearningSettingsVOPage.setRecords(voList);
        return userLearningSettingsVOPage;
    }

    @Override
    public UserLearningSettings getGlobalSettings(Long userId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        LambdaQueryWrapper<UserLearningSettings> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLearningSettings::getUserId, userId)
                .isNull(UserLearningSettings::getQuestionBankId);

        return getOne(queryWrapper);
    }

    @Override
    public UserLearningSettings getQuestionBankSettings(Long userId, Long questionBankId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");

        LambdaQueryWrapper<UserLearningSettings> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLearningSettings::getUserId, userId)
                .eq(UserLearningSettings::getQuestionBankId, questionBankId);

        return getOne(queryWrapper);
    }

    @Override
    public List<UserLearningSettingsVO> getUserAllSettings(Long userId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        LambdaQueryWrapper<UserLearningSettings> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLearningSettings::getUserId, userId)
                .orderByAsc(UserLearningSettings::getQuestionBankId);

        List<UserLearningSettings> settingsList = list(queryWrapper);

        if (CollUtil.isEmpty(settingsList)) {
            return new ArrayList<>();
        }

        Set<Long> questionBankIds = settingsList.stream()
                .map(UserLearningSettings::getQuestionBankId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());

        Map<Long, QuestionBank> questionBankMap = questionBankService.listByIds(questionBankIds).stream()
                .collect(Collectors.toMap(QuestionBank::getId, bank -> bank));

        return settingsList.stream().map(settings -> {
            UserLearningSettingsVO vo = UserLearningSettingsVO.objToVo(settings);
            if (vo.getQuestionBankId() != null) {
                QuestionBank questionBank = questionBankMap.get(vo.getQuestionBankId());
                if (questionBank != null) {
                    vo.setQuestionBankTitle(questionBank.getTitle());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Long setLearningSettings(Long userId, Long questionBankId, Integer dailyLearningLimit) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        LambdaQueryWrapper<UserLearningSettings> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLearningSettings::getUserId, userId);

        if (questionBankId == null) {
            queryWrapper.isNull(UserLearningSettings::getQuestionBankId);
        } else {
            queryWrapper.eq(UserLearningSettings::getQuestionBankId, questionBankId);
        }

        UserLearningSettings existingSettings = getOne(queryWrapper);

        long currentTime = System.currentTimeMillis();

        if (existingSettings != null) {
            existingSettings.setDailyLearningLimit(dailyLearningLimit);
            existingSettings.setUpdatedAt(currentTime);

            validUserLearningSettings(existingSettings, false);

            boolean result = updateById(existingSettings);
            ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

            return existingSettings.getId();
        } else {
            UserLearningSettings newSettings = new UserLearningSettings();
            newSettings.setUserId(userId);
            newSettings.setQuestionBankId(questionBankId);
            newSettings.setDailyLearningLimit(dailyLearningLimit);
            newSettings.setCreatedAt(currentTime);
            newSettings.setUpdatedAt(currentTime);

            validUserLearningSettings(newSettings, true);

            boolean result = save(newSettings);
            ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

            return newSettings.getId();
        }
    }

    @Override
    public boolean deleteUserLearningSettings(long id, User loginUser) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        UserLearningSettings oldSettings = getById(id);
        ThrowUtils.throwIf(oldSettings == null, ErrorCode.NOT_FOUND_ERROR);

        if (!oldSettings.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }
}
