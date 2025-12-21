package com.ms.bagutong.model.vo;

import com.ms.bagutong.model.entity.UserLearningSettings;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;

/**
 * 用户学习设置视图
 *
 * @author RobustH
 */
@Schema(description = "用户学习设置视图")
@Data
public class UserLearningSettingsVO implements Serializable {

    @Schema(description = "设置ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "题库ID（为null表示全局设置）")
    private Long questionBankId;

    @Schema(description = "题库标题（仅题库设置时有值）")
    private String questionBankTitle;

    @Schema(description = "每日学习卡片总数量")
    private Integer dailyLearningLimit;

    @Schema(description = "创建时间")
    private Long createdAt;

    @Schema(description = "更新时间")
    private Long updatedAt;

    /**
     * 对象转封装类
     *
     * @param userLearningSettings
     * @return
     */
    public static UserLearningSettingsVO objToVo(UserLearningSettings userLearningSettings) {
        if (userLearningSettings == null) {
            return null;
        }
        UserLearningSettingsVO vo = new UserLearningSettingsVO();
        BeanUtils.copyProperties(userLearningSettings, vo);
        return vo;
    }

    private static final long serialVersionUID = 1L;
}
