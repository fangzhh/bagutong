package com.ms.bagutong.model.dto.postfavour;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子收藏 / 取消收藏请求
 *
 * @author RobustH
 */
@Schema(description = "帖子收藏/取消收藏请求")
@Data
public class PostFavourAddRequest implements Serializable {

    /**
     * 帖子 id
     */
    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long postId;

    private static final long serialVersionUID = 1L;
}