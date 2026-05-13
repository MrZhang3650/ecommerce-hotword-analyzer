<template>
    <div class="user-module">
        <el-card shadow="never" class="user-module__card">
            <div class="visual-config">
    
                <div class="visual-config__actions">

                    <el-dropdown>
                        <el-button size="small">
                            <el-icon><Download /></el-icon>
                            导出
                            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                        </el-button>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="exportAllCharts">导出所有图表</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('clusterPie')">导出聚类分布图</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('clusterScatter')">导出战略象限图</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('pie')">导出热词来源平台分布</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('bar')">导出热词词频TOP10</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('line')">导出热词来源分布</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('wordCloud')">导出词云图</el-dropdown-item>
                                <el-dropdown-item @click="exportChart('radar')">导出热词来源对比</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </div>

            <div class="section-title">聚类概览</div>
            <el-row :gutter="20" class="overview-row">
                <el-col :xs="24" :md="12">
                    <div class="stat-card stat-card--full">
                        <div class="stat-card__title">聚类分布</div>
                        <div v-if="clusterDistribution.length" class="cluster-tags">
                            <el-tag
                                v-for="item in clusterDistribution"
                                :key="item.clusterId"
                                effect="dark"
                                :color="getClusterColor(item.label, item.clusterId)"
                                size="large"
                                class="cluster-tag"
                            >
                                {{ item.label }}: {{ formatAbbrevNumber(item.count) }} 条 ({{ item.percentage }}%)
                            </el-tag>
                        </div>
                        <el-empty v-else description="暂无聚类分布数据" :image-size="72" />
                    </div>
                </el-col>
                <el-col :xs="24" :md="12">
                    <div class="stat-card stat-card--full">
                        <div class="stat-card__title">聚类占比</div>
                        <template v-if="clusterDistribution.length">
                            <div
                                v-for="item in clusterDistribution"
                                :key="item.clusterId"
                                class="cluster-percentage"
                            >
                                <div class="cluster-percentage__label">
                                    <span class="cluster-percentage__name">{{ item.label }}</span>
                                    <span class="cluster-percentage__value">{{ item.percentage }}%</span>
                                </div>
                                <el-progress
                                    :percentage="Number(item.percentage)"
                                    :color="getClusterColor(item.label, item.clusterId)"
                                    :stroke-width="10"
                                />
                            </div>
                        </template>
                        <el-empty v-else description="暂无占比数据" :image-size="72" />
                    </div>
                </el-col>
            </el-row>

            <el-row :gutter="20" class="overview-row overview-row--charts">
                <el-col :xs="24" :md="12">
                    <div class="stat-card stat-card--full">
                        <div class="chart-card__header">
                            <div class="stat-card__title">聚类分布图</div>
                            <el-button size="small" @click="exportChart('clusterPie')">
                                <el-icon><Download /></el-icon>
                            </el-button>
                        </div>
                        <div ref="clusterPieRef" class="chart chart--tall"></div>
                    </div>
                </el-col>
                <el-col :xs="24" :md="12">
                    <div class="stat-card stat-card--full">
                        <div class="chart-card__header">
                            <div class="stat-card__title">热词战略象限图</div>
                            <el-button size="small" @click="exportChart('clusterScatter')">
                                <el-icon><Download /></el-icon>
                            </el-button>
                        </div>
                        <div ref="scatterChartRef" class="chart chart--tall"></div>
                        <p class="scatter-hint">
                            X：竞争强度（关联商品数）；Y：机会指数（热度）；气泡大小：热度；虚线：全体样本均值。图例按战略类型分组，可缩放拖拽查看。
                        </p>
                    </div>
                </el-col>
            </el-row>

            <div class="section-title section-title--spaced">热词多维分析</div>
            <p class="section-sub">以下五项图表数据均从 <strong>cluster_result</strong> 聚合；「来源」指战略类型（蓝海 / 红海 / 小众 / 死海）。</p>

            <div class="charts-container">
                <div class="chart-card">
                    <div class="chart-card__header">
                        <div class="chart-card__title">热词来源平台分布</div>
                        <el-button size="small" @click="exportChart('pie')">
                            <el-icon><Download /></el-icon>
                        </el-button>
                    </div>
                    <div ref="pieChartRef" class="chart"></div>
                </div>

                <div class="chart-card">
                    <div class="chart-card__header">
                        <div class="chart-card__title">热词词频 TOP10</div>
                        <el-button size="small" @click="exportChart('bar')">
                            <el-icon><Download /></el-icon>
                        </el-button>
                    </div>
                    <div ref="barChartRef" class="chart"></div>
                </div>

                <div class="chart-card">
                    <div class="chart-card__header">
                        <div class="chart-card__title">热词来源分布</div>
                        <el-button size="small" @click="exportChart('line')">
                            <el-icon><Download /></el-icon>
                        </el-button>
                    </div>
                    <div ref="lineChartRef" class="chart"></div>
                </div>

                <div class="chart-card">
                    <div class="chart-card__header">
                        <div class="chart-card__title">热词词频分布</div>
                        <el-button size="small" @click="exportChart('wordCloud')">
                            <el-icon><Download /></el-icon>
                        </el-button>
                    </div>
                    <div ref="wordCloudRef" class="chart"></div>
                </div>

                <div class="chart-card">
                    <div class="chart-card__header">
                        <div class="chart-card__title">热词来源对比</div>
                        <el-button size="small" @click="exportChart('radar')">
                            <el-icon><Download /></el-icon>
                        </el-button>
                    </div>
                    <div ref="radarChartRef" class="chart"></div>
                </div>
            </div>
        </el-card>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Download, ArrowDown } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { clusterApi } from '@/api/cluster-api'
