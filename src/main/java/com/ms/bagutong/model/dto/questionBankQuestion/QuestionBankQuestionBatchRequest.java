package com.ms.bagutong.model.dto.questionBankQuestion;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量修改题目所属题库请求
 *
 * @author RobustH
 */
@Data
public class QuestionBankQuestionBatchRequest implements Serializable {

    /**
     * 题目ID列表
     */
    private List<Long> questionIdList;

    /**
     * 题库ID
     */
    private Long questionBankId;

    private static final long serialVersionUID = 1L;
}

