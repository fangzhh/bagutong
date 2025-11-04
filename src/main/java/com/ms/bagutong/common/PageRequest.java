package com.ms.bagutong.common;

import com.ms.bagutong.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页请求
 *
 * @author RobustH
 */
@Schema(description = "分页请求参数")
@Data
public class PageRequest {

    @Schema(description = "当前页号", example = "1")
    private int current = 1;

    @Schema(description = "每页大小", example = "10")
    private int pageSize = 10;

    @Schema(description = "排序字段", example = "createTime")
    private String sortField;

    @Schema(description = "排序顺序（ascend-升序，descend-降序）", example = "ascend", allowableValues = {"ascend", "descend"})
    private String sortOrder = CommonConstant.SORT_ORDER_ASC;
}
