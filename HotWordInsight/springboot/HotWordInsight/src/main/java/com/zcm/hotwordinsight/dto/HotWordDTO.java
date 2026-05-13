package com.zcm.hotwordinsight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "热词上传数据DTO")
public class HotWordDTO {

    @Schema(description = "热词")
    private String keyword;

    @Schema(description = "热度值")
    private Integer heat;

    @Schema(description = "关联商品数")
    private Integer productCount;

    @Schema(description = "关联商品（逗号分隔）")
    private String products;
}