package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.post.PostQueryRequest;
import com.ms.bagutong.model.dto.postfavour.PostFavourAddRequest;
import com.ms.bagutong.model.dto.postfavour.PostFavourQueryRequest;
import com.ms.bagutong.model.entity.Post;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.PostVO;
import com.ms.bagutong.service.PostFavourService;
import com.ms.bagutong.service.PostService;
import com.ms.bagutong.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 帖子收藏接口
 *
 * @author RobustH
 */
@Tag(name = "帖子收藏管理", description = "帖子收藏和取消收藏相关接口")
@RestController
@RequestMapping("/post_favour")
@Slf4j
public class PostFavourController {

    @Resource
    private PostFavourService postFavourService;

    @Resource
    private PostService postService;

    @Resource
    private UserService userService;

    /**
     * 收藏 / 取消收藏
     *
     * @param postFavourAddRequest
     * @param request
     * @return resultNum 收藏变化数
     */
    @Operation(summary = "收藏/取消收藏帖子", description = "用户收藏或取消收藏帖子，返回收藏变化数")
    @PostMapping("/")
    public BaseResponse<Integer> doPostFavour(
            @Parameter(description = "帖子收藏请求参数", required = true) @RequestBody PostFavourAddRequest postFavourAddRequest,
            HttpServletRequest request) {
        if (postFavourAddRequest == null || postFavourAddRequest.getPostId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 登录才能操作
        final User loginUser = userService.getLoginUser(request);
        long postId = postFavourAddRequest.getPostId();
        int result = postFavourService.doPostFavour(postId, loginUser);
        return ResultUtils.success(result);
    }

    /**
     * 获取我收藏的帖子列表
     *
     * @param postQueryRequest
     * @param request
     */
    @Operation(summary = "分页获取我收藏的帖子列表", description = "分页查询当前登录用户收藏的帖子列表")
    @PostMapping("/my/list/page")
    public BaseResponse<Page<PostVO>> listMyFavourPostByPage(
            @Parameter(description = "帖子查询请求参数", required = true) @RequestBody PostQueryRequest postQueryRequest,
            HttpServletRequest request) {
        if (postQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        long current = postQueryRequest.getCurrent();
        long size = postQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Post> postPage = postFavourService.listFavourPostByPage(new Page<>(current, size),
                postService.getQueryWrapper(postQueryRequest), loginUser.getId());
        return ResultUtils.success(postService.getPostVOPage(postPage, request));
    }

    /**
     * 获取用户收藏的帖子列表
     *
     * @param postFavourQueryRequest
     * @param request
     */
    @Operation(summary = "分页获取用户收藏的帖子列表", description = "根据用户ID分页查询该用户收藏的帖子列表")
    @PostMapping("/list/page")
    public BaseResponse<Page<PostVO>> listFavourPostByPage(
            @Parameter(description = "帖子收藏查询请求参数", required = true) @RequestBody PostFavourQueryRequest postFavourQueryRequest,
            HttpServletRequest request) {
        if (postFavourQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long current = postFavourQueryRequest.getCurrent();
        long size = postFavourQueryRequest.getPageSize();
        Long userId = postFavourQueryRequest.getUserId();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20 || userId == null, ErrorCode.PARAMS_ERROR);
        Page<Post> postPage = postFavourService.listFavourPostByPage(new Page<>(current, size),
                postService.getQueryWrapper(postFavourQueryRequest.getPostQueryRequest()), userId);
        return ResultUtils.success(postService.getPostVOPage(postPage, request));
    }
}
