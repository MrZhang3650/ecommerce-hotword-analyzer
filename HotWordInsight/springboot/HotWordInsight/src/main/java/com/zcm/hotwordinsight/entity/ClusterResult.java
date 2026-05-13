package com.zcm.hotwordinsight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("cluster_result")
@Schema(description = "聚类结果实体类")
public class ClusterResult {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("task_id")
    @Schema(description = "关联聚类任务ID")
    private Long taskId;

    @Schema(description = "热词")
    private String keyword;

    @TableField("cluster_id")
    @Schema(description = "簇编号")
    private Integer clusterId;

    @TableField("cluster_label")
    @Schema(description = "战略标签：蓝海/红海/小众/死海")
    private String clusterLabel;

    @Schema(description = "热度值")
    private Integer heat;

    @TableField("product_count")
    @Schema(description = "关联商品数")
    private Integer productCount;

    @TableField("x_normalized")
    @Schema(description = "标准化后竞争强度")
    private Double xNormalized;

    @TableField("y_normalized")
    @Schema(description = "标准化后机会指数")
    private Double yNormalized;

    @Schema(description = "关联商品（逗号分隔）")
    private String products;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private Date createTime;
}