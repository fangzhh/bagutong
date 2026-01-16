package com.ms.bagutong.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.manager.QuestionBankQuestionManager;
import com.ms.bagutong.mapper.QuestionMapper;
import com.ms.bagutong.model.convert.QuestionConvert;
import com.ms.bagutong.model.dto.question.*;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionVO;
import com.ms.bagutong.model.converter.QuestionConverter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

import com.ms.bagutong.model.vo.UserVO;
import com.ms.bagutong.service.QuestionEsService;
import com.ms.bagutong.service.QuestionService;
import com.ms.bagutong.service.UserService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.ObjectUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 题目服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Resource
    private UserService userService;

    @Resource
    private QuestionBankQuestionManager questionBankQuestionManager;

    @Resource
    private QuestionConverter questionConverter;

    @Resource
    private QuestionEsService questionEsService;

    /**
     * 分页获取题目封装
     */
    private Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request) {
        List<Question> questionList = questionPage.getRecords();
        Page<QuestionVO> questionVOPage = new Page<>(questionPage.getCurrent(), questionPage.getSize(), questionPage.getTotal());
        if (CollUtil.isEmpty(questionList)) {
            return questionVOPage;
        }

        // 1. 转换基础 VO
        List<QuestionVO> questionVOList = questionList.stream().map(questionConverter::toVo).collect(Collectors.toList());

        // 2. 关联查询用户信息
        Set<Long> userIdSet = questionList.stream().map(Question::getUserId).collect(Collectors.toSet());
        List<User> userList = userService.listByIds(userIdSet);
        Map<Long, UserVO> userIdUserVOMap = userService.getUserVO(userList).stream()
                .collect(Collectors.toMap(UserVO::getId, userVO -> userVO));

        // 3. 填充信息
        for (int i = 0; i < questionList.size(); i++) {
            Question question = questionList.get(i);
            QuestionVO questionVO = questionVOList.get(i);
            Long userId = question.getUserId();
            if (userIdUserVOMap.containsKey(userId)) {
                questionVO.setUserVO(userIdUserVOMap.get(userId));
            }
        }

        questionVOPage.setRecords(questionVOList);
        return questionVOPage;
    }

    @Override
    public Page<QuestionVO> listQuestionVOByPage(QuestionQueryRequest questionQueryRequest, HttpServletRequest request) {
        // 限制爬虫
        long size = questionQueryRequest.getPageSize();
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);

        // 复用分页查询逻辑
        Page<Question> questionPage = listQuestionByPage(questionQueryRequest);

        return getQuestionVOPage(questionPage, request);
    }

    @Override
    public void syncAll() throws IOException {
        questionEsService.syncAll();
    }

    @Override
    public Page<QuestionVO> esSearch(QuestionEsQueryRequest questionEsQueryRequest,
                                     HttpServletRequest request) throws IOException {
        PageResult<QuestionDoc> questionDocPage=questionEsService.search(questionEsQueryRequest);
        List<QuestionDoc> questionDocList=questionDocPage.getResults();
        List<Question> questionList = questionDocList.stream().map(QuestionConvert::toEntity).collect(Collectors.toList());
        Page<Question> questionPage = new Page<>(questionEsQueryRequest.getCurrent(), questionEsQueryRequest.getPageSize(), questionDocPage.getTotalHits());
        questionPage.setRecords(questionList);
        return getQuestionVOPage(questionPage, request);

    }

    /**
     * 添加题目
     */
    @Override
    public long addQuestion(QuestionAddRequest questionAddRequest, User loginUser) throws IOException {
        ThrowUtils.throwIf(questionAddRequest == null, ErrorCode.PARAMS_ERROR);

        Question question = new Question();
        BeanUtils.copyProperties(questionAddRequest, question);
        validQuestion(question, true);
        question.setUserId(loginUser.getId());

        boolean result = save(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        QuestionDoc doc = QuestionConvert.toDoc(question);
        questionEsService.create(doc);

        return question.getId();
    }

    /**
     * 删除题目
     */
    @Override
    public boolean deleteQuestion(long id, User loginUser) throws IOException {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldQuestion.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        questionEsService.delete(id);
        return true;
    }

    @Override
    public QuestionVO getQuestionVoById(Long questionId) {
        Question question = getById(questionId);
        ThrowUtils.throwIf(question == null, ErrorCode.NOT_FOUND_ERROR);

        return questionConverter.toVo(question);
    }

    /**
     * 更新题目
     */
    @Override
    public boolean updateQuestion(QuestionUpdateRequest questionUpdateRequest) throws IOException {
        if (questionUpdateRequest == null || questionUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Question question = new Question();
        BeanUtils.copyProperties(questionUpdateRequest, question);
        validQuestion(question, false);

        long id = questionUpdateRequest.getId();
        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);

        boolean result = updateById(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        QuestionDoc doc = QuestionConvert.toDoc(question);
        questionEsService.update(id,doc);
        return true;
    }

    /**
     * 编辑题目
     */
    @Override
    public boolean editQuestion(QuestionEditRequest questionEditRequest, User loginUser) {
        if (questionEditRequest == null || questionEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Question question = new Question();
        BeanUtils.copyProperties(questionEditRequest, question);
        validQuestion(question, false);

        long id = questionEditRequest.getId();
        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldQuestion.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        boolean result = updateById(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }

    /**
     * 根据题库ID分页获取题目VO列表
     */
    @Override
    public Page<QuestionVO> listQuestionVOByQuestionBankId(QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest, HttpServletRequest request) {
        Page<Question> questionPage = listQuestionByQuestionBankId(questionBankQuestionQueryRequest);

        return getQuestionVOPage(questionPage, request);
    }

    /**
     * 获取查询条件
     */
    private Wrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        if (questionQueryRequest == null) {
            return queryWrapper;
        }

        Long id = questionQueryRequest.getId();
        Long notId = questionQueryRequest.getNotId();
        String title = questionQueryRequest.getTitle();
        String content = questionQueryRequest.getContent();
        String searchText = questionQueryRequest.getSearchText();
        List<String> tagList = questionQueryRequest.getTags();
        Long userId = questionQueryRequest.getUserId();

        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            // 需要拼接查询条件
            queryWrapper.and(qw -> qw.like(Question::getTitle, searchText).or().like(Question::getContent, searchText));
        }

        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), Question::getTitle, title);
        queryWrapper.like(StringUtils.isNotBlank(content), Question::getContent, content);

        // JSON 数组查询
        if (CollUtil.isNotEmpty(tagList)) {
            for (String tag : tagList) {
                queryWrapper.like(Question::getTags, "\"" + tag + "\"");
            }
        }

        // 精确查询
        queryWrapper.ne(ObjectUtils.isNotEmpty(notId), Question::getId, notId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), Question::getId, id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), Question::getUserId, userId);

        queryWrapper.orderByDesc(Question::getCreateTime);

        return queryWrapper;
    }

    /**
     * 分页获取题目列表（封装了分页查询）
     *
     * @param questionQueryRequest
     * @return
     */
    private Page<Question> listQuestionByPage(QuestionQueryRequest questionQueryRequest) {
        long current = questionQueryRequest.getCurrent();
        long size = questionQueryRequest.getPageSize();
        // 使用 Manager 进行分页查询
        return this.page(
                new Page<>(current, size),
                this.getQueryWrapper(questionQueryRequest)
        );
    }

    /**
     * 根据题库ID分页获取题目列表
     */
    private Page<Question> listQuestionByQuestionBankId(QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest) {
        ThrowUtils.throwIf(questionBankQuestionQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = questionBankQuestionQueryRequest.getCurrent();
        long size = questionBankQuestionQueryRequest.getPageSize();
        Long questionBankId = questionBankQuestionQueryRequest.getQuestionBankId();
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");

        // 使用 Manager 查询题库题目关联
        Page<QuestionBankQuestion> questionBankQuestionPage = questionBankQuestionManager.page(
                new Page<>(current, size),
                questionBankQuestionManager.lambdaQuery().eq(QuestionBankQuestion::getQuestionBankId, questionBankId)
        );

        List<QuestionBankQuestion> questionBankQuestionList = questionBankQuestionPage.getRecords();
        if (questionBankQuestionList.isEmpty()) {
            Page<Question> questionPage = new Page<>(current, size, 0);
            questionPage.setRecords(new ArrayList<>());
            return questionPage;
        }

        List<Long> questionIdList = questionBankQuestionList.stream()
                .map(QuestionBankQuestion::getQuestionId)
                .collect(Collectors.toList());

        List<Question> questionList = listByIds(questionIdList);

        Page<Question> questionPage = new Page<>(current, size, questionBankQuestionPage.getTotal());
        questionPage.setRecords(questionList);

        return questionPage;
    }

    /**
     * 校验数据
     */
    private void validQuestion(Question question, boolean add) {
        ThrowUtils.throwIf(question == null, ErrorCode.PARAMS_ERROR);
        String title = question.getTitle();
        // 创建数据时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isBlank(title), ErrorCode.PARAMS_ERROR);
        }
        // 修改数据时，有参数则校验
        if (StringUtils.isNotBlank(title)) {
            ThrowUtils.throwIf(title.length() > 80, ErrorCode.PARAMS_ERROR, "标题过长");
        }
    }
}
