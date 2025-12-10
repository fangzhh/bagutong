package com.ms.bagutong.model.dto.postthumb;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子点赞请求
 *
 * @author RobustH
 */
@Schema(description = "帖子点赞/取消点赞请求")
@Data
public class PostThumbAddRequest implements Serializable {

    /**
     * 帖子 id
     */
    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long postId;

    private static final long serialVersionUID = 1L;
}