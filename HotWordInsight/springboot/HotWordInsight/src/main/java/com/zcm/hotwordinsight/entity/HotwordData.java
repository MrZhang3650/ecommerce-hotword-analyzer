package com.zcm.hotwordinsight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("hotword_data")
@Schema(description = "热词数据实体类")
public class HotwordData {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("task_id")
    @Schema(description = "上传任务ID")
    private Long taskId;

    @Schema(description = "热词")
    private String keyword;

    @Schema(description = "热度值")
    private Integer heat;

    @TableField("product_count")
    @Schema(description = "关联商品数")
    private Integer productCount;

    @Schema(description = "关联商品（逗号分隔）")
    private String products;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private Date createTime;
}