<template>
    <div class="user-module">
        <div class="user-module__head">
            <h2>可视化展示模块</h2>
            <p class="user-module__desc">
                <strong>设计思路：</strong>以 ECharts 等图表组件直观呈现数据分布、聚类效果与关联关系，辅助理解与汇报。
            </p>
            <div class="user-module__impl">
                <div class="user-module__impl-title">实现步骤</div>
                <ol>
                    <li>从后端接口获取聚合后的指标（热度、簇占比、关联 TopN 等）。</li>
                    <li>按主题划分图表卡片，统一配色与图例交互。</li>
                    <li>支持联动筛选（时间范围、类目），图表随查询参数刷新。</li>
                    <li>大屏或导出场景可接截图/报表服务（可选）。</li>
                </ol>
            </div>
        </div>

        <el-row :gutter="16">
            <el-col :xs="24" :lg="14">
                <el-card shadow="never" class="chart-card">
                    <template #header>数据分布 · 热词热度</template>
                    <div ref="heatChartRef" class="chart-box" />
                </el-card>
            </el-col>
            <el-col :xs="24" :lg="10">
                <el-card shadow="never" class="chart-card">
                    <template #header>聚类效果 · 簇占比</template>
                    <div ref="clusterChartRef" class="chart-box chart-box--pie" />
                </el-card>
            </el-col>
        </el-row>
        <el-row :gutter="16">
            <el-col :span="24">
                <el-card shadow="never" class="chart-card">
                    <template #header>关联关系 · 规则强度 Top</template>
                    <div ref="assocChartRef" class="chart-box chart-box--assoc" />
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

const heatChartRef = ref<HTMLDivElement | null>(null)
const clusterChartRef = ref<HTMLDivElement | null>(null)
const assocChartRef = ref<HTMLDivElement | null>(null)
let heatChart: echarts.ECharts | null = null
let clusterChart: echarts.ECharts | null = null
let assocChart: echarts.ECharts | null = null

function initCharts() {
    if (heatChartRef.value) {
        heatChart = echarts.init(heatChartRef.value)
        heatChart.setOption({
            tooltip: { trigger: 'axis' },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: {
                type: 'category',
                data: ['露营', '咖啡', '瑜伽', '电竞', '烘焙', '徒步', '理财'],
                axisLabel: { rotate: 30 },
            },
            yAxis: { type: 'value', name: '热度' },
            series: [
                {
                    name: '热度指数',
                    type: 'bar',
                    data: [92, 88, 76, 95, 71, 83, 79],
                    itemStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: '#409eff' },
                            { offset: 1, color: '#79bbff' },
                        ]),
                    },
                },
            ],
        })
    }
    if (clusterChartRef.value) {
        clusterChart = echarts.init(clusterChartRef.value)
        clusterChart.setOption({
            tooltip: { trigger: 'item' },
            legend: { bottom: 0 },
            series: [
                {
                    name: '聚类',
                    type: 'pie',
                    radius: ['40%', '68%'],
                    avoidLabelOverlap: true,
                    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
                    label: { formatter: '{b}\n{d}%' },
                    data: [
                        { value: 28, name: '簇 1' },
                        { value: 22, name: '簇 2' },
                        { value: 24, name: '簇 3' },
                        { value: 26, name: '簇 4' },
                    ],
                },
            ],
        })
    }
    if (assocChartRef.value) {
        assocChart = echarts.init(assocChartRef.value)
        assocChart.setOption({
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
            xAxis: { type: 'value', name: '关联强度', max: 100 },
            yAxis: {
                type: 'category',
                data: ['瑜伽→瑜伽垫', '露营→烤炉', '咖啡→手冲壶', '电竞→机械键盘', '烘焙→烤箱'],
                inverse: true,
            },
            series: [
                {
                    name: '强度',
                    type: 'bar',
                    data: [88, 82, 76, 91, 73],
                    itemStyle: { color: '#67c23a', borderRadius: [0, 4, 4, 0] },
                },
            ],
        })
    }
}

function resizeCharts() {
    heatChart?.resize()
    clusterChart?.resize()
    assocChart?.resize()
}

onMounted(() => {
    nextTick(() => {
        initCharts()
    })
    window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
    window.removeEventListener('resize', resizeCharts)
    heatChart?.dispose()
    clusterChart?.dispose()
    assocChart?.dispose()
    heatChart = null
    clusterChart = null
    assocChart = null
})
</script>

<style lang="less" scoped>
.user-module {
    padding: 4px 2px;
}
.user-module__head h2 {
    margin: 0 0 8px;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
}
.user-module__desc {
    margin: 0 0 12px;
    font-size: 14px;
    color: #606266;
    line-height: 1.65;
}
.user-module__impl {
    margin-bottom: 16px;
    padding: 12px 14px;
    background: #f5f7fa;
    border-radius: 8px;
    font-size: 13px;
    color: #606266;
    line-height: 1.65;
}
.user-module__impl-title {
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}
.user-module__impl ol {
    margin: 0;
    padding-left: 1.25rem;
}
.chart-card {
    border-radius: 8px;
    margin-bottom: 16px;
}
.chart-box {
    width: 100%;
    height: 360px;
}
.chart-box--pie {
    height: 380px;
}
.chart-box--assoc {
    height: 320px;
}
</style>
