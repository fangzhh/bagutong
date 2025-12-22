package com.ms.bagutong.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.constant.CommonConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.mapper.UserQuestionCardMapper;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardAddRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardQueryRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardReviewRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardUpdateRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserQuestionCard;
import com.ms.bagutong.model.vo.QuestionBankCardProgressVO;
import com.ms.bagutong.model.vo.QuestionVO;
import com.ms.bagutong.model.vo.UserQuestionCardVO;
import com.ms.bagutong.service.QuestionBankQuestionService;
import com.ms.bagutong.service.QuestionBankService;
import com.ms.bagutong.service.QuestionService;
import com.ms.bagutong.service.UserLearningSettingsService;
import com.ms.bagutong.service.UserQuestionCardService;
import com.ms.bagutong.utils.SqlUtils;
import io.github.openspacedrepetition.Card;
import io.github.openspacedrepetition.CardAndReviewLog;
import io.github.openspacedrepetition.Scheduler;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户题目卡片服务实现
 *
 * @author RobustH
 */
@Service
@Slf4j
public class UserQuestionCardServiceImpl extends ServiceImpl<UserQuestionCardMapper, UserQuestionCard> implements UserQuestionCardService {

    @Resource
    private QuestionService questionService;

    @Resource
    private QuestionBankQuestionService questionBankQuestionService;

    @Resource
    private QuestionBankService questionBankService;

    @Resource
    private UserLearningSettingsService userLearningSettingsService;

    /**
     * 默认FSRS卡片JSON
     */
    private static final String DEFAULT_FSRS_CARD_JSON = "{\"stability\":0,\"difficulty\":0,\"elapsedDays\":0,\"scheduledDays\":0,\"reps\":0,\"lapses\":0,\"state\":0,\"lastReview\":null}";

    @Override
    public void validUserQuestionCard(UserQuestionCard userQuestionCard, boolean add) {
        ThrowUtils.throwIf(userQuestionCard == null, ErrorCode.PARAMS_ERROR);

        Long questionId = userQuestionCard.getQuestionId();
        Long questionBankId = userQuestionCard.getQuestionBankId();
        String fsrsCardJson = userQuestionCard.getFsrsCardJson();

        // 创建时必填字段校验
        if (add) {
            ThrowUtils.throwIf(questionId == null || questionId <= 0, ErrorCode.PARAMS_ERROR, "题目ID不能为空");
            ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");
            ThrowUtils.throwIf(StringUtils.isBlank(fsrsCardJson), ErrorCode.PARAMS_ERROR, "FSRS数据不能为空");
        }

        // 修改时校验
        if (StringUtils.isNotBlank(fsrsCardJson)) {
            ThrowUtils.throwIf(fsrsCardJson.length() > 2000, ErrorCode.PARAMS_ERROR, "FSRS数据过长");
        }
    }

    @Override
    public QueryWrapper<UserQuestionCard> getQueryWrapper(UserQuestionCardQueryRequest userQuestionCardQueryRequest) {
        QueryWrapper<UserQuestionCard> queryWrapper = new QueryWrapper<>();
        if (userQuestionCardQueryRequest == null) {
            return queryWrapper;
        }

        Long id = userQuestionCardQueryRequest.getId();
        Long userId = userQuestionCardQueryRequest.getUserId();
        Long questionId = userQuestionCardQueryRequest.getQuestionId();
        Long questionBankId = userQuestionCardQueryRequest.getQuestionBankId();
        Integer cardType = userQuestionCardQueryRequest.getCardType();
        Integer queueStatus = userQuestionCardQueryRequest.getQueueStatus();
        Integer dueDateLe = userQuestionCardQueryRequest.getDueDateLe();
        Integer flags = userQuestionCardQueryRequest.getFlags();
        String sortField = userQuestionCardQueryRequest.getSortField();
        String sortOrder = userQuestionCardQueryRequest.getSortOrder();

        // 精确查询
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "user_id", userId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(questionId), "question_id", questionId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(questionBankId), "question_bank_id", questionBankId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(cardType), "card_type", cardType);
        queryWrapper.eq(ObjectUtils.isNotEmpty(queueStatus), "queue_status", queueStatus);
        queryWrapper.eq(ObjectUtils.isNotEmpty(flags), "flags", flags);

        // 范围查询
        queryWrapper.le(ObjectUtils.isNotEmpty(dueDateLe), "due_date", dueDateLe);

