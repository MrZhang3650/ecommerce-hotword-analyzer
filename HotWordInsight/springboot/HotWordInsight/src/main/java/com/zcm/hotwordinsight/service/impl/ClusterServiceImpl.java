package com.zcm.hotwordinsight.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zcm.hotwordinsight.entity.ClusterResult;
import com.zcm.hotwordinsight.entity.ClusterTask;
import com.zcm.hotwordinsight.entity.HotwordData;
import com.zcm.hotwordinsight.mapper.ClusterResultMapper;
import com.zcm.hotwordinsight.mapper.ClusterTaskMapper;
import com.zcm.hotwordinsight.mapper.HotwordDataMapper;
import com.zcm.hotwordinsight.service.ClusterService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.ml.clustering.CentroidCluster;
import org.apache.commons.math3.ml.clustering.DoublePoint;
import org.apache.commons.math3.ml.clustering.KMeansPlusPlusClusterer;
import org.apache.commons.math3.random.JDKRandomGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
public class ClusterServiceImpl implements ClusterService {

    private static final int DEFAULT_K = 4;
    private static final int MAX_ITERATIONS = 300;

    @Resource
    private HotwordDataMapper hotwordDataMapper;

    @Resource
    private ClusterTaskMapper clusterTaskMapper;

    @Resource
    private ClusterResultMapper clusterResultMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> runClustering(Long taskId) {
        Map<String, Object> result = new HashMap<>();

        ClusterTask task = clusterTaskMapper.selectById(taskId);
        if (task == null) {
            result.put("success", false);
            result.put("message", "任务不存在");
            return result;
        }

        LambdaQueryWrapper<HotwordData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HotwordData::getTaskId, taskId);
        List<HotwordData> dataList = hotwordDataMapper.selectList(wrapper);

        if (dataList == null || dataList.isEmpty()) {
            result.put("success", false);
            result.put("message", "该任务下没有热词数据");
            return result;
        }

        int k = Math.min(DEFAULT_K, dataList.size());
        if (dataList.size() < k) {
            result.put("success", false);
            result.put("message", "数据量不足，至少需要" + k + "条数据");
            return result;
        }

        log.info("开始聚类: taskId={}, 数据量={}, K={}", taskId, dataList.size(), k);

        List<double[]> rawFeatures = new ArrayList<>();
        for (HotwordData hd : dataList) {
            rawFeatures.add(new double[]{
                    hd.getProductCount() != null ? hd.getProductCount().doubleValue() : 0,
                    hd.getHeat() != null ? hd.getHeat().doubleValue() : 0
            });
        }

        double minCount = Double.MAX_VALUE, maxCount = Double.MIN_VALUE;
        double minHeat = Double.MAX_VALUE, maxHeat = Double.MIN_VALUE;
        for (double[] f : rawFeatures) {
            if (f[0] < minCount) minCount = f[0];
            if (f[0] > maxCount) maxCount = f[0];
            if (f[1] < minHeat) minHeat = f[1];
            if (f[1] > maxHeat) maxHeat = f[1];
        }

        if (maxCount == minCount) maxCount = minCount + 1;
        if (maxHeat == minHeat) maxHeat = minHeat + 1;

        List<double[]> normalized = new ArrayList<>();
        List<DoublePoint> points = new ArrayList<>();
        for (double[] f : rawFeatures) {
            double nx = (f[0] - minCount) / (maxCount - minCount);
            double ny = (f[1] - minHeat) / (maxHeat - minHeat);
            normalized.add(new double[]{nx, ny});
            points.add(new DoublePoint(new double[]{nx, ny}));
        }

        double sumCount = 0, sumHeat = 0;
        for (HotwordData hd : dataList) {
            sumCount += hd.getProductCount() != null ? hd.getProductCount() : 0;
            sumHeat += hd.getHeat() != null ? hd.getHeat() : 0;
        }
        double avgCompetition = sumCount / dataList.size();
        double avgOpportunity = sumHeat / dataList.size();

