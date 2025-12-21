package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.DeleteRequest;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardAddRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardBatchAddByBankRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardQueryRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardReviewRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardUpdateRequest;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserQuestionCard;
import com.ms.bagutong.model.vo.QuestionBankCardProgressVO;
import com.ms.bagutong.model.vo.UserQuestionCardVO;
import com.ms.bagutong.service.UserQuestionCardService;
import com.ms.bagutong.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户题目卡片接口（FSRS算法）
 *
 * @author RobustH
 */
@Tag(name = "用户题目卡片管理", description = "用户题目卡片的增删改查及复习相关接口（FSRS算法）")
@RestController
@RequestMapping("/userQuestionCard")
@Slf4j
public class UserQuestionCardController {

    @Resource
    private UserQuestionCardService userQuestionCardService;

    @Resource
    private UserService userService;

    // region 增删改查

    @Operation(summary = "创建卡片", description = "用户创建新的题目卡片")
    @PostMapping("/add")
    public BaseResponse<Long> addUserQuestionCard(
            @Parameter(description = "卡片创建请求参数", required = true) @RequestBody UserQuestionCardAddRequest userQuestionCardAddRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long newCardId = userQuestionCardService.addUserQuestionCard(userQuestionCardAddRequest, loginUser);
        return ResultUtils.success(newCardId);
    }

