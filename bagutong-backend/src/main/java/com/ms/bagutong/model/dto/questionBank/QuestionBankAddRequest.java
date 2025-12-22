package com.ms.bagutong.model.dto.questionBank;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 创建题库请求
 *
 * @author RobustH
 */
@Schema(description = "题库创建请求")
@Data
public class QuestionBankAddRequest implements Serializable {

    @Schema(description = "题库标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "Java面试题库")
    private String title;

    @Schema(description = "题库描述", example = "包含Java基础、集合、并发等常见面试题")
    private String description;

    @Schema(description = "题库封面图片URL", example = "https://example.com/cover.jpg")
    private String picture;

    @Schema(description = "题库是否公开", example = "0")
    private Integer isPublic;

    private static final long serialVersionUID = 1L;
}
