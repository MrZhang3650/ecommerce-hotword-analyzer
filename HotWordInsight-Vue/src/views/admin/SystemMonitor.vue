<template>
    <div class="admin-module">
        <!-- <div class="admin-module__head">
            <h2>系统监控模块</h2>
            <p class="admin-module__desc">
                <strong>设计思路：</strong>展示系统运行状态，如接口响应时间、数据量、在线人数、各服务健康状态，帮助管理员掌握负载与容量。
            </p>
            <div class="admin-module__impl">
                <div class="admin-module__impl-title">实现步骤</div>
                <ol>
                    <li>采集层：APM/网关日志统计接口延迟与错误率；业务库统计记录量级。</li>
                    <li>会话或心跳统计在线人数；各微服务注册中心拉取健康检查。</li>
                    <li>管理端仪表盘聚合展示，支持时间粒度切换。</li>
                    <li>超阈值触发告警（邮件/企业微信等，由运维侧配置）。</li>
                </ol>
            </div>
        </div> -->

        <el-row :gutter="16" class="stat-row">
            <el-col :xs="24" :sm="12" :lg="6">
                <el-card shadow="hover" class="stat-card">
                    <el-statistic title="接口平均响应 (ms)" :value="latencyMs" />
                    <div class="stat-sub">近 5 分钟 P95</div>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
                <el-card shadow="hover" class="stat-card">
                    <el-statistic title="数据记录总量" :value="totalRecords" />
                    <div class="stat-sub">热词+商品+结果表</div>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
                <el-card shadow="hover" class="stat-card">
                    <el-statistic title="当前在线人数" :value="onlineUsers" />
                    <div class="stat-sub">演示数据</div>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
                <el-card shadow="hover" class="stat-card">
                    <div class="service-title">核心服务</div>
                    <div v-for="s in services" :key="s.name" class="service-line">
                        <span>{{ s.name }}</span>
                        <el-tag :type="s.ok ? 'success' : 'danger'" size="small">{{ s.ok ? '正常' : '异常' }}</el-tag>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <el-card shadow="never" class="chart-wrap">
            <template #header>接口响应趋势（演示）</template>
            <div ref="lineRef" class="line-chart" />
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

const latencyMs = ref(118)
const totalRecords = ref(128_400)
const onlineUsers = ref(24)

const services = [
    { name: 'API 网关', ok: true },
    { name: '采集服务', ok: true },
    { name: '算法任务', ok: true },
    { name: '对象存储', ok: true },
]

const lineRef = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null

function initLine() {
    if (!lineRef.value) return
    chart = echarts.init(lineRef.value)
    chart.setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: ['-25m', '-20m', '-15m', '-10m', '-5m', '现在'] },
        yAxis: { type: 'value', name: 'ms' },
        series: [{ name: 'P95 延迟', type: 'line', smooth: true, data: [132, 125, 140, 118, 122, 118], areaStyle: { opacity: 0.12 } }],
    })
}

function resize() {
    chart?.resize()
}

onMounted(() => {
    nextTick(() => initLine())
    window.addEventListener('resize', resize)
})

onUnmounted(() => {
    window.removeEventListener('resize', resize)
    chart?.dispose()
    chart = null
})
</script>

<style lang="less" scoped>
.admin-module {
    padding: 4px 2px;
}
.admin-module__head h2 {
    margin: 0 0 8px;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
}
.admin-module__desc {
    margin: 0 0 12px;
    font-size: 14px;
    color: #606266;
    line-height: 1.65;
}
.admin-module__impl {
    margin-bottom: 16px;
    padding: 12px 14px;
    background: #f5f7fa;
    border-radius: 8px;
    font-size: 13px;
    color: #606266;
    line-height: 1.65;
}
.admin-module__impl-title {
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}
.admin-module__impl ol {
    margin: 0;
    padding-left: 1.25rem;
}
.stat-row {
    margin-bottom: 16px;
}
.stat-card {
    margin-bottom: 16px;
    border-radius: 8px;
}
.stat-sub {
    margin-top: 8px;
    font-size: 12px;
    color: #909399;
}
.service-title {
    font-weight: 600;
    margin-bottom: 10px;
    color: #303133;
}
.service-line {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 6px 0;
    font-size: 14px;
    color: #606266;
    border-bottom: 1px solid #ebeef5;
}
.service-line:last-child {
    border-bottom: none;
}
.chart-wrap {
    border-radius: 8px;
}
.line-chart {
    width: 100%;
    height: 300px;
}
</style>
