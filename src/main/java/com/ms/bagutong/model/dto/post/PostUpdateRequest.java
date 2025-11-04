package com.ms.bagutong.model.dto.post;

import java.io.Serializable;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新请求
 *
 * @author RobustH
 */
@Schema(description = "帖子更新请求")
@Data
public class PostUpdateRequest implements Serializable {

    /**
     * id
     */
    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 标题
     */
    @Schema(description = "帖子标题", example = "如何学习Java")
    private String title;

    /**
     * 内容
     */
    @Schema(description = "帖子内容", example = "分享一些Java学习经验...")
    private String content;

    /**
     * 标签列表
     */
    @Schema(description = "标签列表", example = "[\"Java\", \"学习\"]")
    private List<String> tags;

    private static final long serialVersionUID = 1L;
}