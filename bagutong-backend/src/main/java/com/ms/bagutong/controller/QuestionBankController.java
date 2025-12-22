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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


/**
 * 题库接口
 *
 * @author RobustH
 */
@Tag(name = "题库管理", description = "题库的增删改查及搜索相关接口")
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

    @Operation(summary = "创建题库", description = "用户创建新的题库")
    @PostMapping("/add")
    public BaseResponse<Long> addQuestionBank(
            @Parameter(description = "题库创建请求参数", required = true) @RequestBody QuestionBankAddRequest question_bankAddRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long newQuestionBankId = questionBankService.addQuestionBank(question_bankAddRequest, loginUser);
        return ResultUtils.success(newQuestionBankId);
    }

    @Operation(summary = "删除题库", description = "根据题库ID删除题库，仅创建者或管理员可删除")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteQuestionBank(
            @Parameter(description = "删除请求参数，包含要删除的题库ID", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = questionBankService.deleteQuestionBank(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "更新题库", description = "管理员更新题库信息")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateQuestionBank(
            @Parameter(description = "题库更新请求参数", required = true) @RequestBody QuestionBankUpdateRequest question_bankUpdateRequest) {
        boolean result = questionBankService.updateQuestionBank(question_bankUpdateRequest);
        return ResultUtils.success(result);
    }

    @Operation(summary = "根据ID获取题库", description = "根据题库ID获取题库详细信息")
    @GetMapping("/get/vo")
    public BaseResponse<QuestionBankVO> getQuestionBankVOById(
            @Parameter(description = "题库ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        QuestionBank question_bank = questionBankService.getById(id);
        ThrowUtils.throwIf(question_bank == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(questionBankService.getQuestionBankVO(question_bank, request));
    }

    @Operation(summary = "分页获取题库列表", description = "管理员分页查询题库列表，支持多条件筛选")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<QuestionBank>> listQuestionBankByPage(
            @Parameter(description = "题库查询请求参数", required = true) @RequestBody QuestionBankQueryRequest question_bankQueryRequest) {
        long current = question_bankQueryRequest.getCurrent();
        long size = question_bankQueryRequest.getPageSize();
        // 查询数据库
        Page<QuestionBank> question_bankPage = questionBankService.page(new Page<>(current, size),
                questionBankService.getQueryWrapper(question_bankQueryRequest));
        return ResultUtils.success(question_bankPage);
    }

    @Operation(summary = "分页获取题库视图列表", description = "分页查询题库列表，支持多条件筛选")
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<QuestionBankVO>> listQuestionBankVOByPage(
            @Parameter(description = "题库查询请求参数", required = true) @RequestBody QuestionBankQueryRequest questionBankQueryRequest,
            HttpServletRequest request) {
        long current = questionBankQueryRequest.getCurrent();
        long size = questionBankQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        // 判断是否为查询自己的题库
        if (questionBankQueryRequest.getIsMyBank()) {
            User loginUser = userService.getLoginUser(request);
            questionBankQueryRequest.setUserId(loginUser.getId());
        }
        // 查询数据库
        Page<QuestionBank> question_bankPage = questionBankService.page(new Page<>(current, size),
                questionBankService.getQueryWrapper(questionBankQueryRequest));

        Page<QuestionBankVO> questionBankVOPage = questionBankService.getQuestionBankVOPage(question_bankPage, request, questionBankQueryRequest);


        // 获取封装类
        return ResultUtils.success(questionBankVOPage);
    }

    @Operation(summary = "分页获取我的题库列表", description = "分页查询当前登录用户创建的题库列表")
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<QuestionBankVO>> listMyQuestionBankVOByPage(
            @Parameter(description = "题库查询请求参数", required = true) @RequestBody QuestionBankQueryRequest question_bankQueryRequest,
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
        return ResultUtils.success(questionBankService.getQuestionBankVOPage(question_bankPage, request, question_bankQueryRequest));
    }

    @Operation(summary = "编辑题库", description = "用户编辑自己创建的题库")
    @PostMapping("/edit")
    public BaseResponse<Boolean> editQuestionBank(
            @Parameter(description = "题库编辑请求参数", required = true) @RequestBody QuestionBankEditRequest question_bankEditRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = questionBankService.editQuestionBank(question_bankEditRequest, loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "分页获取题库下的题目列表", description = "根据题库ID分页查询该题库下的所有题目")
    @PostMapping("/question/list/page/vo")
    public BaseResponse<Page<QuestionVO>> listQuestionByQuestionBankIdVOByPage(
            @Parameter(description = "题库题目查询请求参数", required = true) @RequestBody QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest,
            HttpServletRequest request) {
        Page<QuestionVO> questionVOPage = questionService.listQuestionVOByQuestionBankId(questionBankQuestionQueryRequest, request);
        return ResultUtils.success(questionVOPage);
    }

    // endregion
}