    @Operation(summary = "删除卡片", description = "根据卡片ID删除卡片，仅本人可删除")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUserQuestionCard(
            @Parameter(description = "删除请求参数，包含要删除的卡片ID", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = userQuestionCardService.deleteUserQuestionCard(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "更新卡片", description = "更新卡片信息")
    @PostMapping("/update")
    public BaseResponse<Boolean> updateUserQuestionCard(
            @Parameter(description = "卡片更新请求参数", required = true) @RequestBody UserQuestionCardUpdateRequest userQuestionCardUpdateRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = userQuestionCardService.updateUserQuestionCard(userQuestionCardUpdateRequest, loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "根据ID获取卡片", description = "根据卡片ID获取卡片详细信息")
    @GetMapping("/get/vo")
    public BaseResponse<UserQuestionCardVO> getUserQuestionCardVOById(
            @Parameter(description = "卡片ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);

        // 查询数据库
        UserQuestionCard userQuestionCard = userQuestionCardService.getById(id);
        ThrowUtils.throwIf(userQuestionCard == null, ErrorCode.NOT_FOUND_ERROR);

        // 仅本人可查看
        if (!userQuestionCard.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        // 获取封装类
        return ResultUtils.success(userQuestionCardService.getUserQuestionCardVO(userQuestionCard, request));
    }

    @Operation(summary = "分页获取我的卡片列表", description = "分页查询当前登录用户的卡片列表")
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<UserQuestionCardVO>> listMyUserQuestionCardVOByPage(
            @Parameter(description = "卡片查询请求参数", required = true) @RequestBody UserQuestionCardQueryRequest userQuestionCardQueryRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(userQuestionCardQueryRequest == null, ErrorCode.PARAMS_ERROR);

        User loginUser = userService.getLoginUser(request);
        userQuestionCardQueryRequest.setUserId(loginUser.getId());

        long current = userQuestionCardQueryRequest.getCurrent();
        long size = userQuestionCardQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 50, ErrorCode.PARAMS_ERROR);

        // 查询数据库
        Page<UserQuestionCard> userQuestionCardPage = userQuestionCardService.page(
                new Page<>(current, size),
                userQuestionCardService.getQueryWrapper(userQuestionCardQueryRequest));

        // 获取封装类
        return ResultUtils.success(userQuestionCardService.getUserQuestionCardVOPage(userQuestionCardPage, request));
    }

    // endregion

    // region FSRS复习相关

    @Operation(summary = "复习卡片", description = "提交卡片复习结果（FSRS算法评分）")
    @PostMapping("/review")
    public BaseResponse<Boolean> reviewUserQuestionCard(
            @Parameter(description = "复习请求参数", required = true) @RequestBody UserQuestionCardReviewRequest userQuestionCardReviewRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = userQuestionCardService.reviewUserQuestionCard(userQuestionCardReviewRequest, loginUser);
        return ResultUtils.success(result);
    }

    @Operation(summary = "获取待复习卡片", description = "获取用户待复习的卡片列表")
    @GetMapping("/due")
    public BaseResponse<List<UserQuestionCardVO>> getDueCards(
            @Parameter(description = "题库ID（可选）") @RequestParam(required = false) Long questionBankId,
            @Parameter(description = "数量限制", example = "20") @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest request) {
        ThrowUtils.throwIf(limit <= 0 || limit > 100, ErrorCode.PARAMS_ERROR, "数量限制应在1-100之间");

        User loginUser = userService.getLoginUser(request);
        List<UserQuestionCard> dueCards = userQuestionCardService.getDueCards(loginUser.getId(), questionBankId, limit);

        List<UserQuestionCardVO> voList = dueCards.stream()
                .map(card -> userQuestionCardService.getUserQuestionCardVO(card, request))
                .collect(Collectors.toList());

        return ResultUtils.success(voList);
    }

    @Operation(summary = "获取新卡片", description = "获取用户的新卡片列表")
    @GetMapping("/new")
    public BaseResponse<List<UserQuestionCardVO>> getNewCards(
            @Parameter(description = "题库ID（可选）") @RequestParam(required = false) Long questionBankId,
            @Parameter(description = "数量限制", example = "10") @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        ThrowUtils.throwIf(limit <= 0 || limit > 100, ErrorCode.PARAMS_ERROR, "数量限制应在1-100之间");

        User loginUser = userService.getLoginUser(request);
        List<UserQuestionCard> newCards = userQuestionCardService.getNewCards(loginUser.getId(), questionBankId, limit);

        List<UserQuestionCardVO> voList = newCards.stream()
                .map(card -> userQuestionCardService.getUserQuestionCardVO(card, request))
                .collect(Collectors.toList());

        return ResultUtils.success(voList);
    }

    @Operation(summary = "批量添加卡片", description = "将题目批量添加为用户卡片")
    @PostMapping("/batch/add")
    public BaseResponse<Integer> batchAddUserQuestionCards(
            @Parameter(description = "题目ID列表", required = true) @RequestBody List<Long> questionIds,
            @Parameter(description = "题库ID", required = true) @RequestParam Long questionBankId,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        int count = userQuestionCardService.batchAddUserQuestionCards(questionIds, questionBankId, loginUser);
        return ResultUtils.success(count);
    }

    @Operation(summary = "根据题库添加卡片", description = "将整个题库的所有题目添加为用户卡片")
    @PostMapping("/add/by-bank")
    public BaseResponse<Integer> addUserQuestionCardsByBank(
            @Parameter(description = "题库添加请求参数", required = true) @RequestBody UserQuestionCardBatchAddByBankRequest request,
            HttpServletRequest httpRequest) {
        ThrowUtils.throwIf(request == null || request.getQuestionBankId() == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(httpRequest);
        int count = userQuestionCardService.addUserQuestionCardsByBank(request.getQuestionBankId(), loginUser);
        return ResultUtils.success(count);
    }

    @Operation(summary = "获取已建卡片的题库列表", description = "获取用户已建卡片的题库列表及学习进度")
    @GetMapping("/question-banks/progress")
    public BaseResponse<List<QuestionBankCardProgressVO>> getQuestionBankCardProgress(
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<QuestionBankCardProgressVO> progressList = userQuestionCardService.getQuestionBankCardProgress(loginUser.getId());
        return ResultUtils.success(progressList);
    }

    @Operation(summary = "获取当天待学习卡片", description = "获取当天待学习的卡片，按优先级排序：复习卡片 > 学习卡片 > 新卡片，数量根据用户全局设置")
    @GetMapping("/today")
    public BaseResponse<List<UserQuestionCardVO>> getTodayDueCards(
            @Parameter(description = "题库ID（可选）") @RequestParam(required = false) Long questionBankId,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        List<UserQuestionCard> dueCards = userQuestionCardService.getTodayDueCards(loginUser.getId(), questionBankId);

        List<UserQuestionCardVO> voList = dueCards.stream()
                .map(card -> userQuestionCardService.getUserQuestionCardVO(card, request))
                .collect(Collectors.toList());

        return ResultUtils.success(voList);
    }

    @Operation(summary = "获取学习统计", description = "获取用户的学习统计信息")
    @GetMapping("/stats")
    public BaseResponse<UserQuestionCardStatsVO> getStats(
            @Parameter(description = "题库ID（可选）") @RequestParam(required = false) Long questionBankId,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);

        UserQuestionCardQueryRequest queryRequest = new UserQuestionCardQueryRequest();
        queryRequest.setUserId(loginUser.getId());
        if (questionBankId != null && questionBankId > 0) {
            queryRequest.setQuestionBankId(questionBankId);
        }

        // 统计各类型卡片数量
        long totalCards = userQuestionCardService.count(userQuestionCardService.getQueryWrapper(queryRequest));

        queryRequest.setQueueStatus(0);
        long newCards = userQuestionCardService.count(userQuestionCardService.getQueryWrapper(queryRequest));

        queryRequest.setQueueStatus(1);
        long learningCards = userQuestionCardService.count(userQuestionCardService.getQueryWrapper(queryRequest));

        queryRequest.setQueueStatus(2);
        long reviewCards = userQuestionCardService.count(userQuestionCardService.getQueryWrapper(queryRequest));

        // 获取今日到期的卡片数量
        int currentDueDate = (int) (System.currentTimeMillis() / 1000 / 86400);
        queryRequest.setQueueStatus(null);
        queryRequest.setDueDateLe(currentDueDate);
        long dueCards = userQuestionCardService.count(userQuestionCardService.getQueryWrapper(queryRequest));

        UserQuestionCardStatsVO statsVO = new UserQuestionCardStatsVO();
        statsVO.setTotalCards(totalCards);
        statsVO.setNewCards(newCards);
        statsVO.setLearningCards(learningCards);
        statsVO.setReviewCards(reviewCards);
        statsVO.setDueCards(dueCards);

        return ResultUtils.success(statsVO);
    }

    @Operation(summary = "根据题库ID删除记忆规划", description = "删除指定题库下的所有用户记忆卡片")
    @PostMapping("/delete/by-bank")
    public BaseResponse<Integer> deleteUserQuestionCardsByBank(
            @Parameter(description = "题库ID", required = true) @RequestParam Long questionBankId,
            HttpServletRequest request) {
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");
        User loginUser = userService.getLoginUser(request);
        int count = userQuestionCardService.deleteUserQuestionCardsByBank(questionBankId, loginUser);
        return ResultUtils.success(count);
    }

    // endregion

    /**
     * 用户卡片统计VO（内部类）
     */
    @lombok.Data
    public static class UserQuestionCardStatsVO {
        private Long totalCards;
        private Long newCards;
        private Long learningCards;
        private Long reviewCards;
        private Long dueCards;
    }
}
