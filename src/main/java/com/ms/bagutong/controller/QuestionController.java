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
import com.ms.bagutong.model.dto.question.QuestionAddRequest;
import com.ms.bagutong.model.dto.question.QuestionEditRequest;
import com.ms.bagutong.model.dto.question.QuestionQueryRequest;
import com.ms.bagutong.model.dto.question.QuestionUpdateRequest;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionVO;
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
 * 题目接口
 *
 * @author RobustH
 */
@Tag(name = "题目管理", description = "题目的增删改查及搜索相关接口")
@RestController
@RequestMapping("/question")
@Slf4j
public class QuestionController {

    @Resource
    private QuestionService questionService;

    @Resource
    private UserService userService;

    // region 增删改查

    @Operation(summary = "创建题目", description = "用户创建新的题目")
    @PostMapping("/add")
    public BaseResponse<Long> addQuestion(
            @Parameter(description = "题目创建请求参数", required = true) @RequestBody QuestionAddRequest questionAddRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long newQuestionId = questionService.addQuestion(questionAddRequest, loginUser);
        return ResultUtils.success(newQuestionId);
    }

    @Operation(summary = "删除题目", description = "根据题目ID删除题目，仅创建者或管理员可删除")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteQuestion(
            @Parameter(description = "删除请求参数，包含要删除的题目ID", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = questionService.deleteQuestion(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "更新题目", description = "管理员更新题目信息")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateQuestion(
            @Parameter(description = "题目更新请求参数", required = true) @RequestBody QuestionUpdateRequest questionUpdateRequest) {
        boolean result = questionService.updateQuestion(questionUpdateRequest);
        return ResultUtils.success(result);
    }

    @Operation(summary = "根据ID获取题目", description = "根据题目ID获取题目详细信息")
    @GetMapping("/get/vo")
    public BaseResponse<QuestionVO> getQuestionVOById(
            @Parameter(description = "题目ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Question question = questionService.getById(id);
        ThrowUtils.throwIf(question == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(questionService.getQuestionVO(question, request));
    }

    @Operation(summary = "分页获取题目列表", description = "管理员分页查询题目列表，支持多条件筛选")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Question>> listQuestionByPage(
            @Parameter(description = "题目查询请求参数", required = true) @RequestBody QuestionQueryRequest questionQueryRequest) {
        long current = questionQueryRequest.getCurrent();
        long size = questionQueryRequest.getPageSize();
        // 查询数据库
        Page<Question> questionPage = questionService.page(new Page<>(current, size),
                questionService.getQueryWrapper(questionQueryRequest));
        return ResultUtils.success(questionPage);
    }

    @Operation(summary = "分页获取题目视图列表", description = "分页查询题目列表，支持多条件筛选")
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<QuestionVO>> listQuestionVOByPage(
            @Parameter(description = "题目查询请求参数", required = true) @RequestBody QuestionQueryRequest questionQueryRequest,
            HttpServletRequest request) {
        long current = questionQueryRequest.getCurrent();
        long size = questionQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Page<Question> questionPage = questionService.page(new Page<>(current, size),
                questionService.getQueryWrapper(questionQueryRequest));
        // 获取封装类
        return ResultUtils.success(questionService.getQuestionVOPage(questionPage, request));
    }

    @Operation(summary = "分页获取我的题目列表", description = "分页查询当前登录用户创建的题目列表")
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<QuestionVO>> listMyQuestionVOByPage(
            @Parameter(description = "题目查询请求参数", required = true) @RequestBody QuestionQueryRequest questionQueryRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(questionQueryRequest == null, ErrorCode.PARAMS_ERROR);
        // 补充查询条件，只查询当前登录用户的数据
        User loginUser = userService.getLoginUser(request);
        questionQueryRequest.setUserId(loginUser.getId());
        long current = questionQueryRequest.getCurrent();
        long size = questionQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Page<Question> questionPage = questionService.page(new Page<>(current, size),
                questionService.getQueryWrapper(questionQueryRequest));
        // 获取封装类
        return ResultUtils.success(questionService.getQuestionVOPage(questionPage, request));
    }

    @Operation(summary = "编辑题目", description = "用户编辑自己创建的题目")
    @PostMapping("/edit")
    public BaseResponse<Boolean> editQuestion(
            @Parameter(description = "题目编辑请求参数", required = true) @RequestBody QuestionEditRequest questionEditRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = questionService.editQuestion(questionEditRequest, loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "管理员根据题库ID分页获取题目列表", description = "管理员根据题库ID分页查询该题库下的所有题目")
    @PostMapping("/list/page/question_bank")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Question>> listQuestionByQuestionBankIdByPage(
            @Parameter(description = "题库题目查询请求参数", required = true) @RequestBody QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest,
            HttpServletRequest request) {
        Page<Question> questionPage = questionService.listQuestionByQuestionBankId(questionBankQuestionQueryRequest);
        return ResultUtils.success(questionPage);
    }

    // endregion
}
