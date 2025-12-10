package com.ms.bagutong.model.dto.questionBank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 更新题库请求
 *
 * @author RobustH
 */
@Schema(description = "题库更新请求")
@Data
public class QuestionBankUpdateRequest implements Serializable {

    @Schema(description = "题库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "题库标题", example = "Java面试题库")
    private String title;

    @Schema(description = "题库描述", example = "包含Java基础、集合、并发等常见面试题")
    private String description;

    @Schema(description = "题库封面图片URL", example = "https://example.com/cover.jpg")
    private String picture;


    private static final long serialVersionUID = 1L;
}