package com.ms.bagutong.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.manager.QuestionBankQuestionManager;
import com.ms.bagutong.manager.UserQuestionCardManager;
import com.ms.bagutong.mapper.QuestionBankMapper;
import com.ms.bagutong.model.convert.QuestionBankConvert;
import com.ms.bagutong.model.converter.QuestionBankConverter;
import com.ms.bagutong.model.dto.questionBank.*;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.QuestionBankDoc;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionBankVO;
import com.ms.bagutong.service.QuestionBankEsService;
import com.ms.bagutong.service.QuestionBankService;
import com.ms.bagutong.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 题库服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class QuestionBankServiceImpl extends ServiceImpl<QuestionBankMapper, QuestionBank> implements QuestionBankService {

    @Resource
    private UserService userService;

    @Resource
    private QuestionBankConverter questionBankConverter;

    @Resource
    private QuestionBankQuestionManager questionBankQuestionManager;

    @Resource
    private UserQuestionCardManager userQuestionCardManager;
    @Resource
    private QuestionBankEsService questionBankEsService;

    /**
     * 获取查询条件
     */
    @Override
    public Wrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest questionBankQueryRequest) {
        LambdaQueryWrapper<QuestionBank> queryWrapper = new LambdaQueryWrapper<>();
        if (questionBankQueryRequest == null) {
            return queryWrapper;
        }

        String title = questionBankQueryRequest.getTitle();
        String searchText = questionBankQueryRequest.getSearchText();
        Long userId = questionBankQueryRequest.getUserId();

        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            // 需要拼接查询条件
            queryWrapper.and(qw -> qw.like(QuestionBank::getTitle, searchText).or().like(QuestionBank::getDescription, searchText));
        }

        if (questionBankQueryRequest.getUserId() != null) {
            queryWrapper.eq(QuestionBank::getUserId, userId);
        } else {
            // 如果没传 userId，默认查询公开的（具体业务逻辑可能需要 Service 层进一步判断，但这里是基础查询封装）
            // 在原逻辑中：if (questionBankQueryRequest.getUserId()!=null) ... else eq("is_public", 1)
            // 这里保留原逻辑
            queryWrapper.eq(QuestionBank::getIsPublic, 1);
        }

        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), QuestionBank::getTitle, title);

        // 排序规则
        queryWrapper.orderByDesc(QuestionBank::getCreateTime);


        return queryWrapper;
    }

    /**
     * 分页获取题库封装
     */
    @Override
    public Page<QuestionBankVO> getQuestionBankVOPage(Page<QuestionBank> questionBankPage, HttpServletRequest request, QuestionBankQueryRequest queryRequest) {
        List<QuestionBankVO> questionBankVOList = questionBankPage.getRecords().stream()
                .map(questionBankConverter::toVo)
                .collect(Collectors.toList());

        // 1. 关联查询用户信息
        Set<Long> userIdSet = questionBankPage.getRecords().stream().map(QuestionBank::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));

        // 2. 批量查询每个题库的题目数量
        Map<Long, Long> bankIdQuestionCountMap = new HashMap<>();
        // 简单循环查询，若有性能问题可优化为批量 Count
        for (QuestionBank bank : questionBankPage.getRecords()) {
             bankIdQuestionCountMap.put(bank.getId(), questionBankQuestionManager.countQuestionByBankId(bank.getId()));
        }

        // 3. 智能复习检查
        User loginUser = userService.getLoginUserPermitNull(request);
        Map<Long, Boolean> bankIdInMemoryMap = new HashMap<>();
        if (queryRequest != null && Boolean.TRUE.equals(queryRequest.getFromSmartReview()) && loginUser != null) {
            Set<Long> questionBankIds = questionBankPage.getRecords().stream()
                    .map(QuestionBank::getId)
                    .collect(Collectors.toSet());
            bankIdInMemoryMap = userQuestionCardManager.getBankIdInMemoryPlanMap(loginUser.getId(), questionBankIds);
        }

        // 4. 填充信息
        for (QuestionBankVO vo : questionBankVOList) {
            Long userId = vo.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            vo.setUser(userService.getUserVO(user));
            vo.setQuestionCount(bankIdQuestionCountMap.getOrDefault(vo.getId(), 0L));
            vo.setInMemoryPlan(bankIdInMemoryMap.getOrDefault(vo.getId(), false));
        }

        Page<QuestionBankVO> questionBankVOPage = new Page<>(questionBankPage.getCurrent(), questionBankPage.getSize(), questionBankPage.getTotal());
        questionBankVOPage.setRecords(questionBankVOList);
        return questionBankVOPage;
    }

    /**
     * 分页获取题库列表（封装了分页查询）
     *
     * @param questionBankQueryRequest
     * @return
     */
    @Override
    public Page<QuestionBank> listQuestionBankByPage(QuestionBankQueryRequest questionBankQueryRequest) {
        long current = questionBankQueryRequest.getCurrent();
        long size = questionBankQueryRequest.getPageSize();
        return this.page(
                new Page<>(current, size),
                this.getQueryWrapper(questionBankQueryRequest)
        );
    }

    /**
     * 分页获取题库VO列表（封装）
     */
    @Override
    public Page<QuestionBankVO> listQuestionBankVOByPage(QuestionBankQueryRequest questionBankQueryRequest, HttpServletRequest request) {
        long current = questionBankQueryRequest.getCurrent();
        long size = questionBankQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);

        // 使用 Manager 分页
        Page<QuestionBank> questionBankPage = this.page(
                new Page<>(current, size),
                this.getQueryWrapper(questionBankQueryRequest)
        );

        return getQuestionBankVOPage(questionBankPage, request, questionBankQueryRequest);
    }




    @Override
    public long addQuestionBank(QuestionBankAddRequest questionBankAddRequest, User loginUser) throws IOException {
        // 1. 校验新增参数
        ThrowUtils.throwIf(questionBankAddRequest == null, ErrorCode.PARAMS_ERROR);

        // 2. 赋值对象属性
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankAddRequest, questionBank);

        // 3. 校验插入的数据的参数并插入数据库
        validQuestionBank(questionBank, true);
        questionBank.setUserId(loginUser.getId());
        boolean result = save(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        QuestionBankDoc doc = QuestionBankConvert.toDoc(questionBank);
        questionBankEsService.create(doc);
        return questionBank.getId();
    }

    @Override
    public boolean deleteQuestionBank(long id, User loginUser) throws IOException {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);

        // 校验是否有删除权限
        if (!oldQuestionBank.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        questionBankEsService.delete(id);

        return true;
    }

    @Override
    public boolean updateQuestionBank(QuestionBankUpdateRequest questionBankUpdateRequest) throws IOException {
        // 1. 校验相关参数
        if (questionBankUpdateRequest == null || questionBankUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankUpdateRequest, questionBank);
        validQuestionBank(questionBank, false);

        // 2. 生成插入的数据
        long id = questionBankUpdateRequest.getId();
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = updateById(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        QuestionBankDoc doc = QuestionBankConvert.toDoc(questionBank);
        questionBankEsService.update(id,doc);
        return true;
    }

    @Override
    public QuestionBankVO getQuestionBankVoById(Long questionBankId) {
        QuestionBank questionBank = getById(questionBankId);
        ThrowUtils.throwIf(questionBank == null, ErrorCode.NOT_FOUND_ERROR);
        return questionBankConverter.toVo(questionBank);
    }

    @Override
    public boolean editQuestionBank(QuestionBankEditRequest questionBankEditRequest, User loginUser) {
        // 校验参数
        if (questionBankEditRequest == null || questionBankEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankEditRequest, questionBank);
        validQuestionBank(questionBank, false);

        // 查询旧数据并且校验权限
        long id = questionBankEditRequest.getId();
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldQuestionBank.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = updateById(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }

    /**
     * 校验数据
     */
    private void validQuestionBank(QuestionBank questionBank, boolean add) {
        ThrowUtils.throwIf(questionBank == null, ErrorCode.PARAMS_ERROR);
        String title = questionBank.getTitle();
        if (add) {
            ThrowUtils.throwIf(StringUtils.isBlank(title), ErrorCode.PARAMS_ERROR);
        }
        if (StringUtils.isNotBlank(title)) {
            ThrowUtils.throwIf(title.length() > 80, ErrorCode.PARAMS_ERROR, "标题过长");
        }
    }

    @Override
    public Page<QuestionBankVO> esSearch(QuestionBankEsQueryRequest questionBankEsQueryRequest, HttpServletRequest request) throws IOException {

        PageResult<QuestionBankDoc> questionBankDocPage=questionBankEsService.search(questionBankEsQueryRequest);
        List<QuestionBankDoc> questionBankDocList=questionBankDocPage.getResults();
        List<QuestionBank> questionBankList = questionBankDocList.stream().map(QuestionBankConvert::toEntity).collect(Collectors.toList());
        Page<QuestionBank> questionBankPage = new Page<>(questionBankEsQueryRequest.getCurrent(), questionBankEsQueryRequest.getPageSize(), questionBankDocPage.getTotalHits());
        questionBankPage.setRecords(questionBankList);
        QuestionBankQueryRequest questionBankQueryRequest = new QuestionBankQueryRequest();
        questionBankQueryRequest.setSearchText(questionBankEsQueryRequest.getKeyword());
        return getQuestionBankVOPage(questionBankPage, request,questionBankQueryRequest);
    }

    @Override
    public void syncAll() throws IOException {
        questionBankEsService.syncAll();
    }


}
