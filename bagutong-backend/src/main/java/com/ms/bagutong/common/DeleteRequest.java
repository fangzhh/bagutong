package com.ms.bagutong.common;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 删除请求
 *
 * @author RobustH
 */
@Schema(description = "删除请求")
@Data
public class DeleteRequest implements Serializable {

    @Schema(description = "要删除的记录ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    private static final long serialVersionUID = 1L;
}