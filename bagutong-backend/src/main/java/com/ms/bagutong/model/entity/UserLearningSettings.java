package com.ms.bagutong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户学习设置表
 * @TableName user_learning_settings
 */
@TableName(value = "user_learning_settings")
@Data
public class UserLearningSettings implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 题库id（为null表示全局设置）
     */
    @TableField(value = "question_bank_id")
    private Long questionBankId;

    /**
     * 每日学习卡片总数量
     */
    @TableField(value = "daily_learning_limit")
    private Integer dailyLearningLimit;

    /**
     * 创建时间（毫秒时间戳）
     */
    @TableField(value = "created_at")
    private Long createdAt;

    /**
     * 更新时间（毫秒时间戳）
     */
    @TableField(value = "updated_at")
    private Long updatedAt;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
