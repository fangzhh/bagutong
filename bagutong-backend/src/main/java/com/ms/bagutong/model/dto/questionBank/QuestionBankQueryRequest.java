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

    @Schema(description = "题库ID", example = "1")
    private Long id;

    @Schema(description = "排除的题库ID", example = "1")
    private Long notId;

    @Schema(description = "搜索关键词（标题或描述）", example = "Java")
    private String searchText;

    @Schema(description = "题库标题", example = "Java面试题库")
    private String title;

    @Schema(description = "题库描述", example = "包含Java基础、集合、并发等常见面试题")
    private String description;

    @Schema(description = "题库封面图片URL", example = "https://example.com/cover.jpg")
    private String picture;

    @Schema(description = "创建用户ID", example = "1")
    private Long userId;

    @Schema(description = "是否来自智能复习菜单的查询", example = "true")
    private Boolean fromSmartReview;

    private static final long serialVersionUID = 1L;
}