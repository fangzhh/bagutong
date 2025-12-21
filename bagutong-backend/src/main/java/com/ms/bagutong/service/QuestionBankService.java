package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.questionBank.QuestionBankAddRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankEditRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankQueryRequest;
import com.ms.bagutong.model.dto.questionBank.QuestionBankUpdateRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionBankVO;
import jakarta.servlet.http.HttpServletRequest;


/**
 * 题库服务
 *
 * @author RobustH
 */
public interface QuestionBankService extends IService<QuestionBank> {

    /**
     * 校验数据
     *
     * @param question_bank
     * @param add 对创建的数据进行校验
     */
    void validQuestionBank(QuestionBank question_bank, boolean add);

    /**
     * 获取查询条件
     *
     * @param question_bankQueryRequest
     * @return
     */
    QueryWrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest question_bankQueryRequest);

    /**
     * 获取题库封装
     *
     * @param question_bank
     * @param request
     * @return
     */
    QuestionBankVO getQuestionBankVO(QuestionBank question_bank, HttpServletRequest request);

    /**
     * 分页获取题库封装
     *
     * @param question_bankPage
     * @param request
     * @param queryRequest
     * @return
     */
    Page<QuestionBankVO> getQuestionBankVOPage(Page<QuestionBank> question_bankPage, HttpServletRequest request, QuestionBankQueryRequest queryRequest);

    /**
     * 添加题库（业务逻辑）
     *
     * @param questionBankAddRequest
     * @param loginUser
     * @return 新题库ID
     */
    long addQuestionBank(QuestionBankAddRequest questionBankAddRequest, User loginUser);

    /**
     * 删除题库（业务逻辑）
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deleteQuestionBank(long id, User loginUser);

    /**
     * 更新题库（业务逻辑）
     *
     * @param questionBankUpdateRequest
     * @return 是否成功
     */
    boolean updateQuestionBank(QuestionBankUpdateRequest questionBankUpdateRequest);

    /**
     * 编辑题库（业务逻辑）
     *
     * @param questionBankEditRequest
     * @param loginUser
     * @return 是否成功
     */
    boolean editQuestionBank(QuestionBankEditRequest questionBankEditRequest, User loginUser);
}
