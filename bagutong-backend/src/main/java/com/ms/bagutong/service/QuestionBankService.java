package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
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
     * 获取查询条件
     *
     * @param questionBankQueryRequest
     * @return
     */
    Wrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest questionBankQueryRequest);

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
     * 添加题库
     *
     * @param questionBankAddRequest
     * @param loginUser
     * @return 新题库ID
     */
    long addQuestionBank(QuestionBankAddRequest questionBankAddRequest, User loginUser);

    /**
     * 删除题库
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deleteQuestionBank(long id, User loginUser);

    /**
     * 更新题库
     *
     * @param questionBankUpdateRequest
     * @return 是否成功
     */
    boolean updateQuestionBank(QuestionBankUpdateRequest questionBankUpdateRequest);

    /**
     * 根据id获取题库的视图对象
     *
     * @param questionBankId
     * @return 图库视图对象
     */
    QuestionBankVO getQuestionBankVoById(Long questionBankId);

    /**
     * 编辑题库
     *
     * @param questionBankEditRequest
     * @param loginUser
     * @return 是否成功
     */
    boolean editQuestionBank(QuestionBankEditRequest questionBankEditRequest, User loginUser);

    /**
     * 分页获取题库列表（封装了分页查询）
     *
     * @param questionBankQueryRequest
     * @return
     */
    Page<QuestionBank> listQuestionBankByPage(QuestionBankQueryRequest questionBankQueryRequest);

    /**
     * 分页获取题库VO列表（封装了分页查询和VO转换）
     *
     * @param questionBankQueryRequest
     * @param request
     * @return
     */
    Page<QuestionBankVO> listQuestionBankVOByPage(QuestionBankQueryRequest questionBankQueryRequest, HttpServletRequest request);
}
