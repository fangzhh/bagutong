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
import com.ms.bagutong.model.dto.questionBank.QuestionBankAddRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankEditRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankQueryRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankUpdateRequest;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionBankVO;
import com.ms.bagutong.model.vo.QuestionVO;
import com.ms.bagutong.service.QuestionBankService;
import com.ms.bagutong.service.QuestionService;
import com.ms.bagutong.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


/**
 * 题库接口
 *
 * @author RobustH
 */
@RestController
@RequestMapping("/question_bank")
@Slf4j
public class QuestionBankController {

    @Resource
    private QuestionBankService questionBankService;

    @Resource
    private UserService userService;

    @Resource
    private QuestionService questionService;

    // region 增删改查

    /**
     * 创建题库
     *
     * @param question_bankAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    public BaseResponse<Long> addQuestionBank(@RequestBody QuestionBankAddRequest question_bankAddRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long newQuestionBankId = questionBankService.addQuestionBank(question_bankAddRequest, loginUser);
        return ResultUtils.success(newQuestionBankId);
    }

    /**
     * 删除题库
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteQuestionBank(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = questionBankService.deleteQuestionBank(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    /**
     * 更新题库（仅管理员可用）
     *
     * @param question_bankUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateQuestionBank(@RequestBody QuestionBankUpdateRequest question_bankUpdateRequest) {
        boolean result = questionBankService.updateQuestionBank(question_bankUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取题库（封装类）
     *
     * @param id
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<QuestionBankVO> getQuestionBankVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        QuestionBank question_bank = questionBankService.getById(id);
        ThrowUtils.throwIf(question_bank == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(questionBankService.getQuestionBankVO(question_bank, request));
    }

    /**
     * 分页获取题库列表（仅管理员可用）
     *
     * @param question_bankQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<QuestionBank>> listQuestionBankByPage(@RequestBody QuestionBankQueryRequest question_bankQueryRequest) {
        long current = question_bankQueryRequest.getCurrent();
        long size = question_bankQueryRequest.getPageSize();
        // 查询数据库
        Page<QuestionBank> question_bankPage = questionBankService.page(new Page<>(current, size),
                questionBankService.getQueryWrapper(question_bankQueryRequest));
        return ResultUtils.success(question_bankPage);
    }

    /**
     * 分页获取题库列表（封装类）
     *
     * @param question_bankQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<QuestionBankVO>> listQuestionBankVOByPage(@RequestBody QuestionBankQueryRequest question_bankQueryRequest,
                                                               HttpServletRequest request) {
        long current = question_bankQueryRequest.getCurrent();
        long size = question_bankQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Page<QuestionBank> question_bankPage = questionBankService.page(new Page<>(current, size),
                questionBankService.getQueryWrapper(question_bankQueryRequest));
        // 获取封装类
        return ResultUtils.success(questionBankService.getQuestionBankVOPage(question_bankPage, request));
    }

    /**
     * 分页获取当前登录用户创建的题库列表
     *
     * @param question_bankQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<QuestionBankVO>> listMyQuestionBankVOByPage(@RequestBody QuestionBankQueryRequest question_bankQueryRequest,
                                                                 HttpServletRequest request) {
        ThrowUtils.throwIf(question_bankQueryRequest == null, ErrorCode.PARAMS_ERROR);
        // 补充查询条件，只查询当前登录用户的数据
        User loginUser = userService.getLoginUser(request);
        question_bankQueryRequest.setUserId(loginUser.getId());
        long current = question_bankQueryRequest.getCurrent();
        long size = question_bankQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Page<QuestionBank> question_bankPage = questionBankService.page(new Page<>(current, size),
                questionBankService.getQueryWrapper(question_bankQueryRequest));
        // 获取封装类
        return ResultUtils.success(questionBankService.getQuestionBankVOPage(question_bankPage, request));
    }

    /**
     * 编辑题库（给用户使用）
     *
     * @param question_bankEditRequest
     * @param request
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editQuestionBank(@RequestBody QuestionBankEditRequest question_bankEditRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = questionBankService.editQuestionBank(question_bankEditRequest, loginUser);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取题库下的题目列表（封装类）
     *
     * @param questionBankQuestionQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/question/list/page/vo")
    public BaseResponse<Page<QuestionVO>> listQuestionByQuestionBankIdVOByPage(
            @RequestBody QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest,
            HttpServletRequest request) {
        Page<QuestionVO> questionVOPage = questionService.listQuestionVOByQuestionBankId(questionBankQuestionQueryRequest, request);
        return ResultUtils.success(questionVOPage);
    }

    // endregion
}
