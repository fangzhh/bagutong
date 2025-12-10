package com.ms.bagutong.model.dto.postfavour;

import com.ms.bagutong.common.PageRequest;
import com.ms.bagutong.model.dto.post.PostQueryRequest;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子收藏查询请求
 *
 * @author RobustH
 */
@Schema(description = "帖子收藏查询请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class PostFavourQueryRequest extends PageRequest implements Serializable {

    /**
     * 帖子查询请求
     */
    @Schema(description = "帖子查询条件")
    private PostQueryRequest postQueryRequest;

    /**
     * 用户 id
     */
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long userId;

    private static final long serialVersionUID = 1L;
}