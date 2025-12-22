package com.ms.bagutong.model.vo;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ms.bagutong.model.entity.QuestionBank;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 题库视图
 *
 * @author RobustH
 */
@Data
public class QuestionBankVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 图片
     */
    @TableField(value = "picture")
    private String picture;

    /**
     * 创建用户 id
     */
    private Long userId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建用户信息
     */
    private UserVO user;

    /**
     * 当前用户是否已将该题库加入记忆规划
     */
    private Boolean inMemoryPlan;

    /**
     * 题库中的题目数量
     */
    private Long questionCount;

    /**
     * 封装类转对象
     *
     * @param question_bankVO
     * @return
     */
    public static QuestionBank voToObj(QuestionBankVO question_bankVO) {
        if (question_bankVO == null) {
            return null;
        }
        QuestionBank question_bank = new QuestionBank();
        BeanUtils.copyProperties(question_bankVO, question_bank);
        return question_bank;
    }

    /**
     * 对象转封装类
     *
     * @param question_bank
     * @return
     */
    public static QuestionBankVO objToVo(QuestionBank question_bank) {
        if (question_bank == null) {
            return null;
        }
        QuestionBankVO question_bankVO = new QuestionBankVO();
        BeanUtils.copyProperties(question_bank, question_bankVO);
        return question_bankVO;
    }
}
