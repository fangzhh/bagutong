CREATE TABLE user_question_cards
(
    id               BIGINT PRIMARY KEY,            -- 雪花ID或毫秒时间戳
    user_id          BIGINT  NOT NULL,
    question_id      BIGINT  NOT NULL,
    question_bank_id BIGINT  NOT NULL,              -- 冗余字段，便于按题库筛选

    -- 基础状态
    card_type        TINYINT NOT NULL DEFAULT 0,    -- 0新题/1学习中/2复习中/3重新学习
    queue_status     TINYINT NOT NULL DEFAULT 0,    -- 0新题队列/1学习队列/2复习队列/-1暂停/-2埋藏
    due_date DATETIME NOT NULL DEFAULT '1970-01-01 00:00:00',

    -- SM-2兼容字段（可选，支持算法切换）
    interval_days    INT              DEFAULT 0,    -- 当前间隔（天）
    ease_factor      INT              DEFAULT 2500, -- 难度系数（千分比）

    -- 统计字段
    review_count     INT              DEFAULT 0,    -- 总复习次数
    lapse_count      INT              DEFAULT 0,    -- 遗忘次数
    remaining_steps  INT              DEFAULT 0,    -- 剩余学习步骤

    -- FSRS核心数据（JSON格式）
    fsrs_card_json   TEXT    NOT NULL,              -- 存储stability/difficulty/desired_retention等

    -- 元数据
    created_at       BIGINT  NOT NULL,

    updated_at       BIGINT  NOT NULL,
    usn              INT              DEFAULT 0,
    flags            TINYINT          DEFAULT 0,    -- 标记位（收藏/重点等）

    INDEX            idx_user_queue (user_id, queue_status, due_date),
    INDEX            idx_user_question_bank (user_id, question_bank_id),
    INDEX            idx_usn (user_id, usn),
    UNIQUE KEY uk_user_question (user_id, question_id)
);