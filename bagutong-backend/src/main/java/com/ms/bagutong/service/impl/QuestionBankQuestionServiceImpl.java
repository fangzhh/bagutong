package com.ms.bagutong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.mapper.QuestionBankMapper;
import com.ms.bagutong.mapper.QuestionBankQuestionMapper;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.vo.QuestionBankQuestionVO;
import com.ms.bagutong.service.QuestionBankQuestionService;
import com.ms.bagutong.service.QuestionBankService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public class QuestionBankQuestionServiceImpl extends ServiceImpl<QuestionBankQuestionMapper, QuestionBankQuestion> implements QuestionBankQuestionService {
    @Override
    public void validquestionBankQuestion(QuestionBankQuestion question_bank_question, boolean add) {

    }

    @Override
    public QueryWrapper<QuestionBankQuestion> getQueryWrapper(QuestionBankQuestionQueryRequest question_bank_questionQueryRequest) {
        QueryWrapper<QuestionBankQuestion> queryWrapper = new QueryWrapper<QuestionBankQuestion>();
        queryWrapper.eq("question_bank_id", question_bank_questionQueryRequest.getQuestionBankId());
        return queryWrapper;
    }

    @Override
    public QuestionBankQuestionVO getquestionBankQuestionVO(QuestionBankQuestion question_bank_question, HttpServletRequest request) {
        return null;
    }

    @Override
    public Page<QuestionBankQuestionVO> getquestionBankQuestionVOPage(Page<QuestionBankQuestion> question_bank_questionPage, HttpServletRequest request) {
        return null;
    }
}
