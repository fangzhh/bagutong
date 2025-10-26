package com.ms.bagutong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ms.bagutong.model.dto.post.PostAddRequest;
import com.ms.bagutong.model.dto.post.PostEditRequest;
import com.ms.bagutong.model.dto.post.PostQueryRequest;
import com.ms.bagutong.model.dto.post.PostUpdateRequest;
import com.ms.bagutong.model.entity.Post;
import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.PostVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 帖子服务
 *
 * @author RobustH
 */
public interface PostService extends IService<Post> {

    /**
     * 校验
     *
     * @param post
     * @param add
     */
    void validPost(Post post, boolean add);

    /**
     * 获取查询条件
     *
     * @param postQueryRequest
     * @return
     */
    QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest);

    /**
     * 从 ES 查询
     *
     * @param postQueryRequest
     * @return
     */
    Page<Post> searchFromEs(PostQueryRequest postQueryRequest);

    /**
     * 获取帖子封装
     *
     * @param post
     * @param request
     * @return
     */
    PostVO getPostVO(Post post, HttpServletRequest request);

    /**
     * 分页获取帖子封装
     *
     * @param postPage
     * @param request
     * @return
     */
    Page<PostVO> getPostVOPage(Page<Post> postPage, HttpServletRequest request);

    /**
     * 添加帖子（业务逻辑）
     *
     * @param postAddRequest
     * @param loginUser
     * @return 新帖子ID
     */
    long addPost(PostAddRequest postAddRequest, User loginUser);

    /**
     * 删除帖子（业务逻辑）
     *
     * @param id
     * @param loginUser
     * @return 是否成功
     */
    boolean deletePost(long id, User loginUser);

    /**
     * 更新帖子（业务逻辑）
     *
     * @param postUpdateRequest
     * @return 是否成功
     */
    boolean updatePost(PostUpdateRequest postUpdateRequest);

    /**
     * 编辑帖子（业务逻辑）
     *
     * @param postEditRequest
     * @param loginUser
     * @return 是否成功
     */
    boolean editPost(PostEditRequest postEditRequest, User loginUser);
}
