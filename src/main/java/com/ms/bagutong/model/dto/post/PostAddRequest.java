package com.ms.bagutong.model.dto.post;

import java.io.Serializable;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 创建请求
 *
 * @author RobustH
 */
@Schema(description = "帖子创建请求")
@Data
public class PostAddRequest implements Serializable {

    /**
     * 标题
     */
    @Schema(description = "帖子标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "如何学习Java")
    private String title;

    /**
     * 内容
     */
    @Schema(description = "帖子内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "分享一些Java学习经验...")
    private String content;

    /**
     * 标签列表
     */
    @Schema(description = "标签列表", example = "[\"Java\", \"学习\"]")
    private List<String> tags;

    private static final long serialVersionUID = 1L;
}