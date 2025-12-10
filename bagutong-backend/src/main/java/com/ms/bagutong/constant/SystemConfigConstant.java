package com.ms.bagutong.constant;

/**
 * 系统配置常量
 *
 * @author RobustH
 */
public interface SystemConfigConstant {

    /**
     * 是否允许用户注册
     */
    String USER_REGISTER_ENABLED = "user_register_enabled";

    /**
     * 用户每日可查看题目数量限制
     */
    String DAILY_QUESTION_LIMIT = "daily_question_limit";

    /**
     * 是否开启AI功能
     */
    String AI_FEATURE_ENABLED = "ai_feature_enabled";

    /**
     * 网站公告内容
     */
    String SITE_NOTICE = "site_notice";

    /**
     * 最大上传文件大小（字节）
     */
    String MAX_UPLOAD_SIZE = "max_upload_size";

    // region 配置类型

    /**
     * 字符串类型
     */
    String TYPE_STRING = "STRING";

    /**
     * 数字类型
     */
    String TYPE_NUMBER = "NUMBER";

    /**
     * 布尔类型
     */
    String TYPE_BOOLEAN = "BOOLEAN";

    /**
     * JSON类型
     */
    String TYPE_JSON = "JSON";

    // endregion

    // region 状态

    /**
     * 禁用
     */
    Integer STATUS_DISABLED = 0;

    /**
     * 启用
     */
    Integer STATUS_ENABLED = 1;

    // endregion
}
