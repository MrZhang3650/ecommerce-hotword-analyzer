package com.zcm.hotwordinsight.service;

import java.util.List;
import java.util.Map;

public interface ClusterService {

    Map<String, Object> runClustering(Long taskId);

    List<Map<String, Object>> getClusteringResult(Long taskId);

    Map<String, Object> getClusteringChartData(Long taskId);

    boolean clearClusteringData(Long taskId);

    Long getLatestTaskId();
}