import { unwrapResponsePayload } from '@/utils/response'
import type { ChartData } from '@/api/visual-api'
import {
    STRATEGY_ORDER,
    resolveStrategyLabel,
    getClusterColor,
    formatAbbrevNumber,
    mapHeatToSymbolSize,
    type ClusterScatterPoint
} from '@/utils/cluster-visual'

const loading = ref(false)

const clusterDistribution = ref<
    Array<{ clusterId: number; label: string; count: number; percentage: number }>
>([])
const scatterPoints = ref<ClusterScatterPoint[]>([])
const avgCompetition = ref(0)
const avgOpportunity = ref(0)
const resultRows = ref<Record<string, unknown>[]>([])

const clusterPieRef = ref<HTMLElement>()
const scatterChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const barChartRef = ref<HTMLElement>()
const lineChartRef = ref<HTMLElement>()
const wordCloudRef = ref<HTMLElement>()
const radarChartRef = ref<HTMLElement>()

let clusterPieInstance: echarts.ECharts | null = null
let scatterChartInstance: echarts.ECharts | null = null
let pieChartInstance: echarts.ECharts | null = null
let barChartInstance: echarts.ECharts | null = null
let lineChartInstance: echarts.ECharts | null = null
let wordCloudInstance: echarts.ECharts | null = null
let radarChartInstance: echarts.ECharts | null = null

function rowStrategyLabel(row: Record<string, unknown>): string {
    if (row.clusterLabel) return String(row.clusterLabel)
    if (row.strategyType) return String(row.strategyType)
    return resolveStrategyLabel(undefined, Number(row.clusterId ?? 0))
}

function buildDistributionFromRows(rows: Record<string, unknown>[]) {
    if (!rows.length) return []
    const total = rows.length
    const acc = new Map<number, { clusterId: number; label: string; count: number }>()
    for (const row of rows) {
        const cid = Number(row.clusterId ?? 0)
        const lab = rowStrategyLabel(row)
        const cur = acc.get(cid)
        if (cur) cur.count += 1
        else acc.set(cid, { clusterId: cid, label: lab, count: 1 })
    }
    return [...acc.values()]
        .map(item => ({
            ...item,
            percentage: total ? Number(((item.count / total) * 100).toFixed(1)) : 0
        }))
        .sort((a, b) => (STRATEGY_ORDER[a.label] ?? 99) - (STRATEGY_ORDER[b.label] ?? 99))
}

