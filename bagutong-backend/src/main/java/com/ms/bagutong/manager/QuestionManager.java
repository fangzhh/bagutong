package com.ms.bagutong.manager;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.mapper.QuestionMapper;
import com.ms.bagutong.model.entity.Question;
import org.springframework.stereotype.Component;

/**
 * 题目管理层
 * 封装 Question 的 MyBatis-Plus 操作
 *
 * @author RobustH
 */
@Component
public class QuestionManager extends ServiceImpl<QuestionMapper, Question> {
}
