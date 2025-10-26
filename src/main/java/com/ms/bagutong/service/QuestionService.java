package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.question.QuestionAddRequest;
import com.ms.bagutong.model.dto.question.QuestionEditRequest;
import com.ms.bagutong.model.dto.question.QuestionQueryRequest;
import com.ms.bagutong.model.dto.question.QuestionUpdateRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionVO;
import jakarta.servlet.http.HttpServletRequest;


/**
 * 题目服务
 *
 * @author RobustH
 */
public interface QuestionService extends IService<Question> {

    /**
     * 校验数据
     *
     * @param question
     * @param add 对创建的数据进行校验
     */
    void validQuestion(Question question, boolean add);

    /**
     * 获取查询条件
     *
     * @param questionQueryRequest
     * @return
     */
    QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest);

    /**
     * 获取题目封装
     *
     * @param question
     * @param request
     * @return
     */
    QuestionVO getQuestionVO(Question question, HttpServletRequest request);

    /**
     * 分页获取题目封装
     *
     * @param questionPage
     * @param request
     * @return
     */
    Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request);

    /**
     * 添加题目（业务逻辑）
     *
     * @param questionAddRequest
     * @param loginUser
     * @return 新题目ID
     */
    long addQuestion(QuestionAddRequest questionAddRequest, User loginUser);

    /**
     * 删除题目（业务逻辑）
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deleteQuestion(long id, User loginUser);

    /**
     * 更新题目（业务逻辑）
     *
     * @param questionUpdateRequest
     * @return 是否成功
     */
    boolean updateQuestion(QuestionUpdateRequest questionUpdateRequest);

    /**
     * 编辑题目（业务逻辑）
     *
     * @param questionEditRequest
     * @param loginUser
     * @return 是否成功
     */
    boolean editQuestion(QuestionEditRequest questionEditRequest, User loginUser);

    /**
     * 根据题库ID分页获取题目列表
     *
     * @param questionBankQuestionQueryRequest
     * @return 题目分页列表
     */
    Page<Question> listQuestionByQuestionBankId(com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest);

    /**
     * 根据题库ID分页获取题目VO列表
     *
     * @param questionBankQuestionQueryRequest
     * @param request
     * @return 题目VO分页列表
     */
    Page<QuestionVO> listQuestionVOByQuestionBankId(com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest, HttpServletRequest request);
}