function buildScatterFromRows(rows: Record<string, unknown>[]): ClusterScatterPoint[] {
    return rows.map(row => ({
        keyword: String(row.keyword ?? ''),
        x: Number(row.productCount ?? 0),
        y: Number(row.heat ?? row.heatValue ?? 0),
        clusterId: Number(row.clusterId ?? 0),
        label: resolveStrategyLabel(
            String(row.clusterLabel ?? row.strategyType ?? ''),
            Number(row.clusterId ?? 0)
        ),
        heat: Number(row.heat ?? row.heatValue ?? 0),
        productCount: Number(row.productCount ?? 0)
    }))
}

async function loadClusterOverview() {
    const resp = await clusterApi.getChartData()
    const payload = unwrapResponsePayload(resp)
    if (!(payload && (payload.code === 200 || payload.code === '200'))) {
        return
    }
    const data = (payload.data || {}) as Record<string, unknown>
    const totalCount = Number(data.totalCount ?? 0)
    const barSource = Array.isArray(data.barData) ? data.barData : []
    const dist = barSource
        .filter((item: Record<string, unknown>) => item.clusterId != null)
        .map((item: Record<string, unknown>) => ({
            clusterId: Number(item.clusterId),
            label: resolveStrategyLabel(
                item.label != null ? String(item.label) : undefined,
                Number(item.clusterId)
            ),
            count: Number(item.size ?? 0),
            percentage:
                totalCount > 0 && item.size
                    ? Number(((Number(item.size) / totalCount) * 100).toFixed(1))
                    : 0
        }))
        .sort(
            (a: { label: string }, b: { label: string }) =>
                (STRATEGY_ORDER[a.label] ?? 99) - (STRATEGY_ORDER[b.label] ?? 99)
        )

    clusterDistribution.value = dist

    scatterPoints.value = ((data.scatterPoints as unknown[]) || []).map((p: Record<string, unknown>) => ({
        keyword: String(p.keyword ?? ''),
        x: Number(p.x ?? 0),
        y: Number(p.y ?? 0),
        clusterId: Number(p.clusterId ?? 0),
        label: resolveStrategyLabel(String(p.clusterLabel ?? ''), Number(p.clusterId ?? 0)),
        heat: Number(p.heat ?? 0),
        productCount: Number(p.productCount ?? 0)
    }))

    avgCompetition.value = Number(data.avgCompetition ?? 0)
    avgOpportunity.value = Number(data.avgOpportunity ?? 0)
}

async function loadResultRows() {
    const resp = await clusterApi.getResult()
    const payload = unwrapResponsePayload(resp)
    if (payload && (payload.code === 200 || payload.code === '200')) {
        const data = payload.data
        resultRows.value = Array.isArray(data) ? (data as Record<string, unknown>[]) : []
    } else {
        resultRows.value = []
    }
}

async function refreshAllCharts() {
    loading.value = true
    try {
        await Promise.all([loadClusterOverview(), loadResultRows()])
        const rows = resultRows.value
        if (!clusterDistribution.value.length && rows.length) {
            clusterDistribution.value = buildDistributionFromRows(rows)
        }
        if (!scatterPoints.value.length && rows.length) {
            const pts = buildScatterFromRows(rows)
            scatterPoints.value = pts
            const xs = pts.map(p => p.x).filter(Number.isFinite)
            const ys = pts.map(p => p.y).filter(Number.isFinite)
            if (xs.length) avgCompetition.value = xs.reduce((a, b) => a + b, 0) / xs.length
            if (ys.length) avgOpportunity.value = ys.reduce((a, b) => a + b, 0) / ys.length
        }
        await nextTick()
        renderClusterPie()
        renderScatterChart()
        renderResultCharts()
    } catch (e) {
        console.error('刷新图表失败', e)
        ElMessage.error('刷新图表失败')
    } finally {
        loading.value = false
    }
}

