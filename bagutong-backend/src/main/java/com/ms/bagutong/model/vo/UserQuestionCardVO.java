package com.ms.bagutong.model.vo;

import cn.hutool.json.JSONUtil;
import com.ms.bagutong.model.entity.UserQuestionCard;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 用户题目卡片视图
 *
 * @author RobustH
 */
@Data
public class UserQuestionCardVO implements Serializable {

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * id
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 答案
     */
    private String answer;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 标签列表
     */
    private List<String> tagList;


    private static final long serialVersionUID = 1L;

    /**
     * 封装类转对象
     */
    public static UserQuestionCard voToObj(UserQuestionCardVO userQuestionCardVO) {
        if (userQuestionCardVO == null) {
            return null;
        }
        UserQuestionCard userQuestionCard = new UserQuestionCard();
        BeanUtils.copyProperties(userQuestionCardVO, userQuestionCard);
        return userQuestionCard;
    }

    /**
     * 对象转封装类
     */
    public static UserQuestionCardVO objToVo(UserQuestionCard userQuestionCard) {
        if (userQuestionCard == null) {
            return null;
        }
        UserQuestionCardVO userQuestionCardVO = new UserQuestionCardVO();
        BeanUtils.copyProperties(userQuestionCard, userQuestionCardVO);
        return userQuestionCardVO;
    }
}
