package com.ms.bagutong.model.vo;

import cn.hutool.json.JSONUtil;
import com.ms.bagutong.model.entity.QuestionBankQuestion;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 题库题目关联视图
 *
 * @author RobustH
 */
@Data
public class QuestionBankQuestionVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 创建用户 id
     */
    private Long userId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 标签列表
     */
    private List<String> tagList;

    /**
     * 创建用户信息
     */
    private UserVO user;

    /**
     * 封装类转对象
     *
     * @param question_bank_questionVO
     * @return
     */
    public static QuestionBankQuestion voToObj(QuestionBankQuestionVO question_bank_questionVO) {
        if (question_bank_questionVO == null) {
            return null;
        }
        QuestionBankQuestion question_bank_question = new QuestionBankQuestion();
        BeanUtils.copyProperties(question_bank_questionVO, question_bank_question);
        List<String> tagList = question_bank_questionVO.getTagList();
        return question_bank_question;
    }

    /**
     * 对象转封装类
     *
     * @param question_bank_question
     * @return
     */
    public static QuestionBankQuestionVO objToVo(QuestionBankQuestion question_bank_question) {
        if (question_bank_question == null) {
            return null;
        }
        QuestionBankQuestionVO question_bank_questionVO = new QuestionBankQuestionVO();
        BeanUtils.copyProperties(question_bank_question, question_bank_questionVO);
        return question_bank_questionVO;
    }
}