function renderClusterPie() {
    if (!clusterPieRef.value) return
    if (!clusterPieInstance) clusterPieInstance = echarts.init(clusterPieRef.value)
    if (!clusterDistribution.value.length) {
        clusterPieInstance.clear()
        return
    }
    const data = clusterDistribution.value.map(item => ({
        name: item.label,
        value: item.count,
        itemStyle: { color: getClusterColor(item.label, item.clusterId) }
    }))
    clusterPieInstance.setOption({
        title: { text: '战略类型分布', left: 'center', textStyle: { fontSize: 14 } },
        tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)' },
        legend: {
            orient: 'vertical',
            left: 'left',
            data: clusterDistribution.value.map(item => item.label)
        },
        series: [
            {
                name: '战略类型',
                type: 'pie',
                radius: ['36%', '62%'],
                center: ['52%', '52%'],
                data,
                emphasis: {
                    itemStyle: {
                        shadowBlur: 10,
                        shadowOffsetX: 0,
                        shadowColor: 'rgba(0, 0, 0, 0.5)'
                    }
                }
            }
        ]
    })
}

function renderScatterChart() {
    if (!scatterChartRef.value) return
    if (!scatterChartInstance) scatterChartInstance = echarts.init(scatterChartRef.value)

    const points = scatterPoints.value
    if (!points.length) {
        scatterChartInstance.clear()
        return
    }

    const heats = points.map(p => p.heat).filter(Number.isFinite)
    const minH = heats.length ? Math.min(...heats) : 0
    const maxH = heats.length ? Math.max(...heats) : 0

    const byLabel = new Map<string, ClusterScatterPoint[]>()
    for (const p of points) {
        const k = p.label || '其他'
        if (!byLabel.has(k)) byLabel.set(k, [])
        byLabel.get(k)!.push(p)
    }

    const markLineData: NonNullable<echarts.MarkLineComponentOption['data']> = []
    if (Number.isFinite(avgCompetition.value)) {
        markLineData.push({ xAxis: avgCompetition.value, name: '平均竞争强度' })
    }
    if (Number.isFinite(avgOpportunity.value)) {
        markLineData.push({ yAxis: avgOpportunity.value, name: '平均机会指数' })
    }

    const orderedLabels = [...byLabel.keys()].sort(
        (a, b) => (STRATEGY_ORDER[a] ?? 99) - (STRATEGY_ORDER[b] ?? 99)
    )

    const series: echarts.SeriesOption[] = orderedLabels.map((name, idx) => {
        const pts = byLabel.get(name)!
        const color = getClusterColor(name, pts[0]?.clusterId)
        return {
            name,
            type: 'scatter',
            data: pts.map(p => ({
                value: [p.x, p.y, p.heat, p.productCount, p.keyword, p.label, p.clusterId] as (
                    | number
                    | string
                )[],
                itemStyle: { color }
            })),
            symbolSize(_val: unknown, params: unknown) {
                const p = params as { data?: { value?: (number | string)[] } }
                const v = p.data?.value
                const heat = Array.isArray(v) ? Number(v[2]) : 0
                return mapHeatToSymbolSize(heat, minH, maxH)
            },
            emphasis: { focus: 'series' },
            markLine:
                idx === 0 && markLineData.length
                    ? {
                          silent: true,
                          symbol: 'none',
                          lineStyle: { type: 'dashed', color: '#909399', width: 1 },
                          label: { color: '#606266', fontSize: 11 },
                          data: markLineData
                      }
                    : undefined
        }
    })

    scatterChartInstance.setOption(
        {
            grid: { left: 56, right: 28, top: 48, bottom: 72 },
            legend: {
                type: 'scroll',
                bottom: 4,
                data: orderedLabels
            },
            dataZoom: [
                { type: 'inside', xAxisIndex: 0, filterMode: 'none' },
                { type: 'inside', yAxisIndex: 0, filterMode: 'none' },
                { type: 'slider', bottom: 36, height: 18, xAxisIndex: 0 }
            ],
            tooltip: {
                trigger: 'item',
                formatter(params: unknown) {
                    const p = params as { seriesName?: string; data?: { value?: (number | string)[] } }
                    const v = p.data?.value
                    if (!Array.isArray(v)) return ''
                    const [x, y, heat, prod, kw] = v
                    return [
                        `<b>${kw || '—'}</b>`,
                        `战略类型：${p.seriesName || String(v[5] ?? '—')}`,
                        `竞争强度（关联商品数）：${x ?? '—'}`,
                        `机会指数（热度）：${y ?? '—'}`,
                        `热度（原始）：${heat ?? '—'}`,
                        `关联商品数：${prod ?? '—'}`
                    ].join('<br/>')
                }
            },
            xAxis: {
                type: 'value',
                name: '竞争强度（关联商品数）',
                nameLocation: 'middle',
                nameGap: 28,
                scale: true,
                splitLine: { lineStyle: { type: 'dashed' } }
            },
            yAxis: {
                type: 'value',
                name: '机会指数（热度值）',
                nameLocation: 'middle',
                nameGap: 44,
                scale: true,
                splitLine: { lineStyle: { type: 'dashed' } }
            },
            graphic: [
                {
                    type: 'text',
                    left: '10%',
                    top: '14%',
                    style: {
                        text: '高机会 · 低竞争',
                        fill: '#909399',
                        fontSize: 11
                    }
                },
                {
                    type: 'text',
                    right: '12%',
                    top: '14%',
                    style: { text: '高机会 · 高竞争', fill: '#909399', fontSize: 11 }
                },
                {
                    type: 'text',
                    left: '10%',
                    bottom: '22%',
                    style: { text: '低机会 · 低竞争', fill: '#909399', fontSize: 11 }
                },
                {
                    type: 'text',
                    right: '12%',
                    bottom: '22%',
                    style: { text: '低机会 · 高竞争', fill: '#909399', fontSize: 11 }
                }
            ],
            series
        },
        { notMerge: true }
    )
}

