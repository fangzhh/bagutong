package com.ms.bagutong.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.mapper.UserQuestionCardMapper;
import com.ms.bagutong.model.entity.UserQuestionCard;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户刷题卡管理层
 *
 * @author RobustH
 */
@Component
public class UserQuestionCardManager extends ServiceImpl<UserQuestionCardMapper, UserQuestionCard> {

    /**
     * 检查用户是否将题库加入记忆规划
     * @param userId
     * @param questionBankIds
     * @return Map<QuestionBankId, HasInPlan>
     */
    public Map<Long, Boolean> getBankIdInMemoryPlanMap(Long userId, Set<Long> questionBankIds) {
        LambdaQueryWrapper<UserQuestionCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserQuestionCard::getUserId, userId)
               .in(UserQuestionCard::getQuestionBankId, questionBankIds)
               .groupBy(UserQuestionCard::getQuestionBankId); // 只需要知道有没有，不需要具体每一张卡
               // 实际上这里逻辑有点复杂，原逻辑是 check limit 1 for each bank.
               // 优化：一次查出所有相关的 (userId, bankId) 组合
        
        // 简化查询：查出该用户在这些题库下所有的卡片记录（去重 bankId）
        wrapper.select(UserQuestionCard::getQuestionBankId);
        List<UserQuestionCard> cards = this.list(wrapper);
        
        Set<Long> existingBankIds = cards.stream()
                .map(UserQuestionCard::getQuestionBankId)
                .collect(Collectors.toSet());
                
        return questionBankIds.stream()
                .collect(Collectors.toMap(id -> id, existingBankIds::contains));
    }
    
    /**
     * 检查单个题库是否在计划中 (保留原逻辑的精确 check 方式 if needed, but batch is better)
     */
    public boolean isBankInPlan(Long userId, Long questionBankId) {
        LambdaQueryWrapper<UserQuestionCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserQuestionCard::getUserId, userId)
               .eq(UserQuestionCard::getQuestionBankId, questionBankId)
               .last("LIMIT 1");
        return this.count(wrapper) > 0;
    }
}
