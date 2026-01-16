package com.ms.bagutong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;

@Data
public class QuestionBankDoc {
    private Long id;
    private String title;
    private String description;
    private String picture;
    private Long userId;
    private Integer priority;
    private Long viewCount;
    private Date editTime;
    private Date createTime;
    private Date updateTime;
    private Integer isDelete;
    private Integer isPublic;
}