/** 基于 cluster_result 行构造「战略类型 → 数量」饼/雷达/折线共用数据 */
function strategyCountsFromRows(): ChartData[] {
    const rows = resultRows.value
    const map = new Map<string, { name: string; value: number }>()
    for (const row of rows) {
        const name = rowStrategyLabel(row)
        const cur = map.get(name)
        if (cur) cur.value += 1
        else map.set(name, { name, value: 1 })
    }
    return [...map.values()].sort(
        (a, b) => (STRATEGY_ORDER[a.name] ?? 99) - (STRATEGY_ORDER[b.name] ?? 99)
    )
}

async function renderResultCharts() {
    const rows = resultRows.value
    const strategyPie = strategyCountsFromRows()

    if (pieChartRef.value) {
        if (!pieChartInstance) pieChartInstance = echarts.init(pieChartRef.value)
        if (!strategyPie.length) pieChartInstance.clear()
        else {
            pieChartInstance.setOption({
                title: {
                    text: '热词来源平台分布',
                    subtext: '按战略类型统计 cluster_result',
                    left: 'center',
                    textStyle: { fontSize: 14 }
                },
                tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
                legend: {
                    orient: 'vertical',
                    left: 'left',
                    data: strategyPie.map(d => d.name)
                },
                series: [
                    {
                        type: 'pie',
                        radius: '58%',
                        center: ['55%', '52%'],
                        data: strategyPie.map(d => ({
                            name: d.name,
                            value: d.value,
                            itemStyle: { color: getClusterColor(d.name) }
                        }))
                    }
                ]
            })
        }
    }

    if (barChartRef.value) {
        if (!barChartInstance) barChartInstance = echarts.init(barChartRef.value)
        const sorted = [...rows]
            .map(r => ({
                name: String(r.keyword ?? ''),
                heat: Number(r.heat ?? r.heatValue ?? 0)
            }))
            .filter(d => d.name)
            .sort((a, b) => b.heat - a.heat)
            .slice(0, 10)
        if (!sorted.length) barChartInstance.clear()
        else {
            barChartInstance.setOption({
                title: { text: '热词词频 TOP10', subtext: '按热度 cluster_result', left: 'center' },
                tooltip: { trigger: 'axis' },
                grid: { left: '3%', right: '4%', bottom: '18%', containLabel: true },
                xAxis: {
                    type: 'category',
                    data: sorted.map(d => d.name),
                    axisLabel: { rotate: 40, interval: 0, fontSize: 11 }
                },
                yAxis: { type: 'value', name: '热度' },
                series: [
                    {
                        name: '热度',
                        type: 'bar',
                        data: sorted.map(d => d.heat),
                        itemStyle: {
                            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                                { offset: 0, color: '#409eff' },
                                { offset: 1, color: '#69c0ff' }
                            ])
                        },
                        label: { show: true, position: 'top' }
                    }
                ]
            })
        }
    }

    if (lineChartRef.value) {
        if (!lineChartInstance) lineChartInstance = echarts.init(lineChartRef.value)
        if (!strategyPie.length) lineChartInstance.clear()
        else {
            lineChartInstance.setOption({
                title: { text: '热词来源分布', subtext: '各战略类型热词数量', left: 'center' },
                tooltip: { trigger: 'axis' },
                grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
                xAxis: { type: 'category', boundaryGap: false, data: strategyPie.map(d => d.name) },
                yAxis: { type: 'value', name: '条数' },
                series: [
                    {
                        name: '条数',
                        type: 'line',
                        data: strategyPie.map(d => d.value),
                        smooth: true,
                        areaStyle: {
                            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                                { offset: 0, color: 'rgba(64, 158, 255, 0.45)' },
                                { offset: 1, color: 'rgba(64, 158, 255, 0.08)' }
                            ])
                        },
                        lineStyle: { color: '#409eff' },
                        itemStyle: { color: '#409eff' }
                    }
                ]
            })
        }
    }

    if (wordCloudRef.value) {
        if (!wordCloudInstance) wordCloudInstance = echarts.init(wordCloudRef.value)
        const wcData = rows
            .map(r => ({
                name: String(r.keyword ?? ''),
                value: Math.max(1, Number(r.heat ?? r.heatValue ?? 1))
            }))
            .filter(d => d.name)
        if (!wcData.length) wordCloudInstance.clear()
        else {
            wordCloudInstance.setOption({
                title: { text: '热词词频分布', subtext: '词大小 ∝ 热度 cluster_result', left: 'center' },
                tooltip: {},
                series: [
                    {
                        type: 'wordCloud',
                        shape: 'circle',
                        left: 'center',
                        top: 'center',
                        width: '90%',
                        height: '88%',
                        sizeRange: [14, 56],
                        rotationRange: [-45, 45],
                        rotationStep: 45,
                        gridSize: 8,
                        drawOutOfBound: false,
                        textStyle: {
                            fontFamily: 'sans-serif',
                            fontWeight: 'bold',
                            color() {
                                return (
                                    'rgb(' +
                                    [
                                        Math.round(Math.random() * 160),
                                        Math.round(Math.random() * 160),
                                        Math.round(Math.random() * 255)
                                    ].join(',') +
                                    ')'
                                )
                            }
                        },
                        emphasis: {
                            focus: 'self',
                            textStyle: { shadowBlur: 10, shadowColor: '#333' }
                        },
                        data: wcData
                    }
                ]
            })
        }
    }

    if (radarChartRef.value) {
        if (!radarChartInstance) radarChartInstance = echarts.init(radarChartRef.value)
        if (!strategyPie.length) radarChartInstance.clear()
        else {
            const values = strategyPie.map(d => d.value)
            const vmax = Math.max(...values, 1) * 1.2
            radarChartInstance.setOption({
                title: { text: '热词来源对比', subtext: '各战略类型数量对比', left: 'center' },
                tooltip: {},
                radar: {
                    indicator: strategyPie.map(d => ({ name: d.name, max: vmax }))
                },
                series: [
                    {
                        type: 'radar',
                        data: [
                            {
                                value: values,
                                name: 'cluster_result',
                                areaStyle: { color: 'rgba(64, 158, 255, 0.22)' },
                                lineStyle: { color: '#409eff' },
                                itemStyle: { color: '#409eff' }
                            }
                        ]
                    }
                ]
            })
        }
    }
}

