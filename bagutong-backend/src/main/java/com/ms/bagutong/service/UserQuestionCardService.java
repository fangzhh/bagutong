package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardAddRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardQueryRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardReviewRequest;
import com.ms.bagutong.model.dto.userQuestionCard.UserQuestionCardUpdateRequest;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.entity.UserQuestionCard;
import com.ms.bagutong.model.vo.QuestionBankCardProgressVO;
import com.ms.bagutong.model.vo.UserQuestionCardVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 用户题目卡片服务
 *
 * @author RobustH
 */
public interface UserQuestionCardService extends IService<UserQuestionCard> {

    /**
     * 校验数据
     *
     * @param userQuestionCard 卡片数据
     * @param add              是否为创建校验
     */
    void validUserQuestionCard(UserQuestionCard userQuestionCard, boolean add);

    /**
     * 获取查询条件
     *
     * @param userQuestionCardQueryRequest 查询请求
     * @return QueryWrapper
     */
    QueryWrapper<UserQuestionCard> getQueryWrapper(UserQuestionCardQueryRequest userQuestionCardQueryRequest);

    /**
     * 获取卡片封装
     *
     * @param userQuestionCard 卡片实体
     * @param request          HTTP请求
     * @return 卡片VO
     */
    UserQuestionCardVO getUserQuestionCardVO(UserQuestionCard userQuestionCard, HttpServletRequest request);

    /**
     * 分页获取卡片封装
     *
     * @param userQuestionCardPage 卡片分页
     * @param request              HTTP请求
     * @return 卡片VO分页
     */
    Page<UserQuestionCardVO> getUserQuestionCardVOPage(Page<UserQuestionCard> userQuestionCardPage, HttpServletRequest request);

    /**
     * 添加卡片
     *
     * @param userQuestionCardAddRequest 添加请求
     * @param loginUser                  当前登录用户
     * @return 新卡片ID
     */
    long addUserQuestionCard(UserQuestionCardAddRequest userQuestionCardAddRequest, User loginUser);

    /**
     * 删除卡片
     *
     * @param id        卡片ID
     * @param loginUser 当前登录用户
     * @return 是否成功
     */
    boolean deleteUserQuestionCard(long id, User loginUser);

    /**
     * 更新卡片
     *
     * @param userQuestionCardUpdateRequest 更新请求
     * @param loginUser                     当前登录用户
     * @return 是否成功
     */
    boolean updateUserQuestionCard(UserQuestionCardUpdateRequest userQuestionCardUpdateRequest, User loginUser);

    /**
     * 复习卡片（FSRS算法评分后更新）
     *
     * @param userQuestionCardReviewRequest 复习请求
     * @param loginUser                     当前登录用户
     * @return 是否成功
     */
    boolean reviewUserQuestionCard(UserQuestionCardReviewRequest userQuestionCardReviewRequest, User loginUser);

    /**
     * 获取用户待复习的卡片列表
     *
     * @param userId     用户ID
     * @param questionBankId 题库ID（可选）
     * @param limit      数量限制
     * @return 待复习卡片列表
     */
    List<UserQuestionCard> getDueCards(Long userId, Long questionBankId, int limit);

    /**
     * 获取用户的新卡片列表
     *
     * @param userId     用户ID
     * @param questionBankId 题库ID（可选）
     * @param limit      数量限制
     * @return 新卡片列表
     */
    List<UserQuestionCard> getNewCards(Long userId, Long questionBankId, int limit);

    /**
     * 批量添加卡片（将题库中的题目添加为用户卡片）
     *
     * @param questionIds 题目ID列表
     * @param questionBankId  题库ID
     * @param loginUser   当前登录用户
     * @return 成功添加的数量
     */
    int batchAddUserQuestionCards(List<Long> questionIds, Long questionBankId, User loginUser);

    /**
     * 根据题库ID批量添加卡片（将整个题库的所有题目添加为用户卡片）
     *
     * @param questionBankId 题库ID
     * @param loginUser      当前登录用户
     * @return 成功添加的数量
     */
    int addUserQuestionCardsByBank(Long questionBankId, User loginUser);

    /**
     * 获取用户已建卡片的题库列表及进度
     *
     * @param userId 用户ID
     * @return 题库进度列表
     */
    List<QuestionBankCardProgressVO> getQuestionBankCardProgress(Long userId);

    /**
     * 获取当天待学习的卡片
     * 优先级：复习卡片 > 学习卡片 > 新卡片
     * 数量根据用户全局设置决定
     *
     * @param userId         用户ID
     * @param questionBankId 题库ID（可选，为null表示所有题库）
     * @return 待学习卡片列表
     */
    List<UserQuestionCard> getTodayDueCards(Long userId, Long questionBankId);

    /**
     * 根据题库ID删除该题库下的所有记忆规划（用户卡片）
     *
     * @param questionBankId 题库ID
     * @param loginUser      当前登录用户
     * @return 删除的卡片数量
     */
    int deleteUserQuestionCardsByBank(Long questionBankId, User loginUser);
}
