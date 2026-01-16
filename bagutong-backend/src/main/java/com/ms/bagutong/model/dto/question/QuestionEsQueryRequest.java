package com.ms.bagutong.model.dto.question;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询题目请求
 *
 * @author RobustH
 */
@Schema(description = "题目Es查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionEsQueryRequest extends PageRequest implements Serializable {



    @Schema(description = "搜索关键词（标题或内容）", example = "Java")
    private String keyword;

    private static final long serialVersionUID = 1L;
}