        JDKRandomGenerator random = new JDKRandomGenerator();
        random.setSeed(taskId);
        KMeansPlusPlusClusterer<DoublePoint> clusterer =
                new KMeansPlusPlusClusterer<>(k, MAX_ITERATIONS,
                        new org.apache.commons.math3.ml.distance.EuclideanDistance(),
                        random);
        List<CentroidCluster<DoublePoint>> clusters = clusterer.cluster(points);

        String[] labelMap = new String[k];
        // 按 y(机会) 和 x(竞争) 排序质心，确保各象限各得一个唯一标签
        List<Integer> sortedIndices = IntStream.range(0, k).boxed()
                .sorted((a, b) -> {
                    double[] ca = clusters.get(a).getCenter().getPoint();
                    double[] cb = clusters.get(b).getCenter().getPoint();
                    if (cb[1] != ca[1]) return Double.compare(cb[1], ca[1]); // y 降序
                    return Double.compare(ca[0], cb[0]);                     // x 升序
                })
                .collect(Collectors.toList());
        // sortedIndices[0]: 最高 y、最小 x → 蓝海
        // sortedIndices[1]: 最高 y、最大 x → 红海
        // sortedIndices[2]: 最低 y、最小 x → 小众
        // sortedIndices[3]: 最低 y、最大 x → 死海
        labelMap[sortedIndices.get(0)] = "蓝海";
        labelMap[sortedIndices.get(1)] = "红海";
        labelMap[sortedIndices.get(2)] = "小众";
        labelMap[sortedIndices.get(3)] = "死海";

        LambdaQueryWrapper<ClusterResult> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(ClusterResult::getTaskId, taskId);
        clusterResultMapper.delete(delWrapper);

