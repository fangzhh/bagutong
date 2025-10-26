package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.vo.QuestionBankQuestionVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

/**
 * 题库题目关联服务
 *
 * @author RobustH
 */
@Service
public interface QuestionBankQuestionService extends IService<QuestionBankQuestion> {

    /**
     * 校验数据
     *
     * @param question_bank_question
     * @param add 对创建的数据进行校验
     */
    void validquestionBankQuestion(QuestionBankQuestion question_bank_question, boolean add);

    /**
     * 获取查询条件
     *
     * @param question_bank_questionQueryRequest
     * @return
     */
    QueryWrapper<QuestionBankQuestion> getQueryWrapper(QuestionBankQuestionQueryRequest question_bank_questionQueryRequest);
    
    /**
     * 获取题库题目关联封装
     *
     * @param question_bank_question
     * @param request
     * @return
     */
    QuestionBankQuestionVO getquestionBankQuestionVO(QuestionBankQuestion question_bank_question, HttpServletRequest request);

    /**
     * 分页获取题库题目关联封装
     *
     * @param question_bank_questionPage
     * @param request
     * @return
     */
    Page<QuestionBankQuestionVO> getquestionBankQuestionVOPage(Page<QuestionBankQuestion> question_bank_questionPage, HttpServletRequest request);
}
