package com.ms.bagutong.model.dto.questionBank;

import com.ms.bagutong.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询题库请求
 *
 * @author RobustH
 */
@Schema(description = "题库查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionBankQueryRequest extends PageRequest implements Serializable {
    @Schema(description = "搜索关键词（标题或描述）", example = "Java")
    private String searchText;

    @Schema(description = "题库标题", example = "Java面试题库")
    private String title;

    @Schema(description = "题库描述", example = "包含Java基础、集合、并发等常见面试题")
    private String description;

    @Schema(description = "是否来自智能复习菜单的查询", example = "true")
    private Boolean fromSmartReview;

    @Schema(description = "是否来自我的题库", example = "true")
    private Boolean isMyBank;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    private static final long serialVersionUID = 1L;
}