        List<ClusterResult> results = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            for (DoublePoint p : clusters.get(i).getPoints()) {
                int idx = points.indexOf(p);
                HotwordData hd = dataList.get(idx);

                ClusterResult cr = new ClusterResult();
                cr.setTaskId(taskId);
                cr.setKeyword(hd.getKeyword());
                cr.setClusterId(i + 1);
                cr.setClusterLabel(labelMap[i]);
                cr.setHeat(hd.getHeat());
                cr.setProductCount(hd.getProductCount());
                cr.setXNormalized(normalized.get(idx)[0]);
                cr.setYNormalized(normalized.get(idx)[1]);
                cr.setProducts(hd.getProducts());
                cr.setCreateTime(new Date());
                results.add(cr);
            }
        }

        for (ClusterResult cr : results) {
            clusterResultMapper.insert(cr);
        }

        task.setTotalCount(dataList.size());
        task.setAvgCompetition(avgCompetition);
        task.setAvgOpportunity(avgOpportunity);
        task.setStatus(1);
        clusterTaskMapper.updateById(task);

        log.info("聚类完成: taskId={}, 结果数={}", taskId, results.size());

        result.put("success", true);
        result.put("message", "聚类完成");
        result.put("taskId", taskId);
        result.put("totalCount", dataList.size());
        result.put("clusterCount", k);
        result.put("avgCompetition", avgCompetition);
        result.put("avgOpportunity", avgOpportunity);

        List<Map<String, Object>> clusterInfos = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            Map<String, Object> m = new HashMap<>();
            m.put("clusterId", i + 1);
            m.put("label", labelMap[i]);
            m.put("size", clusters.get(i).getPoints().size());
            clusterInfos.add(m);
        }
        result.put("clusters", clusterInfos);

        return result;
    }

    @Override
    public List<Map<String, Object>> getClusteringResult(Long taskId) {
        LambdaQueryWrapper<ClusterResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClusterResult::getTaskId, taskId);
        wrapper.orderByAsc(ClusterResult::getClusterId).orderByAsc(ClusterResult::getId);
        List<ClusterResult> list = clusterResultMapper.selectList(wrapper);

        return list.stream().map(cr -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", cr.getId());
            m.put("taskId", cr.getTaskId());
            m.put("keyword", cr.getKeyword());
            m.put("clusterId", cr.getClusterId());
            m.put("clusterLabel", cr.getClusterLabel());
            m.put("strategyType", cr.getClusterLabel());
            m.put("heat", cr.getHeat());
            m.put("productCount", cr.getProductCount());
            m.put("xNormalized", cr.getXNormalized());
            m.put("yNormalized", cr.getYNormalized());
            m.put("products", cr.getProducts());
            m.put("mainProduct", firstMainProduct(cr.getProducts()));
            return m;
        }).collect(Collectors.toList());
    }

    /** products 字段为逗号分隔的商品名，取首个非空片段作为主要关联商品展示 */
    private static String firstMainProduct(String products) {
        if (products == null || products.isBlank()) {
            return null;
        }
        for (String part : products.split("[,，]")) {
            String t = part.trim();
            if (!t.isEmpty()) {
                return t;
            }
        }
        return null;
    }

    @Override
    public Map<String, Object> getClusteringChartData(Long taskId) {
        Map<String, Object> chartData = new HashMap<>();

        LambdaQueryWrapper<ClusterResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClusterResult::getTaskId, taskId);
        List<ClusterResult> all = clusterResultMapper.selectList(wrapper);

        Map<Integer, List<ClusterResult>> grouped = all.stream()
                .collect(Collectors.groupingBy(ClusterResult::getClusterId));

        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map.Entry<Integer, List<ClusterResult>> entry : grouped.entrySet()) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", entry.getValue().get(0).getClusterLabel());
            m.put("value", entry.getValue().size());
            pieData.add(m);
        }
        chartData.put("pieData", pieData);

        List<Map<String, Object>> barData = new ArrayList<>();
        for (Map.Entry<Integer, List<ClusterResult>> entry : grouped.entrySet()) {
            Map<String, Object> m = new HashMap<>();
            m.put("clusterId", entry.getKey());
            m.put("label", entry.getValue().get(0).getClusterLabel());
            m.put("size", entry.getValue().size());
            barData.add(m);
        }
        chartData.put("barData", barData);

        List<Map<String, Object>> scatterPoints = all.stream().map(cr -> {
            Map<String, Object> m = new HashMap<>();
            m.put("keyword", cr.getKeyword());
            m.put("x", cr.getXNormalized());
            m.put("y", cr.getYNormalized());
            m.put("clusterId", cr.getClusterId());
            m.put("clusterLabel", cr.getClusterLabel());
            m.put("heat", cr.getHeat());
            m.put("productCount", cr.getProductCount());
            return m;
        }).collect(Collectors.toList());
        chartData.put("scatterPoints", scatterPoints);

        ClusterTask task = clusterTaskMapper.selectById(taskId);
        if (task != null) {
            chartData.put("avgCompetition", task.getAvgCompetition());
            chartData.put("avgOpportunity", task.getAvgOpportunity());
        }

        chartData.put("totalCount", all.size());
        chartData.put("clusterCount", grouped.size());

        return chartData;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearClusteringData(Long taskId) {
        try {
            LambdaQueryWrapper<ClusterResult> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ClusterResult::getTaskId, taskId);
            clusterResultMapper.delete(wrapper);

            ClusterTask task = clusterTaskMapper.selectById(taskId);
            if (task != null) {
                task.setStatus(0);
                task.setTotalCount(null);
                task.setAvgCompetition(null);
                task.setAvgOpportunity(null);
                clusterTaskMapper.updateById(task);
            }
            return true;
        } catch (Exception e) {
            log.error("清空聚类数据失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Long getLatestTaskId() {
        LambdaQueryWrapper<ClusterTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ClusterTask::getId);
        wrapper.last("LIMIT 1");
        ClusterTask task = clusterTaskMapper.selectOne(wrapper);
        return task != null ? task.getId() : null;
    }
}