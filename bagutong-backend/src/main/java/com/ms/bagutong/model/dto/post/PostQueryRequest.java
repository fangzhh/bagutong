package com.ms.bagutong.model.dto.post;

import com.ms.bagutong.common.PageRequest;
import java.io.Serializable;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询请求
 *
 * @author RobustH
 */
@Schema(description = "帖子查询请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class PostQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    @Schema(description = "帖子ID", example = "1")
    private Long id;

    /**
     * id
     */
    @Schema(description = "排除的帖子ID", example = "1")
    private Long notId;

    /**
     * 搜索词
     */
    @Schema(description = "搜索关键词（标题或内容）", example = "Java")
    private String searchText;

    /**
     * 标题
     */
    @Schema(description = "帖子标题", example = "如何学习Java")
    private String title;

    /**
     * 内容
     */
    @Schema(description = "帖子内容", example = "分享一些Java学习经验")
    private String content;

    /**
     * 标签列表
     */
    @Schema(description = "标签列表（需同时包含所有标签）", example = "[\"Java\", \"学习\"]")
    private List<String> tags;

    /**
     * 至少有一个标签
     */
    @Schema(description = "标签列表（至少包含一个标签）", example = "[\"Java\", \"Python\"]")
    private List<String> orTags;

    /**
     * 创建用户 id
     */
    @Schema(description = "创建用户ID", example = "1")
    private Long userId;

    /**
     * 收藏用户 id
     */
    @Schema(description = "收藏用户ID", example = "1")
    private Long favourUserId;

    private static final long serialVersionUID = 1L;
}