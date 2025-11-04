package com.ms.bagutong.model.dto.question;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 更新题目请求
 *
 * @author RobustH
 */
@Schema(description = "题目更新请求")
@Data
public class QuestionUpdateRequest implements Serializable {

    @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "题目标题", example = "什么是Java多态？")
    private String title;

    @Schema(description = "题目内容", example = "请详细说明Java中的多态性及其实现方式")
    private String content;

    @Schema(description = "题目标签列表", example = "[\"Java\", \"面向对象\", \"多态\"]")
    private List<String> tags;

    @Schema(description = "推荐答案", example = "多态是指同一个方法调用可以有不同的执行结果...")
    private String answer;

    private static final long serialVersionUID = 1L;
}