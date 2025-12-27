package com.ms.bagutong.manager;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ms.bagutong.mapper.QuestionBankMapper;
import com.ms.bagutong.model.entity.QuestionBank;
import org.springframework.stereotype.Component;

/**
 * 题库管理层
 * 封装 QuestionBank 的 MyBatis-Plus 操作
 *
 * @author RobustH
 */
@Component
public class QuestionBankManager extends ServiceImpl<QuestionBankMapper, QuestionBank> {
}
