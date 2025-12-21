package com.ms.bagutong.model.entity;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import javax.smartcardio.Card;
import java.time.Instant;

/**
 * 用户题目卡片表（FSRS算法）
 * @TableName user_question_cards
 */
@TableName(value = "user_question_cards")
@Data
public class UserQuestionCard {
    /**
     * 雪花ID或毫秒时间戳
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 题目ID
     */
    @TableField(value = "question_id")
    private Long questionId;

    /**
     * 题库ID（冗余字段，便于按题库筛选）
     */
    @TableField(value = "question_bank_id")
    private Long questionBankId;

    /**
     * 卡片类型：0新题/1学习中/2复习中/3重新学习
     */
    @TableField(value = "card_type")
    private Integer cardType;

    /**
     * 队列状态：0新题队列/1学习队列/2复习队列/-1暂停/-2埋藏
     */
    @TableField(value = "queue_status")
    private Integer queueStatus;

    /**
     * 到期时间（类型随queue_status变化）
     */
    @TableField(value = "due_date")
    private Instant dueDate;

    /**
     * 当前间隔（天）
     */
    @TableField(value = "interval_days")
    private Integer intervalDays;

    /**
     * 难度系数（千分比）
     */
    @TableField(value = "ease_factor")
    private Integer easeFactor;

    /**
     * 总复习次数
     */
    @TableField(value = "review_count")
    private Integer reviewCount;

    /**
     * 遗忘次数
     */
    @TableField(value = "lapse_count")
    private Integer lapseCount;

    /**
     * 剩余学习步骤
     */
    @TableField(value = "remaining_steps")
    private Integer remainingSteps;

    /**
     * FSRS核心数据（JSON格式，存储stability/difficulty/desired_retention等）
     */
    @TableField(value = "fsrs_card_json")
    private String fsrsCardJson;

    /**
     * 创建时间
     */
    @TableField(value = "created_at")
    private Long createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at")
    private Long updatedAt;

    /**
     * 更新序列号
     */
    @TableField(value = "usn")
    private Integer usn;

    /**
     * 标记位（收藏/重点等）
     */
    @TableField(value = "flags")
    private Integer flags;

    public void setDueDate() {

    }
}
