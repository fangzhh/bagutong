package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.model.dto.question.*;
import com.ms.bagutong.model.dto.questionBankQuestion.QuestionBankQuestionQueryRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.QuestionVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.List;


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
    long addQuestion(QuestionAddRequest questionAddRequest, User loginUser) throws IOException;

    /**
     * 删除题目
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deleteQuestion(long id, User loginUser) throws IOException;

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
    boolean updateQuestion(QuestionUpdateRequest questionUpdateRequest) throws IOException;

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

    void syncAll() throws IOException;

    Page<QuestionVO> esSearch(QuestionEsQueryRequest questionEsQueryRequest, HttpServletRequest request) throws IOException;
}
