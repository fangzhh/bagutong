package com.ms.bagutong.model.dto.questionBankQuestion;

import com.ms.bagutong.common.PageRequest;
import com.sun.jdi.LongValue;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询题库题目关联请求
 *
 * @author RobustH
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionBankQuestionQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * id
     */
    private Long notId;

    /**
     * 题库id
     */
    private Long questionBankId;

    /**
     * 用户id
     */
    private Long userId;


    private static final long serialVersionUID = 1L;
}