function exportChart(type: string) {
    let chartInstance: echarts.ECharts | null = null
    let filename = ''

    switch (type) {
        case 'clusterPie':
            chartInstance = clusterPieInstance
            filename = '聚类分布图'
            break
        case 'clusterScatter':
            chartInstance = scatterChartInstance
            filename = '热词战略象限图'
            break
        case 'pie':
            chartInstance = pieChartInstance
            filename = '热词来源平台分布_cluster_result'
            break
        case 'bar':
            chartInstance = barChartInstance
            filename = '热词词频TOP10_cluster_result'
            break
        case 'line':
            chartInstance = lineChartInstance
            filename = '热词来源分布_cluster_result'
            break
        case 'wordCloud':
            chartInstance = wordCloudInstance
            filename = '热词词频分布_cluster_result'
            break
        case 'radar':
            chartInstance = radarChartInstance
            filename = '热词来源对比_cluster_result'
            break
        default:
            return
    }

    if (chartInstance) {
        try {
            const dataURL = chartInstance.getDataURL({ pixelRatio: 2, backgroundColor: '#fff' })
            const link = document.createElement('a')
            link.download = `${filename}.png`
            link.href = dataURL
            link.click()
            ElMessage.success('导出成功')
        } catch (e) {
            console.error('导出失败', e)
            ElMessage.error('导出失败')
        }
    }
}

