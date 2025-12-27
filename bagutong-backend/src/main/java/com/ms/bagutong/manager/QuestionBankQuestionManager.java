package com.ms.bagutong.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.mapper.QuestionBankQuestionMapper;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 题库题目关联管理层
 * 封装 QuestionBankQuestion 的 MyBatis-Plus 操作
 *
 * @author RobustH
 */
@Component
public class QuestionBankQuestionManager extends ServiceImpl<QuestionBankQuestionMapper, QuestionBankQuestion> {

    /**
     * 根据题库ID获取题目ID列表
     * @param questionBankId
     * @return
     */
    public List<Long> getQuestionIdsByBankId(Long questionBankId) {
        LambdaQueryWrapper<QuestionBankQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuestionBankQuestion::getQuestionBankId, questionBankId);
        wrapper.select(QuestionBankQuestion::getQuestionId);
        List<QuestionBankQuestion> list = this.list(wrapper);
        return list.stream().map(QuestionBankQuestion::getQuestionId).collect(Collectors.toList());
    }
    
    /**
     * 统计题库下的题目数量
     * @param questionBankId
     * @return
     */
    public long countQuestionByBankId(Long questionBankId) {
        LambdaQueryWrapper<QuestionBankQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuestionBankQuestion::getQuestionBankId, questionBankId);
        return this.count(wrapper);
    }
}
