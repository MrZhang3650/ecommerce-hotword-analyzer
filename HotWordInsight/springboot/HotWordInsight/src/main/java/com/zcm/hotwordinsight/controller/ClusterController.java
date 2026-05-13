package com.zcm.hotwordinsight.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zcm.hotwordinsight.response.R;
import com.zcm.hotwordinsight.service.ClusterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "聚类分析管理")
@RestController
public class ClusterController {

    @Resource
    private ClusterService clusterService;

    @Operation(summary = "执行聚类分析（自动使用最新任务）")
    @PostMapping("/cluster/run")
    @SaCheckLogin
    @CrossOrigin
    public R<Map<String, Object>> runClustering() {
        Long taskId = clusterService.getLatestTaskId();
        if (taskId == null) {
            return R.fall("没有任何上传任务，请先上传数据");
        }
        Map<String, Object> result = clusterService.runClustering(taskId);
        if (Boolean.TRUE.equals(result.get("success"))) {
            return R.data(result);
        }
        return R.fall((String) result.get("message"));
    }

    @Operation(summary = "获取聚类结果（从 cluster_result 表查询当前最新任务的数据）")
    @PostMapping("/cluster/result")
    @SaCheckLogin
    @CrossOrigin
    public R<List<Map<String, Object>>> getClusteringResult() {
        Long taskId = clusterService.getLatestTaskId();
        if (taskId == null) {
            return R.fall("没有任何上传任务");
        }
        List<Map<String, Object>> result = clusterService.getClusteringResult(taskId);
        return R.data(result);
    }

    @Operation(summary = "获取聚类图表数据（自动使用最新任务）")
    @PostMapping("/cluster/chart")
    @SaCheckLogin
    @CrossOrigin
    public R<Map<String, Object>> getClusteringChartData() {
        Long taskId = clusterService.getLatestTaskId();
        if (taskId == null) {
            return R.fall("没有任何上传任务");
        }
        Map<String, Object> result = clusterService.getClusteringChartData(taskId);
        return R.data(result);
    }

    @Operation(summary = "清空聚类数据（自动使用最新任务）")
    @PostMapping("/cluster/clear")
    @SaCheckLogin
    @CrossOrigin
    public R<Boolean> clearClusteringData() {
        Long taskId = clusterService.getLatestTaskId();
        if (taskId == null) {
            return R.fall("没有任何上传任务");
        }
        boolean result = clusterService.clearClusteringData(taskId);
        return R.data(result);
    }
}