async function exportAllCharts() {
    const types = [
        'clusterPie',
        'clusterScatter',
        'pie',
        'bar',
        'line',
        'wordCloud',
        'radar'
    ]
    for (const type of types) {
        exportChart(type)
        await new Promise(resolve => setTimeout(resolve, 400))
    }
}

function resizeCharts() {
    clusterPieInstance?.resize()
    scatterChartInstance?.resize()
    pieChartInstance?.resize()
    barChartInstance?.resize()
    lineChartInstance?.resize()
    wordCloudInstance?.resize()
    radarChartInstance?.resize()
}

onMounted(() => {
    refreshAllCharts()
    window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
    window.removeEventListener('resize', resizeCharts)
    clusterPieInstance?.dispose()
    scatterChartInstance?.dispose()
    pieChartInstance?.dispose()
    barChartInstance?.dispose()
    lineChartInstance?.dispose()
    wordCloudInstance?.dispose()
    radarChartInstance?.dispose()
    clusterPieInstance = null
    scatterChartInstance = null
    pieChartInstance = null
    barChartInstance = null
    lineChartInstance = null
    wordCloudInstance = null
    radarChartInstance = null
})
</script>

<style scoped>
.visual-config {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    align-items: flex-start;
    justify-content: space-between;
    margin-bottom: 8px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
}
.visual-config__hint {
    flex: 1;
    min-width: 220px;
    margin: 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.55;
}
.visual-config__actions {
    display: flex;
    gap: 10px;
    flex-shrink: 0;
}

.section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin: 16px 0 12px;
}
.section-title--spaced {
    margin-top: 28px;
}
.section-sub {
    margin: -6px 0 16px;
    font-size: 12px;
    color: #909399;
    line-height: 1.5;
}

.overview-row {
    margin-bottom: 8px;
}
.overview-row--charts {
    margin-top: 16px;
}

.stat-card {
    background: #fff;
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 16px 18px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}
.stat-card--full {
    text-align: left;
    height: 100%;
}
.stat-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

.cluster-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}
.cluster-tag {
    margin: 4px 0;
}

.cluster-percentage {
    margin-bottom: 12px;
}
.cluster-percentage:last-child {
    margin-bottom: 0;
}
.cluster-percentage__label {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
}
.cluster-percentage__name {
    font-size: 14px;
    color: #303133;
}
.cluster-percentage__value {
    font-size: 14px;
    font-weight: 600;
    color: #409eff;
}

.chart-card__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
}

.chart {
    width: 100%;
    height: 300px;
}
.chart--tall {
    height: 360px;
}

.scatter-hint {
    margin: 8px 0 0;
    font-size: 12px;
    color: #909399;
    line-height: 1.5;
}

.charts-container {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
    gap: 20px;
}
.chart-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 20px;
}
.chart-card .chart-card__header {
    margin-bottom: 12px;
}
.chart-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
}

@media (max-width: 768px) {
    .charts-container {
        grid-template-columns: 1fr;
    }
    .chart,
    .chart--tall {
        height: 280px;
    }
}
</style>