        // 排序规则
        if (SqlUtils.validSortField(sortField)) {
            boolean isAsc = sortOrder.equals(CommonConstant.SORT_ORDER_ASC);
            queryWrapper.orderBy(true, isAsc, sortField);
        } else {
            // 默认按到期时间升序
            queryWrapper.orderByAsc("due_date");
        }

        return queryWrapper;
    }

    @Override
    public UserQuestionCardVO getUserQuestionCardVO(UserQuestionCard userQuestionCard, HttpServletRequest request) {
        UserQuestionCardVO userQuestionCardVO = UserQuestionCardVO.objToVo(userQuestionCard);

        // 关联查询题目信息
        Long questionId = userQuestionCard.getQuestionId();
        if (questionId != null && questionId > 0) {
            Question question = questionService.getById(questionId);
            if (question != null) {
                BeanUtil.copyProperties(question, userQuestionCardVO);
                userQuestionCardVO.setCardId(userQuestionCard.getId());
                userQuestionCardVO.setTagList(JSONUtil.toList(question.getTags(), String.class));
            }
        }

        return userQuestionCardVO;
    }

    @Override
    public Page<UserQuestionCardVO> getUserQuestionCardVOPage(Page<UserQuestionCard> userQuestionCardPage, HttpServletRequest request) {
        List<UserQuestionCard> userQuestionCardList = userQuestionCardPage.getRecords();
        Page<UserQuestionCardVO> userQuestionCardVOPage = new Page<>(
                userQuestionCardPage.getCurrent(),
                userQuestionCardPage.getSize(),
                userQuestionCardPage.getTotal()
        );

        if (CollUtil.isEmpty(userQuestionCardList)) {
            return userQuestionCardVOPage;
        }

        // 批量获取题目信息
        Set<Long> questionIdSet = userQuestionCardList.stream()
                .map(UserQuestionCard::getQuestionId)
                .collect(Collectors.toSet());
        Map<Long, Question> questionMap = questionService.listByIds(questionIdSet).stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 转换为VO
        List<UserQuestionCardVO> userQuestionCardVOList = userQuestionCardList.stream().map(card -> {
            UserQuestionCardVO vo = UserQuestionCardVO.objToVo(card);
            Question question = questionMap.get(card.getQuestionId());
            if (question != null) {
                BeanUtil.copyProperties(question, vo);
            }
            return vo;
        }).collect(Collectors.toList());

        userQuestionCardVOPage.setRecords(userQuestionCardVOList);
        return userQuestionCardVOPage;
    }

    @Override
    public long addUserQuestionCard(UserQuestionCardAddRequest userQuestionCardAddRequest, User loginUser) {
        ThrowUtils.throwIf(userQuestionCardAddRequest == null, ErrorCode.PARAMS_ERROR);

        UserQuestionCard userQuestionCard = new UserQuestionCard();
        BeanUtils.copyProperties(userQuestionCardAddRequest, userQuestionCard);

        // 设置默认值
        userQuestionCard.setUserId(loginUser.getId());
        userQuestionCard.setCardType(0); // 新题
        userQuestionCard.setQueueStatus(0); // 新题队列
        userQuestionCard.setFlags(0);
        userQuestionCard.setDueDate(Instant.now());
        userQuestionCard.setFsrsCardJson(Card.builder().build().toJson());

        long currentTime = System.currentTimeMillis();
        userQuestionCard.setCreatedAt(currentTime);
        userQuestionCard.setUpdatedAt(currentTime);

        // 校验数据
        validUserQuestionCard(userQuestionCard, true);

        // 检查是否已存在
        LambdaQueryWrapper<UserQuestionCard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserQuestionCard::getUserId, loginUser.getId())
                .eq(UserQuestionCard::getQuestionId, userQuestionCardAddRequest.getQuestionId());
        long count = count(queryWrapper);
        ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "该题目卡片已存在");

        // 写入数据库
        boolean result = save(userQuestionCard);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return userQuestionCard.getId();
    }

    @Override
    public boolean deleteUserQuestionCard(long id, User loginUser) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        // 判断是否存在
        UserQuestionCard oldCard = getById(id);
        ThrowUtils.throwIf(oldCard == null, ErrorCode.NOT_FOUND_ERROR);

        // 仅本人可删除
        if (!oldCard.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        // 操作数据库
        boolean result = removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }

    @Override
    public boolean updateUserQuestionCard(UserQuestionCardUpdateRequest userQuestionCardUpdateRequest, User loginUser) {
        if (userQuestionCardUpdateRequest == null || userQuestionCardUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        // 判断是否存在
        long id = userQuestionCardUpdateRequest.getId();
        UserQuestionCard oldCard = getById(id);
        ThrowUtils.throwIf(oldCard == null, ErrorCode.NOT_FOUND_ERROR);

        // 仅本人可更新
        if (!oldCard.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        // DTO 转实体
        UserQuestionCard userQuestionCard = new UserQuestionCard();
        BeanUtils.copyProperties(userQuestionCardUpdateRequest, userQuestionCard);
        userQuestionCard.setUpdatedAt(System.currentTimeMillis());

        // 数据校验
        validUserQuestionCard(userQuestionCard, false);

        // 操作数据库
        boolean result = updateById(userQuestionCard);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }

    @Override
    public boolean reviewUserQuestionCard(UserQuestionCardReviewRequest userQuestionCardReviewRequest, User loginUser) {
        if (userQuestionCardReviewRequest == null || userQuestionCardReviewRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        // 判断是否存在
        long id = userQuestionCardReviewRequest.getId();
        UserQuestionCard oldCard = getById(id);
        ThrowUtils.throwIf(oldCard == null, ErrorCode.NOT_FOUND_ERROR);

        // 仅本人可复习
        if (!oldCard.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 获取/生成 调度器 默认
        Scheduler scheduler = Scheduler.builder().maximumInterval(7).build();
        // 查询相关卡片信息
        UserQuestionCard questionCard = getById(userQuestionCardReviewRequest.getId());
        Card card = Card.fromJson(questionCard.getFsrsCardJson());

        // 评分
        CardAndReviewLog cardAndReviewLog = scheduler.reviewCard(card, userQuestionCardReviewRequest.getRating());

        // 更新卡片数据
        UserQuestionCard userQuestionCard = new UserQuestionCard();
        // 将卡片状态从新题转化为学习
        if (questionCard.getCardType().equals(0) && questionCard.getQueueStatus().equals(0)) {
            userQuestionCard.setCardType(1);
            userQuestionCard.setQueueStatus(1);
        }
        if (cardAndReviewLog.card().getStep() != null) {
            userQuestionCard.setCardType(cardAndReviewLog.card().getStep());
            userQuestionCard.setQueueStatus(cardAndReviewLog.card().getStep());
        }
        // 设置相关统计字段
        userQuestionCard.setReviewCount(questionCard.getReviewCount() + 1);
        if (userQuestionCardReviewRequest.getRating().equals(0)) {
            userQuestionCard.setLapseCount(questionCard.getLapseCount() + 1);
        }
        userQuestionCard.setId(id);
        userQuestionCard.setFsrsCardJson(cardAndReviewLog.card().toJson());
        userQuestionCard.setDueDate(cardAndReviewLog.card().getDue());
        userQuestionCard.setUpdatedAt(System.currentTimeMillis());

        // 操作数据库
        boolean result = updateById(userQuestionCard);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return true;
    }

    @Override
    public List<UserQuestionCard> getDueCards(Long userId, Long questionBankId, int limit) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR);

        // 获取当前时间戳（天数）
        int currentDueDate = (int) (System.currentTimeMillis() / 1000 / 86400);

        LambdaQueryWrapper<UserQuestionCard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserQuestionCard::getUserId, userId)
                .in(UserQuestionCard::getQueueStatus, 1, 2) // 学习队列或复习队列
                .le(UserQuestionCard::getDueDate, currentDueDate)
                .orderByAsc(UserQuestionCard::getDueDate)
                .last("LIMIT " + limit);

        if (questionBankId != null && questionBankId > 0) {
            queryWrapper.eq(UserQuestionCard::getQuestionBankId, questionBankId);
        }

        return list(queryWrapper);
    }

    @Override
    public List<UserQuestionCard> getNewCards(Long userId, Long questionBankId, int limit) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR);

        LambdaQueryWrapper<UserQuestionCard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserQuestionCard::getUserId, userId)
                .eq(UserQuestionCard::getQueueStatus, 0) // 新题队列
                .orderByAsc(UserQuestionCard::getCreatedAt)
                .last("LIMIT " + limit);

        if (questionBankId != null && questionBankId > 0) {
            queryWrapper.eq(UserQuestionCard::getQuestionBankId, questionBankId);
        }

        return list(queryWrapper);
    }

    @Override
    public int batchAddUserQuestionCards(List<Long> questionIds, Long questionBankId, User loginUser) {
        ThrowUtils.throwIf(CollUtil.isEmpty(questionIds), ErrorCode.PARAMS_ERROR, "题目ID列表不能为空");
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");

        // 查询已存在的卡片
        LambdaQueryWrapper<UserQuestionCard> existQuery = new LambdaQueryWrapper<>();
        existQuery.eq(UserQuestionCard::getUserId, loginUser.getId())
                .in(UserQuestionCard::getQuestionId, questionIds);
        Set<Long> existQuestionIds = list(existQuery).stream()
                .map(UserQuestionCard::getQuestionId)
                .collect(Collectors.toSet());

        // 过滤掉已存在的题目
        List<Long> newQuestionIds = questionIds.stream()
                .filter(qid -> !existQuestionIds.contains(qid))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(newQuestionIds)) {
            return 0;
        }

        long currentTime = System.currentTimeMillis();
        List<UserQuestionCard> cardsToAdd = new ArrayList<>();

        for (Long questionId : newQuestionIds) {
            UserQuestionCard card = new UserQuestionCard();
            card.setUserId(loginUser.getId());
            card.setQuestionId(questionId);
            card.setQuestionBankId(questionBankId);
            card.setDueDate(Instant.now());
            card.setFsrsCardJson(Card.builder().build().toJson());
            card.setCreatedAt(currentTime);
            card.setUpdatedAt(currentTime);
            card.setUsn(0);
            card.setFlags(0);
            cardsToAdd.add(card);
        }

        boolean result = saveBatch(cardsToAdd);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);

        return cardsToAdd.size();
    }

    @Override
    public int addUserQuestionCardsByBank(Long questionBankId, User loginUser) {
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        LambdaQueryWrapper<QuestionBankQuestion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QuestionBankQuestion::getQuestionBankId, questionBankId);
        List<QuestionBankQuestion> questionBankQuestions = questionBankQuestionService.list(queryWrapper);

        if (CollUtil.isEmpty(questionBankQuestions)) {
            return 0;
        }

        List<Long> questionIds = questionBankQuestions.stream()
                .map(QuestionBankQuestion::getQuestionId)
                .collect(Collectors.toList());

        return batchAddUserQuestionCards(questionIds, questionBankId, loginUser);
    }

    @Override
    public List<QuestionBankCardProgressVO> getQuestionBankCardProgress(Long userId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        LambdaQueryWrapper<UserQuestionCard> cardQuery = new LambdaQueryWrapper<>();
        cardQuery.eq(UserQuestionCard::getUserId, userId)
                .select(UserQuestionCard::getQuestionBankId);
        List<UserQuestionCard> userCards = list(cardQuery);

        if (CollUtil.isEmpty(userCards)) {
            return new ArrayList<>();
        }

        Set<Long> questionBankIds = userCards.stream()
                .map(UserQuestionCard::getQuestionBankId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(questionBankIds)) {
            return new ArrayList<>();
        }

        Map<Long, QuestionBank> questionBankMap = questionBankService.listByIds(questionBankIds).stream()
                .collect(Collectors.toMap(QuestionBank::getId, bank -> bank));

        List<QuestionBankCardProgressVO> result = new ArrayList<>();

        for (Long questionBankId : questionBankIds) {
            QuestionBank questionBank = questionBankMap.get(questionBankId);
            if (questionBank == null) {
                continue;
            }

            LambdaQueryWrapper<QuestionBankQuestion> bankQuestionQuery = new LambdaQueryWrapper<>();
            bankQuestionQuery.eq(QuestionBankQuestion::getQuestionBankId, questionBankId);
            long totalQuestions = questionBankQuestionService.count(bankQuestionQuery);

            LambdaQueryWrapper<UserQuestionCard> userCardQuery = new LambdaQueryWrapper<>();
            userCardQuery.eq(UserQuestionCard::getUserId, userId)
                    .eq(UserQuestionCard::getQuestionBankId, questionBankId);
            long totalCards = count(userCardQuery);

            userCardQuery.eq(UserQuestionCard::getQueueStatus, 0);
            long newCards = count(userCardQuery);

            long learnedCards = totalCards - newCards;

            double progressPercentage = 0.0;
            if (totalQuestions > 0) {
                progressPercentage = (double) learnedCards / totalQuestions * 100;
                progressPercentage = Math.round(progressPercentage * 100.0) / 100.0;
            }

            QuestionBankCardProgressVO progressVO = new QuestionBankCardProgressVO();
            progressVO.setQuestionBankId(questionBankId);
            progressVO.setTitle(questionBank.getTitle());
            progressVO.setDescription(questionBank.getDescription());
            progressVO.setPicture(questionBank.getPicture());
            progressVO.setTotalQuestions(totalQuestions);
            progressVO.setTotalCards(totalCards);
            progressVO.setNewCards(newCards);
            progressVO.setLearnedCards(learnedCards);
            progressVO.setProgressPercentage(progressPercentage);

            result.add(progressVO);
        }

        return result;
    }

    @Override
    public List<UserQuestionCard> getTodayDueCards(Long userId, Long questionBankId) {
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        Instant endOfToday = LocalDate.now(ZoneId.systemDefault())
                .atTime(23, 59, 59)
                .atZone(ZoneId.systemDefault())
                .toInstant();

        com.ms.bagutong.model.entity.UserLearningSettings globalSettings = userLearningSettingsService.getGlobalSettings(userId);

        int dailyLearningLimit = 50;

        if (globalSettings != null && globalSettings.getDailyLearningLimit() != null) {
            dailyLearningLimit = globalSettings.getDailyLearningLimit();
        }

        List<UserQuestionCard> result = new ArrayList<>();
        int remainingSlots = dailyLearningLimit;

        LambdaQueryWrapper<UserQuestionCard> reviewQuery = new LambdaQueryWrapper<>();
        reviewQuery.eq(UserQuestionCard::getUserId, userId)
                .eq(UserQuestionCard::getQueueStatus, 2)
                .le(UserQuestionCard::getDueDate, endOfToday)
                .orderByAsc(UserQuestionCard::getDueDate);

        if (questionBankId != null && questionBankId > 0) {
            reviewQuery.eq(UserQuestionCard::getQuestionBankId, questionBankId);
        }

        List<UserQuestionCard> reviewCards = list(reviewQuery);
        int reviewCount = Math.min(reviewCards.size(), remainingSlots);
        if (reviewCount > 0) {
            result.addAll(reviewCards.subList(0, reviewCount));
            remainingSlots -= reviewCount;
        }

        if (remainingSlots > 0) {
            LambdaQueryWrapper<UserQuestionCard> learningQuery = new LambdaQueryWrapper<>();
            learningQuery.eq(UserQuestionCard::getUserId, userId)
                    .eq(UserQuestionCard::getQueueStatus, 1)
                    .le(UserQuestionCard::getDueDate, endOfToday)
                    .orderByAsc(UserQuestionCard::getDueDate);

            if (questionBankId != null && questionBankId > 0) {
                learningQuery.eq(UserQuestionCard::getQuestionBankId, questionBankId);
            }

            List<UserQuestionCard> learningCards = list(learningQuery);
            int learningCount = Math.min(learningCards.size(), remainingSlots);
            if (learningCount > 0) {
                result.addAll(learningCards.subList(0, learningCount));
                remainingSlots -= learningCount;
            }
        }

        if (remainingSlots > 0) {
            LambdaQueryWrapper<UserQuestionCard> newQuery = new LambdaQueryWrapper<>();
            newQuery.eq(UserQuestionCard::getUserId, userId)
                    .eq(UserQuestionCard::getQueueStatus, 0)
                    .orderByAsc(UserQuestionCard::getCreatedAt);

            if (questionBankId != null && questionBankId > 0) {
                newQuery.eq(UserQuestionCard::getQuestionBankId, questionBankId);
            }

            List<UserQuestionCard> newCards = list(newQuery);
            int newCount = Math.min(newCards.size(), remainingSlots);
            if (newCount > 0) {
                result.addAll(newCards.subList(0, newCount));
            }
        }

        return result;
    }

    @Override
    public int deleteUserQuestionCardsByBank(Long questionBankId, User loginUser) {
        ThrowUtils.throwIf(questionBankId == null || questionBankId <= 0, ErrorCode.PARAMS_ERROR, "题库ID不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        LambdaQueryWrapper<UserQuestionCard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserQuestionCard::getUserId, loginUser.getId())
                .eq(UserQuestionCard::getQuestionBankId, questionBankId);

        int count = (int) count(queryWrapper);
        if (count > 0) {
            boolean result = remove(queryWrapper);
            ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "删除失败");
        }

        return count;
    }
}
