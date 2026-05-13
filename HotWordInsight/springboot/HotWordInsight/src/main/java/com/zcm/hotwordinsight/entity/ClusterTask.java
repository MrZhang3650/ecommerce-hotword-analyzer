package com.zcm.hotwordinsight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("cluster_task")
@Schema(description = "聚类任务实体类")
public class ClusterTask {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("task_name")
    @Schema(description = "任务名称")
    private String taskName;

    @TableField("k_value")
    @Schema(description = "K值")
    private Integer kValue;

    @TableField("total_count")
    @Schema(description = "数据总量")
    private Integer totalCount;

    @TableField("avg_competition")
    @Schema(description = "平均竞争强度")
    private Double avgCompetition;

    @TableField("avg_opportunity")
    @Schema(description = "平均机会指数")
    private Double avgOpportunity;

    @Schema(description = "状态：0处理中 1完成")
    private Integer status;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private Date createTime;
}