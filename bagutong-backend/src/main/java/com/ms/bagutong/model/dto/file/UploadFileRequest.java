package com.ms.bagutong.model.dto.file;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文件上传请求
 *
 * @author RobustH
 */
@Schema(description = "文件上传请求")
@Data
public class UploadFileRequest implements Serializable {

    /**
     * 业务
     */
    @Schema(description = "业务类型", example = "user_avatar", allowableValues = {"user_avatar"})
    private String biz;

    private static final long serialVersionUID = 1L;
}