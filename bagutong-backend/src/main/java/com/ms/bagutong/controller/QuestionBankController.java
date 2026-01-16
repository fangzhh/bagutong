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
import com.ms.bagutong.model.dto.question.QuestionEsQueryRequest;
import com.ms.bagutong.model.dto.questionBank.*;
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

import java.io.IOException;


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

    /* ==================================== 用户相关接口 ==================================== */
    @Operation(summary = "创建题库", description = "用户创建新的题库")
    @PostMapping("/add")
    public BaseResponse<Long> addQuestionBank(
            @Parameter(description = "题库创建请求参数", required = true) @RequestBody QuestionBankAddRequest questionBankAddRequest,
            HttpServletRequest request) throws IOException {
        User loginUser = userService.getLoginUser(request);

        long newQuestionBankId = questionBankService.addQuestionBank(questionBankAddRequest, loginUser);

        return ResultUtils.success(newQuestionBankId);
    }

    @Operation(summary = "删除题库", description = "根据题库ID删除题库，仅创建者或管理员可删除")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteQuestionBank(
            @Parameter(description = "删除请求参数，包含要删除的题库ID", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) throws IOException {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);

        User loginUser = userService.getLoginUser(request);

        boolean result = questionBankService.deleteQuestionBank(deleteRequest.getId(), loginUser);

        return ResultUtils.success(result);
    }

    @Operation(summary = "根据ID获取题库", description = "根据题库ID获取题库详细信息")
    @GetMapping("/get/vo")
    public BaseResponse<QuestionBankVO> getQuestionBankVOById(
            @Parameter(description = "题库ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        return ResultUtils.success(questionBankService.getQuestionBankVoById(id));
    }

    @Operation(summary = "分页获取题库视图列表", description = "分页查询题库列表，支持多条件筛选")
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<QuestionBankVO>> listQuestionBankVOByPage(
            @Parameter(description = "题库查询请求参数", required = true) @RequestBody QuestionBankQueryRequest questionBankQueryRequest,
            HttpServletRequest request) {
        // 判断是否为查询自己的题库
        if (questionBankQueryRequest.getIsMyBank()) {
            User loginUser = userService.getLoginUser(request);
            questionBankQueryRequest.setUserId(loginUser.getId());
        }

        Page<QuestionBankVO> questionBankVOPage = questionBankService.listQuestionBankVOByPage(questionBankQueryRequest, request);

        return ResultUtils.success(questionBankVOPage);
    }

    @Operation(summary = "编辑题库", description = "用户编辑自己创建的题库")
    @PostMapping("/edit")
    public BaseResponse<Boolean> editQuestionBank(
            @Parameter(description = "题库编辑请求参数", required = true) @RequestBody QuestionBankEditRequest questionBankEditRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = questionBankService.editQuestionBank(questionBankEditRequest, loginUser);

        return ResultUtils.success(result);
    }



    /* 搜索 */
    @GetMapping("/esSearch")
    public BaseResponse<Page<QuestionBankVO>> esSearch( @Parameter(description = "题目Es查询请求参数", required = true) QuestionBankEsQueryRequest questionBankEsQueryRequest,
                                                    HttpServletRequest request) throws IOException {
        Page<QuestionBankVO> questionBankVOPage = questionBankService.esSearch(questionBankEsQueryRequest,request);
        return ResultUtils.success(questionBankVOPage);
    }


    /* ==================================== 管理员相关接口 ==================================== */
    @Operation(summary = "更新题库", description = "管理员更新题库信息")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateQuestionBank(
            @Parameter(description = "题库更新请求参数", required = true) @RequestBody QuestionBankUpdateRequest questionBankUpdateRequest) throws IOException {
        boolean result = questionBankService.updateQuestionBank(questionBankUpdateRequest);

        return ResultUtils.success(result);
    }

    @Operation(summary = "分页获取题库列表", description = "管理员分页查询题库列表，支持多条件筛选")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<QuestionBank>> listQuestionBankByPage(
            @Parameter(description = "题库查询请求参数", required = true) @RequestBody QuestionBankQueryRequest questionBankQueryRequest) {
        Page<QuestionBank> question_bankPage = questionBankService.listQuestionBankByPage(questionBankQueryRequest);

        return ResultUtils.success(question_bankPage);
    }



    /* 手动同步全表 */
    @PostMapping("/sync/all")
    public String syncAll() throws IOException {
        questionBankService.syncAll();
        return "sync all ok";
    }

}
