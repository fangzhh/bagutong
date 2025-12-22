//package com.yupi.springbootinit.service;
//
//import com.ms.bagutong.model.entity.User;
//
//import com.ms.bagutong.service.PostThumbService;
//import jakarta.annotation.Resource;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//
///**
// * 帖子点赞服务测试
// *
// * @author RobustH
// */
//@SpringBootTest
//class PostThumbServiceTest {
//
//    @Resource
//    private PostThumbService postThumbService;
//
//    private static final User loginUser = new User();
//
//    @BeforeAll
//    static void setUp() {
//        loginUser.setId(1L);
//    }
//
//    @Test
//    void doPostThumb() {
//        int i = postThumbService.doPostThumb(1L, loginUser);
//        Assertions.assertTrue(i >= 0);
//    }
//}
