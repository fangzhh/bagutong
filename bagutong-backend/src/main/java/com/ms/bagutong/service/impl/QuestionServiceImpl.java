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
import com.ms.bagutong.mapper.QuestionMapper;
import com.ms.bagutong.model.dto.question.QuestionAddRequest;
import com.ms.bagutong.model.dto.question.QuestionEditRequest;
import com.ms.bagutong.model.dto.question.QuestionQueryRequest;
import com.ms.bagutong.model.dto.question.QuestionUpdateRequest;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionVO;
import com.ms.bagutong.model.vo.UserVO;
import com.ms.bagutong.service.QuestionBankQuestionService;
import com.ms.bagutong.service.QuestionService;
import com.ms.bagutong.service.UserService;
import com.ms.bagutong.utils.SqlUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**类
 * 题目服务实现 继承ServiceImpl以提供基本的CRUD操作，实现QuestionService接口定义的业务方法
 *
 *
 * @author RobustH
 */ // 标识为Spring服务层组件
@Service // Lombok注解，用于日志记录
@Slf4j
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {
 // 注入UserService依赖
    @Resource
    private UserService userService;

    @Resource
    private QuestionBankQuestionService questionBankQuestionService;

    /**
     * 校验数据
     *
     * @param question
     * @param add      对创建的数据进行校验
     */
    @Override
    public void validQuestion(Question question, boolean add) {
        ThrowUtils.throwIf(question == null, ErrorCode.PARAMS_ERROR);
        // todo 从对象中取值
        String title = question.getTitle();
        // 创建数据时，参数不能为空
        if (add) {
            // todo 补充校验规则
            ThrowUtils.throwIf(StringUtils.isBlank(title), ErrorCode.PARAMS_ERROR);
        }
        // 修改数据时，有参数则校验
        // todo 补充校验规则
        if (StringUtils.isNotBlank(title)) {
            ThrowUtils.throwIf(title.length() > 80, ErrorCode.PARAMS_ERROR, "标题过长");
        }
    }

    /**
     * 获取查询条件
     *
     * @param questionQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        if (questionQueryRequest == null) {
            return queryWrapper;
        }
        // todo 从对象中取值
        Long id = questionQueryRequest.getId();
        Long notId = questionQueryRequest.getNotId();
        String title = questionQueryRequest.getTitle();
        String content = questionQueryRequest.getContent();
        String searchText = questionQueryRequest.getSearchText();
        String sortField = questionQueryRequest.getSortField();
        String sortOrder = questionQueryRequest.getSortOrder();
        List<String> tagList = questionQueryRequest.getTags();
        Long userId = questionQueryRequest.getUserId();
        // todo 补充需要的查询条件
        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            // 需要拼接查询条件
            queryWrapper.and(qw -> qw.like("title", searchText).or().like("content", searchText));
        }
        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
        // JSON 数组查询
        if (CollUtil.isNotEmpty(tagList)) {
            for (String tag : tagList) {
                queryWrapper.like("tags", "\"" + tag + "\"");
            }
        }
        // 精确查询
        queryWrapper.ne(ObjectUtils.isNotEmpty(notId), "id", notId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        // 排序规则
        if (SqlUtils.validSortField(sortField)) {
            boolean isAsc = sortOrder.equals(CommonConstant.SORT_ORDER_ASC);
            queryWrapper.orderBy(true, isAsc, sortField);
        }
        return queryWrapper;
    }

    /**
     * 获取题目封装
     *
     * @param question
     * @param request
     * @return
     */
    @Override
    public QuestionVO getQuestionVO(Question question, HttpServletRequest request) {
        // 对象转封装类
        QuestionVO questionVO = QuestionVO.objToVo(question);

        // todo 可以根据需要为封装对象补充值，不需要的内容可以删除
        // region 可选
        // 1. 关联查询用户信息
//        Long userId = question.getUserId();
//        User user = null;
//        if (userId != null && userId > 0) {
//            user = userService.getById(userId);
//        }
//        UserVO userVO = userService.getUserVO(user);
//        questionVO.setUser(userVO);
        // endregion

        return questionVO;
    }

    /**
     * 分页获取题目封装
     *
     * @param questionPage
     * @param request
     * @return
     */
    @Override
    public Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request) {
        List<Question> questionList = questionPage.getRecords();
        Page<QuestionVO> questionVOPage = new Page<>(questionPage.getCurrent(), questionPage.getSize(), questionPage.getTotal());
        if (CollUtil.isEmpty(questionList)) {
            return questionVOPage;
        }
        // 对象列表 => 封装对象列表
        List<QuestionVO> questionVOList = questionList.stream().map(question -> {
            return QuestionVO.objToVo(question);
        }).collect(Collectors.toList());

        // todo 可以根据需要为封装对象补充值，不需要的内容可以删除
        // region 可选
        // 1. 关联查询用户信息
        Set<Long> userIdSet = questionList.stream().map(Question::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        // 2. 已登录，获取用户点赞、收藏状态
        Map<Long, Boolean> questionIdHasThumbMap = new HashMap<>();
        Map<Long, Boolean> questionIdHasFavourMap = new HashMap<>();
        User loginUser = userService.getLoginUserPermitNull(request);

        questionVOPage.setRecords(questionVOList);
        return questionVOPage;
    }

    /**
     * 添加题目（业务逻辑）
     *
     * @param questionAddRequest
     * @param loginUser
     * @return 新题目ID
     */
    @Override
    public long addQuestion(QuestionAddRequest questionAddRequest, User loginUser) {
        ThrowUtils.throwIf(questionAddRequest == null, ErrorCode.PARAMS_ERROR);
        // DTO 转实体
        Question question = new Question();
        BeanUtils.copyProperties(questionAddRequest, question);
        // 数据校验
        validQuestion(question, true);
        // 填充默认值
        question.setUserId(loginUser.getId());
        // 写入数据库
        boolean result = save(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return question.getId();
    }

    /**
     * 删除题目（业务逻辑）
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    @Override
    public boolean deleteQuestion(long id, User loginUser) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 判断是否存在
        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可删除
        if (!oldQuestion.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 操作数据库
        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    /**
     * 更新题目（业务逻辑）
     *
     * @param questionUpdateRequest
     * @return 是否成功
     */
    @Override
    public boolean updateQuestion(QuestionUpdateRequest questionUpdateRequest) {
        if (questionUpdateRequest == null || questionUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // DTO 转实体
        Question question = new Question();
        BeanUtils.copyProperties(questionUpdateRequest, question);
        // 数据校验
        validQuestion(question, false);
        // 判断是否存在
        long id = questionUpdateRequest.getId();
        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean result = updateById(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    /**
     * 编辑题目（业务逻辑）
     *
     * @param questionEditRequest
     * @param loginUser
     * @return 是否成功
     */
    @Override
    public boolean editQuestion(QuestionEditRequest questionEditRequest, User loginUser) {
        if (questionEditRequest == null || questionEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // DTO 转实体
        Question question = new Question();
        BeanUtils.copyProperties(questionEditRequest, question);
        // 数据校验
        validQuestion(question, false);
        // 判断是否存在
        long id = questionEditRequest.getId();
        Question oldQuestion = getById(id);
        ThrowUtils.throwIf(oldQuestion == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可编辑
        if (!oldQuestion.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 操作数据库
        boolean result = updateById(question);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    /**
     * 根据题库ID分页获取题目列表
     *
     * @param questionBankQuestionQueryRequest
     * @return 题目分页列表
     */
    @Override
    public Page<Question> listQuestionByQuestionBankId(QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest) {
        ThrowUtils.throwIf(questionBankQuestionQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = questionBankQuestionQueryRequest.getCurrent();
        long size = questionBankQuestionQueryRequest.getPageSize();
        Long questionBankId = questionBankQuestionQueryRequest.getQuestionBankId();
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");

        // 查询题库题目关联表
        Page<QuestionBankQuestion> questionBankQuestionPage = questionBankQuestionService.page(
                new Page<>(current, size),
                questionBankQuestionService.getQueryWrapper(questionBankQuestionQueryRequest));

        // 获取题目ID列表
        List<QuestionBankQuestion> questionBankQuestionList = questionBankQuestionPage.getRecords();
        if (questionBankQuestionList.isEmpty()) {
            Page<Question> questionPage = new Page<>(current, size, 0);
            questionPage.setRecords(new ArrayList<>());
            return questionPage;
        }

        List<Long> questionIdList = questionBankQuestionList.stream()
                .map(QuestionBankQuestion::getQuestionId)
                .collect(Collectors.toList());

        // 根据题目ID列表查询题目
        List<Question> questionList = listByIds(questionIdList);

        // 构建分页结果
        Page<Question> questionPage = new Page<>(current, size, questionBankQuestionPage.getTotal());
        questionPage.setRecords(questionList);

        return questionPage;
    }

    /**
     * 根据题库ID分页获取题目VO列表
     *
     * @param questionBankQuestionQueryRequest
     * @param request
     * @return 题目VO分页列表
     */
    @Override
    public Page<QuestionVO> listQuestionVOByQuestionBankId(QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(questionBankQuestionQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = questionBankQuestionQueryRequest.getCurrent();
        long size = questionBankQuestionQueryRequest.getPageSize();
        Long questionBankId = questionBankQuestionQueryRequest.getQuestionBankId();
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);

        // 查询题库题目关联表
        Page<QuestionBankQuestion> questionBankQuestionPage = questionBankQuestionService.page(
                new Page<>(current, size),
                questionBankQuestionService.getQueryWrapper(questionBankQuestionQueryRequest));

        // 获取题目ID列表
        List<QuestionBankQuestion> questionBankQuestionList = questionBankQuestionPage.getRecords();
        if (questionBankQuestionList.isEmpty()) {
            Page<QuestionVO> questionVOPage = new Page<>(current, size, 0);
            questionVOPage.setRecords(new ArrayList<>());
            return questionVOPage;
        }

        List<Long> questionIdList = questionBankQuestionList.stream()
                .map(QuestionBankQuestion::getQuestionId)
                .collect(Collectors.toList());

        // 根据题目ID列表查询题目
        List<Question> questionList = listByIds(questionIdList);

        // 转换为VO
        List<QuestionVO> questionVOList = questionList.stream()
                .map(question -> getQuestionVO(question, request))
                .collect(Collectors.toList());

        // 构建分页结果
        Page<QuestionVO> questionVOPage = new Page<>(current, size, questionBankQuestionPage.getTotal());
        questionVOPage.setRecords(questionVOList);

        return questionVOPage;
    }

}
