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
import com.ms.bagutong.mapper.QuestionBankMapper;
import com.ms.bagutong.mapper.QuestionBankQuestionMapper;
import com.ms.bagutong.mapper.UserQuestionCardMapper;
import com.ms.bagutong.model.dto.questionBank.QuestionBankAddRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankEditRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankQueryRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankUpdateRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionBankVO;
import com.ms.bagutong.model.vo.UserVO;
import com.ms.bagutong.service.QuestionBankService;
import com.ms.bagutong.service.UserService;
import com.ms.bagutong.utils.SqlUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 题库服务实现
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://www.code-nav.cn">编程导航学习圈</a>
 */
@Service
@Slf4j
public class QuestionBankServiceImpl extends ServiceImpl<QuestionBankMapper, QuestionBank> implements QuestionBankService {

    @Resource
    private UserService userService;

    @Resource
    private UserQuestionCardMapper userQuestionCardMapper;

    @Resource
    private QuestionBankQuestionMapper questionBankQuestionMapper;

    /**
     * 校验数据
     *
     * @param question_bank
     * @param add      对创建的数据进行校验
     */
    @Override
    public void validQuestionBank(QuestionBank question_bank, boolean add) {
        ThrowUtils.throwIf(question_bank == null, ErrorCode.PARAMS_ERROR);
        // todo 从对象中取值
        String title = question_bank.getTitle();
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
     * @param questionBankQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest questionBankQueryRequest) {
        QueryWrapper<QuestionBank> queryWrapper = new QueryWrapper<>();
        if (questionBankQueryRequest == null) {
            return queryWrapper;
        }
        String title = questionBankQueryRequest.getTitle();
        String searchText = questionBankQueryRequest.getSearchText();
        String sortField = questionBankQueryRequest.getSortField();
        String sortOrder = questionBankQueryRequest.getSortOrder();
        Long userId = questionBankQueryRequest.getUserId();
        // todo 补充需要的查询条件
        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            // 需要拼接查询条件
            queryWrapper.and(qw -> qw.like("title", searchText).or().like("description", searchText));
        }
        if (questionBankQueryRequest.getUserId()!=null) {
            queryWrapper.eq("user_id", userId);
        } else {
            queryWrapper.eq("is_public", 1);
        }

        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        // 排序规则
        if (SqlUtils.validSortField(sortField)) {
            boolean isAsc = sortOrder.equals(CommonConstant.SORT_ORDER_ASC);
            queryWrapper.orderBy(true, isAsc, sortField);
        }
        return queryWrapper;
    }

    /**
     * 获取题库封装
     *
     * @param question_bank
     * @param request
     * @return
     */
    @Override
    public QuestionBankVO getQuestionBankVO(QuestionBank question_bank, HttpServletRequest request) {
        // 对象转封装类
        QuestionBankVO question_bankVO = QuestionBankVO.objToVo(question_bank);

        // todo 可以根据需要为封装对象补充值，不需要的内容可以删除
        // region 可选
        // 1. 关联查询用户信息
        Long userId = question_bank.getUserId();
        User user = null;
        if (userId != null && userId > 0) {
            user = userService.getById(userId);
        }
        UserVO userVO = userService.getUserVO(user);
        question_bankVO.setUser(userVO);
        // 2. 已登录，获取用户点赞、收藏状态
        long question_bankId = question_bank.getId();
        User loginUser = userService.getLoginUserPermitNull(request);
        // endregion

        return question_bankVO;
    }

    /**
     * 分页获取题库封装
     *
     * @param question_bankPage
     * @param request
     * @param queryRequest
     * @return
     */
    @Override
    public Page<QuestionBankVO> getQuestionBankVOPage(Page<QuestionBank> question_bankPage, HttpServletRequest request, QuestionBankQueryRequest queryRequest) {
        List<QuestionBank> question_bankList = question_bankPage.getRecords();
        Page<QuestionBankVO> question_bankVOPage = new Page<>(question_bankPage.getCurrent(), question_bankPage.getSize(), question_bankPage.getTotal());
        if (CollUtil.isEmpty(question_bankList)) {
            return question_bankVOPage;
        }
        // 对象列表 => 封装对象列表
        List<QuestionBankVO> question_bankVOList = question_bankList.stream().map(question_bank -> {
            return QuestionBankVO.objToVo(question_bank);
        }).collect(Collectors.toList());

        // todo 可以根据需要为封装对象补充值，不需要的内容可以删除
        // region 可选
        // 1. 关联查询用户信息
        Set<Long> userIdSet = question_bankList.stream().map(QuestionBank::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        // 2. 已登录，获取用户点赞、收藏状态
        Map<Long, Boolean> question_bankIdHasThumbMap = new HashMap<>();
        Map<Long, Boolean> question_bankIdHasFavourMap = new HashMap<>();
        User loginUser = userService.getLoginUserPermitNull(request);
        
        // 3. 如果是来自智能复习菜单的查询，检查用户是否已将题库加入记忆规划
        if (queryRequest != null && Boolean.TRUE.equals(queryRequest.getFromSmartReview()) && loginUser != null) {
            // 获取用户已加入记忆规划的题库ID集合
            Set<Long> questionBankIdsInMemory = question_bankList.stream()
                    .map(QuestionBank::getId)
                    .collect(Collectors.toSet());
            
            // 批量查询用户在这些题库中是否有卡片
            Map<Long, Boolean> bankIdInMemoryMap = new HashMap<>();
            for (Long bankId : questionBankIdsInMemory) {
                LambdaQueryWrapper<com.ms.bagutong.model.entity.UserQuestionCard> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(com.ms.bagutong.model.entity.UserQuestionCard::getUserId, loginUser.getId())
                       .eq(com.ms.bagutong.model.entity.UserQuestionCard::getQuestionBankId, bankId)
                       .last("LIMIT 1");
                long count = userQuestionCardMapper.selectCount(wrapper);
                bankIdInMemoryMap.put(bankId, count > 0);
            }
            
            // 设置inMemoryPlan字段
            question_bankVOList.forEach(vo -> {
                vo.setInMemoryPlan(bankIdInMemoryMap.getOrDefault(vo.getId(), false));
            });
        }
        
        // 4. 批量查询每个题库的题目数量
        Set<Long> questionBankIds = question_bankList.stream()
                .map(QuestionBank::getId)
                .collect(Collectors.toSet());
        Map<Long, Long> bankIdQuestionCountMap = new HashMap<>();
        for (Long bankId : questionBankIds) {
            LambdaQueryWrapper<com.ms.bagutong.model.entity.QuestionBankQuestion> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(com.ms.bagutong.model.entity.QuestionBankQuestion::getQuestionBankId, bankId);
            long questionCount = questionBankQuestionMapper.selectCount(wrapper);
            bankIdQuestionCountMap.put(bankId, questionCount);
        }
        
        // 设置questionCount字段
        question_bankVOList.forEach(vo -> {
            vo.setQuestionCount(bankIdQuestionCountMap.getOrDefault(vo.getId(), 0L));
        });
        // endregion

        question_bankVOPage.setRecords(question_bankVOList);
        return question_bankVOPage;
    }

    /**
     * 添加题库（业务逻辑）
     *
     * @param questionBankAddRequest
     * @param loginUser
     * @return 新题库ID
     */
    @Override
    public long addQuestionBank(QuestionBankAddRequest questionBankAddRequest, User loginUser) {
        ThrowUtils.throwIf(questionBankAddRequest == null, ErrorCode.PARAMS_ERROR);
        // DTO 转实体
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankAddRequest, questionBank);
        // 数据校验
        validQuestionBank(questionBank, true);
        // 填充默认值
        questionBank.setUserId(loginUser.getId());
        // 写入数据库
        boolean result = save(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return questionBank.getId();
    }

    /**
     * 删除题库（业务逻辑）
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    @Override
    public boolean deleteQuestionBank(long id, User loginUser) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 判断是否存在
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可删除
        if (!oldQuestionBank.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 操作数据库
        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    /**
     * 更新题库（业务逻辑）
     *
     * @param questionBankUpdateRequest
     * @return 是否成功
     */
    @Override
    public boolean updateQuestionBank(QuestionBankUpdateRequest questionBankUpdateRequest) {
        if (questionBankUpdateRequest == null || questionBankUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // DTO 转实体
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankUpdateRequest, questionBank);
        // 数据校验
        validQuestionBank(questionBank, false);
        // 判断是否存在
        long id = questionBankUpdateRequest.getId();
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean result = updateById(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    /**
     * 编辑题库（业务逻辑）
     *
     * @param questionBankEditRequest
     * @param loginUser
     * @return 是否成功
     */
    @Override
    public boolean editQuestionBank(QuestionBankEditRequest questionBankEditRequest, User loginUser) {
        if (questionBankEditRequest == null || questionBankEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // DTO 转实体
        QuestionBank questionBank = new QuestionBank();
        BeanUtils.copyProperties(questionBankEditRequest, questionBank);
        // 数据校验
        validQuestionBank(questionBank, false);
        // 判断是否存在
        long id = questionBankEditRequest.getId();
        QuestionBank oldQuestionBank = getById(id);
        ThrowUtils.throwIf(oldQuestionBank == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可编辑
        if (!oldQuestionBank.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 操作数据库
        boolean result = updateById(questionBank);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

}
