package com.zcm.hotwordinsight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "文件上传结果DTO")
public class UploadResultDTO {

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "前10条预览数据")
    private List<HotWordDTO> preview;
}