package com.ms.bagutong.model.dto.questionBank;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询题目请求
 *
 * @author RobustH
 */
@Schema(description = "题库Es查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionBankEsQueryRequest extends PageRequest implements Serializable {



    @Schema(description = "搜索关键词（标题或内容）", example = "Java")
    private String keyword;

    private static final long serialVersionUID = 1L;
}