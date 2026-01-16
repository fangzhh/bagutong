package com.ms.bagutong.model.entity;

import cn.hutool.core.date.DateTime;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class QuestionDoc {
    private Long id;
    private String title;
    private String content;
    private String tags;
    private String answer;
    private Long userId;
    private Long viewCount;
    private Integer priority;
    private String source;
    private Long likeCount;
    private Date editTime;
    private Date createTime;
    private Date updateTime;
    private Integer isDelete;
}

