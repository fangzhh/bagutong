package com.ms.bagutong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ms.bagutong.annotation.AuthCheck;
import com.ms.bagutong.common.BaseResponse;
import com.ms.bagutong.common.DeleteRequest;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.ResultUtils;
import com.ms.bagutong.constant.UserConstant;
import com.ms.bagutong.exception.BusinessException;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.model.dto.post.PostAddRequest;
import com.ms.bagutong.model.dto.post.PostEditRequest;
import com.ms.bagutong.model.dto.post.PostQueryRequest;
import com.ms.bagutong.model.dto.post.PostUpdateRequest;
import com.ms.bagutong.model.entity.Post;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.PostVO;
import com.ms.bagutong.service.PostService;
import com.ms.bagutong.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 帖子接口
 *
 * @author RobustH
 */
@Tag(name = "帖子管理", description = "帖子的增删改查及搜索相关接口")
@RestController
@RequestMapping("/post")
@Slf4j
public class PostController {

    @Resource
    private PostService postService;

    @Resource
    private UserService userService;

    // region 增删改查

    /**
     * 创建
     *
     * @param postAddRequest
     * @param request
     * @return
     */
    @Operation(summary = "创建帖子", description = "用户创建新的帖子")
    @PostMapping("/add")
    public BaseResponse<Long> addPost(
            @Parameter(description = "帖子创建请求参数", required = true) @RequestBody PostAddRequest postAddRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long newPostId = postService.addPost(postAddRequest, loginUser);
        return ResultUtils.success(newPostId);
    }

    /**
     * 删除
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @Operation(summary = "删除帖子", description = "用户删除自己创建的帖子")
    @PostMapping("/delete")
    public BaseResponse<Boolean> deletePost(
            @Parameter(description = "删除请求参数", required = true) @RequestBody DeleteRequest deleteRequest,
            HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = postService.deletePost(deleteRequest.getId(), loginUser);
        return ResultUtils.success(result);
    }

    /**
     * 更新（仅管理员）
     *
     * @param postUpdateRequest
     * @return
     */
    @Operation(summary = "更新帖子", description = "管理员更新帖子信息")
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updatePost(
            @Parameter(description = "帖子更新请求参数", required = true) @RequestBody PostUpdateRequest postUpdateRequest) {
        boolean result = postService.updatePost(postUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取
     *
     * @param id
     * @return
     */
    @Operation(summary = "根据ID获取帖子", description = "根据帖子ID获取帖子详细信息")
    @GetMapping("/get/vo")
    public BaseResponse<PostVO> getPostVOById(
            @Parameter(description = "帖子ID", required = true, example = "1") long id,
            HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Post post = postService.getById(id);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(postService.getPostVO(post, request));
    }

    /**
     * 分页获取列表（仅管理员）
     *
     * @param postQueryRequest
     * @return
     */
    @Operation(summary = "分页获取帖子列表", description = "管理员分页查询帖子列表，支持多条件筛选")
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Post>> listPostByPage(
            @Parameter(description = "帖子查询请求参数", required = true) @RequestBody PostQueryRequest postQueryRequest) {
        long current = postQueryRequest.getCurrent();
        long size = postQueryRequest.getPageSize();
        Page<Post> postPage = postService.page(new Page<>(current, size),
                postService.getQueryWrapper(postQueryRequest));
        return ResultUtils.success(postPage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param postQueryRequest
     * @param request
     * @return
     */
    @Operation(summary = "分页获取帖子视图列表", description = "分页查询帖子列表，支持多条件筛选")
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<PostVO>> listPostVOByPage(
            @Parameter(description = "帖子查询请求参数", required = true) @RequestBody PostQueryRequest postQueryRequest,
            HttpServletRequest request) {
        long current = postQueryRequest.getCurrent();
        long size = postQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Post> postPage = postService.page(new Page<>(current, size),
                postService.getQueryWrapper(postQueryRequest));
        return ResultUtils.success(postService.getPostVOPage(postPage, request));
    }

    /**
     * 分页获取当前用户创建的资源列表
     *
     * @param postQueryRequest
     * @param request
     * @return
     */
    @Operation(summary = "分页获取我的帖子列表", description = "分页查询当前登录用户创建的帖子列表")
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<PostVO>> listMyPostVOByPage(
            @Parameter(description = "帖子查询请求参数", required = true) @RequestBody PostQueryRequest postQueryRequest,
            HttpServletRequest request) {
        if (postQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        postQueryRequest.setUserId(loginUser.getId());
        long current = postQueryRequest.getCurrent();
        long size = postQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Post> postPage = postService.page(new Page<>(current, size),
                postService.getQueryWrapper(postQueryRequest));
        return ResultUtils.success(postService.getPostVOPage(postPage, request));
    }

    // endregion

    /**
     * 分页搜索（从 ES 查询，封装类）
     *
     * @param postQueryRequest
     * @param request
     * @return
     */
    @Operation(summary = "分页搜索帖子", description = "从Elasticsearch搜索帖子，支持全文检索")
    @PostMapping("/search/page/vo")
    public BaseResponse<Page<PostVO>> searchPostVOByPage(
            @Parameter(description = "帖子查询请求参数", required = true) @RequestBody PostQueryRequest postQueryRequest,
            HttpServletRequest request) {
        long size = postQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Post> postPage = postService.searchFromEs(postQueryRequest);
        return ResultUtils.success(postService.getPostVOPage(postPage, request));
    }

    /**
     * 编辑（用户）
     *
     * @param postEditRequest
     * @param request
     * @return
     */
    @Operation(summary = "编辑帖子", description = "用户编辑自己创建的帖子")
    @PostMapping("/edit")
    public BaseResponse<Boolean> editPost(
            @Parameter(description = "帖子编辑请求参数", required = true) @RequestBody PostEditRequest postEditRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = postService.editPost(postEditRequest, loginUser);
        return ResultUtils.success(result);
    }

}
