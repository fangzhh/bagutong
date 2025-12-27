package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.question.QuestionAddRequest;
import com.ms.bagutong.model.dto.question.QuestionEditRequest;
import com.ms.bagutong.model.dto.question.QuestionQueryRequest;
import com.ms.bagutong.model.dto.question.QuestionUpdateRequest;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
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
     * 添加题目
     *
     * @param questionAddRequest
     * @param loginUser
     * @return 新题目ID
     */
    long addQuestion(QuestionAddRequest questionAddRequest, User loginUser);

    /**
     * 删除题目
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deleteQuestion(long id, User loginUser);

    /**
     * 根据题目id获取题目视图对象
     *
     * @param questionId
     * @return 题目视图对象
     */
    QuestionVO getQuestionVoById(Long questionId);

    /**
     * 更新题目
     *
     * @param questionUpdateRequest
     * @return 是否成功
     */
    boolean updateQuestion(QuestionUpdateRequest questionUpdateRequest);

    /**
     * 编辑题目
     *
     * @param questionEditRequest
     * @param loginUser
     * @return 是否成功
     */
    boolean editQuestion(QuestionEditRequest questionEditRequest, User loginUser);

    /**
     * 根据题库ID分页获取题目VO列表
     *
     * @param questionBankQuestionQueryRequest
     * @param request
     * @return 题目VO分页列表
     */
    Page<QuestionVO> listQuestionVOByQuestionBankId(QuestionBankQuestionQueryRequest questionBankQuestionQueryRequest, HttpServletRequest request);

    /**
     * 分页获取题目VO列表
     *
     * @param questionQueryRequest
     * @param request
     * @return
     */
    Page<QuestionVO> listQuestionVOByPage(QuestionQueryRequest questionQueryRequest, HttpServletRequest request);
}
