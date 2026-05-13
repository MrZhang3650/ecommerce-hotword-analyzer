/** 聚类战略象限 / 统计图表共用样式与标签解析 */

export const STRATEGY_COLORS: Record<string, string> = {
    蓝海: '#1890ff',
    红海: '#f5222d',
    小众: '#faad14',
    死海: '#bfbfbf'
}

export const STRATEGY_ORDER: Record<string, number> = {
    蓝海: 1,
    红海: 2,
    小众: 3,
    死海: 4
}

const HOTWORD_CATEGORY_ID_PALETTE = ['#2f54eb', '#52c41a', '#fa8c16', '#722ed1'] as const

export function resolveStrategyLabel(label: string | undefined, clusterId: number): string {
    if (label && STRATEGY_COLORS[label]) return label
    return ['', '蓝海', '红海', '小众', '死海'][clusterId] || `类别${clusterId}`
}

function parseCategoryIndexFromLabel(label: string): number | undefined {
    if (!label) return undefined
    const m =
        label.match(/(?:类别|第)\s*(\d+)/) ||
        label.match(/(?:cluster|Cluster)\s*#?\s*(\d+)/) ||
        label.match(/^(\d+)$/)
    if (m) return Number(m[1])
    return undefined
}

function colorFromHotwordCategoryId(clusterId: number): string {
    const n = Math.trunc(clusterId)
    const idx = n <= 0 ? 0 : (n - 1) % 4
    return HOTWORD_CATEGORY_ID_PALETTE[idx]!
}

export function getClusterColor(label: string, clusterId?: number | string): string {
    if (label && STRATEGY_COLORS[label]) {
        return STRATEGY_COLORS[label]
    }
    const idNum =
        clusterId !== undefined && clusterId !== '' && clusterId !== null
            ? Number(clusterId)
            : NaN
    if (Number.isFinite(idNum)) {
        return colorFromHotwordCategoryId(idNum)
    }
    const parsed = parseCategoryIndexFromLabel(label)
    if (parsed !== undefined && Number.isFinite(parsed)) {
        return colorFromHotwordCategoryId(parsed)
    }
    return '#1890ff'
}

export function formatAbbrevNumber(n: number | string | undefined | null): string {
    const num = Number(n)
    if (!Number.isFinite(num)) return '0'
    const abs = Math.abs(num)
    const sign = num < 0 ? '-' : ''
    if (abs >= 100000000) {
        return `${sign}${(abs / 100000000).toFixed(1)}亿`
    }
    if (abs >= 10000) {
        return `${sign}${(abs / 10000).toFixed(abs >= 100000 ? 0 : 1)}万`
    }
    if (abs >= 1000) {
        return `${sign}${(abs / 1000).toFixed(1)}k`
    }
    return `${sign}${Math.round(abs)}`
}

export interface ClusterScatterPoint {
    keyword: string
    x: number
    y: number
    clusterId: number
    label: string
    heat: number
    productCount: number
}

export function mapHeatToSymbolSize(heat: number, minH: number, maxH: number): number {
    if (!Number.isFinite(heat)) return 12
    if (maxH <= minH) return 17
    const t = (heat - minH) / (maxH - minH)
    return 8 + Math.max(0, Math.min(1, t)) * (26 - 8)
}
