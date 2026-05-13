<template>
    <div class="user-module">

        <el-card shadow="never" class="user-module__card">
            <div class="cluster-config">
                <div class="cluster-config__actions">
                    <el-button type="primary" :loading="running" @click="runCluster">
                        {{ running ? '聚类中...' : '执行聚类' }}
                    </el-button>
                    <el-button type="danger" @click="clearCluster">
                        <el-icon><Delete /></el-icon>
                        清空历史
                    </el-button>
                </div>
            </div>

            <div class="result-section">
                    <div class="result-toolbar">
                        <el-select v-model="selectedClusterId" placeholder="选择战略类型" clearable style="width: 220px">
                            <el-option label="全部战略类型" value="" />
                            <el-option
                                v-for="item in clusterDistribution"
                                :key="item.clusterId"
                                :label="`${item.label}（${formatAbbrevNumber(item.count)}）`"
                                :value="item.clusterId"
                            />
                        </el-select>
                        <el-select v-model="resultSort" placeholder="排序" style="width: 200px">
                            <el-option label="热度 降序" value="heat_desc" />
                            <el-option label="热度 升序" value="heat_asc" />
                            <el-option label="关联商品数 降序" value="product_desc" />
                            <el-option label="关联商品数 升序" value="product_asc" />
                        </el-select>
                        <span class="result-count">共 {{ totalResultCount }} 条结果</span>
                    </div>
                    <el-table
                        :data="sortedResultList"
                        border
                        stripe
                        max-height="400"
                        v-loading="loadingResult"
                        :row-key="clusterTableRowKey"
                    >
                        <el-table-column type="expand">
                            <template #default="{ row }">
                                <div class="expand-row-inner">
                                    <div class="expand-row-inner__title">关联商品</div>
                                    <div v-if="getRowProductList(row).length" class="product-tag-list">
                                        <span
                                            v-for="(name, idx) in getRowProductList(row)"
                                            :key="idx"
                                            class="product-tag"
                                        >{{ name }}</span>
                                    </div>
                                    <span v-else class="expand-row-inner__empty">暂无关联商品数据</span>
                                </div>
                            </template>
                        </el-table-column>
                        <el-table-column prop="keyword" label="热词" min-width="160" show-overflow-tooltip />
                        <el-table-column label="关联商品数" width="120" align="right">
                            <template #default="{ row }">
                                {{ formatAbbrevNumber(getProductCountDisplay(row)) }}
                            </template>
                        </el-table-column>
                        <el-table-column label="主要关联商品" min-width="220" show-overflow-tooltip>
                            <template #default="{ row }">
                                {{ getMainProductsDisplay(row) }}
                            </template>
                        </el-table-column>
                        <el-table-column prop="clusterId" label="战略类型" width="120">
                            <template #default="{ row }">
                                <el-tag
                                    effect="dark"
                                    :color="getStrategyTagBackgroundColor(resolveClusterLabel(row), row.clusterId)"
                                    size="small"
                                >
                                    {{ resolveClusterLabel(row) }}
                                </el-tag>
                            </template>
                        </el-table-column>
                    </el-table>
                    <el-pagination
                        v-if="totalResultCount > 0"
                        background
                        layout="prev, pager, next"
                        :total="totalResultCount"
                        :page-size="resultQuery.pageSize"
                        :current-page="resultQuery.pageNum"
                        @current-change="handleResultPageChange"
                        style="margin-top: 15px; justify-content: flex-end;"
                    />
            </div>
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { clusterApi } from '@/api/cluster-api'
import { unwrapResponsePayload } from '@/utils/response'
import {
    STRATEGY_ORDER,
    resolveStrategyLabel,
    getClusterColor,
    formatAbbrevNumber
} from '@/utils/cluster-visual'

const running = ref(false)
const loadingResult = ref(false)

const selectedClusterId = ref<string | number>('')

/** 当前任务下全部 cluster_result 行（用于筛选与战略类型统计） */
const clusterResultAllRows = ref<Record<string, unknown>[]>([])

const clusterDistribution = computed(() => {
    const rows = clusterResultAllRows.value
    if (!rows.length) {
        return [] as Array<{ clusterId: number; label: string; count: number; percentage: number }>
    }
    const total = rows.length
    const acc = new Map<number, { clusterId: number; label: string; count: number }>()
    for (const row of rows) {
        const cid = Number(row.clusterId ?? 0)
        const lab = resolveClusterLabel(row)
        const cur = acc.get(cid)
        if (cur) {
            cur.count += 1
        } else {
            acc.set(cid, { clusterId: cid, label: lab, count: 1 })
        }
    }
    return [...acc.values()]
        .map(item => ({
            ...item,
            percentage: total ? Number(((item.count / total) * 100).toFixed(1)) : 0
        }))
        .sort(
            (a, b) =>
                (STRATEGY_ORDER[a.label] ?? 99) - (STRATEGY_ORDER[b.label] ?? 99)
        )
})

const totalResultCount = computed(() => {
    if (selectedClusterId.value === '') return clusterResultAllRows.value.length
    const id = Number(selectedClusterId.value)
    return clusterResultAllRows.value.filter(r => Number(r.clusterId) === id).length
})

const resultQuery = reactive({
    pageNum: 1,
    pageSize: 20
})

const resultSort = ref<'heat_desc' | 'heat_asc' | 'product_desc' | 'product_asc'>('heat_desc')

/** 战略类型 / 热词类别标签背景色 */
function getStrategyTagBackgroundColor(label: string, clusterId?: number | string): string {
    return getClusterColor(label, clusterId)
}

function getRowProductList(row: Record<string, any>): string[] {
    /** 后端 cluster_result.products：逗号分隔的关联商品名称 */
    if (typeof row.products === 'string' && row.products.trim()) {
        return row.products.split(/[,，]/).map((s: string) => s.trim()).filter(Boolean)
    }
    if (Array.isArray(row.relatedProducts)) {
        return row.relatedProducts.map((x: unknown) => String(x))
    }
    if (Array.isArray(row.commodityNames)) {
        return row.commodityNames.map((x: unknown) => String(x))
    }
    if (Array.isArray(row.productNames)) {
        return row.productNames.map((x: unknown) => String(x))
    }
    if (typeof row.relatedProductNames === 'string' && row.relatedProductNames.trim()) {
        return row.relatedProductNames.split(/[,，]/).map((s: string) => s.trim()).filter(Boolean)
    }
    return []
}

function getProductCountDisplay(row: Record<string, any>): number {
    const n = row.productCount ?? row.commodityCount ?? row.relatedProductCount
    if (n != null && Number.isFinite(Number(n))) return Number(n)
    return getRowProductList(row).length
}

function clusterTableRowKey(row: Record<string, any>) {
    return row.id ?? `${row.hotwordId ?? 'hw'}-${row.keyword ?? ''}`
}

function resolveClusterLabel(row: Record<string, any>): string {
    if (row.clusterLabel) return String(row.clusterLabel)
    if (row.strategyType) return String(row.strategyType)
    return resolveStrategyLabel(undefined, Number(row.clusterId ?? 0))
}

function getMainProductsDisplay(row: Record<string, any>): string {
    if (row.mainProducts != null && String(row.mainProducts).trim()) {
        return String(row.mainProducts).trim()
    }
    if (row.primaryProducts != null && String(row.primaryProducts).trim()) {
        return String(row.primaryProducts).trim()
    }
    const list = getRowProductList(row)
    if (!list.length) return '—'
    const main =
        row.mainProduct != null && String(row.mainProduct).trim()
            ? String(row.mainProduct).trim()
            : list[0]!
    if (list.length === 1) return main
    return `${main} 等（${list.length} 个）`
}

const sortedResultList = computed(() => {
    let list =
        selectedClusterId.value === ''
            ? [...clusterResultAllRows.value]
            : clusterResultAllRows.value.filter(
                  (item: Record<string, unknown>) =>
                      Number(item.clusterId) === Number(selectedClusterId.value)
              )
    const key = resultSort.value
    const heatOf = (r: Record<string, unknown>) => Number(r.heat ?? r.heatValue ?? 0)
    const prodOf = (r: Record<string, unknown>) => getProductCountDisplay(r)
    list.sort((a: Record<string, unknown>, b: Record<string, unknown>) => {
        switch (key) {
            case 'heat_desc':
                return heatOf(b) - heatOf(a)
            case 'heat_asc':
                return heatOf(a) - heatOf(b)
            case 'product_desc':
                return prodOf(b) - prodOf(a)
            case 'product_asc':
                return prodOf(a) - prodOf(b)
            default:
                return 0
        }
    })
    const start = (resultQuery.pageNum - 1) * resultQuery.pageSize
    return list.slice(start, start + resultQuery.pageSize)
})

async function runCluster() {
    running.value = true
    try {
        const resp = await clusterApi.run()
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            const data = payload.data || {}
            if (data.success) {
                ElMessage.success(data.message || '聚类执行成功')
            } else {
                ElMessage.error(data.message || '聚类执行失败')
            }
            await fetchResult()
        } else {
            ElMessage.error(payload?.msg || '聚类执行失败')
        }
    } catch (e: any) {
        ElMessage.error('聚类执行失败: ' + (e?.message || '网络错误'))
    } finally {
        running.value = false
    }
}

async function fetchResult() {
    loadingResult.value = true
    try {
        const resp = await clusterApi.getResult()
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            const data = payload.data
            if (Array.isArray(data)) {
                clusterResultAllRows.value = data as Record<string, unknown>[]
            } else {
                clusterResultAllRows.value = []
            }
        } else {
            clusterResultAllRows.value = []
        }
    } catch (e: any) {
        console.error('获取聚类结果失败:', e?.message)
        clusterResultAllRows.value = []
    } finally {
        loadingResult.value = false
    }
}

async function clearCluster() {
    try {
        await ElMessageBox.confirm('确定要清空聚类结果吗？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        })
        
        const resp = await clusterApi.clear()
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            ElMessage.success('清空成功')
            await fetchResult()
        } else {
            ElMessage.error(payload?.msg || '清空失败')
        }
    } catch (e: any) {
        if (e !== 'cancel') {
            ElMessage.error('清空失败: ' + (e?.message || '网络错误'))
        }
    }
}

function handleResultPageChange(page: number) {
    resultQuery.pageNum = page
}

watch(selectedClusterId, () => {
    resultQuery.pageNum = 1
})

watch(resultSort, () => {
    resultQuery.pageNum = 1
})

onMounted(() => {
    fetchResult()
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
.user-module__card {
    border-radius: 8px;
}

.result-section {
    margin-top: 4px;
}

.cluster-config {
    margin-bottom: 20px;
}
.cluster-config__section {
    margin-bottom: 20px;
}
.config-form {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
}
.config-tip {
    margin-left: 8px;
    font-size: 12px;
    color: #909399;
}
.cluster-config__actions {
    margin-top: 20px;
    display: flex;
    gap: 12px;
}

.expand-row-inner {
    padding: 8px 12px 12px 48px;
    background: #fafafa;
    border-radius: 8px;
}

.expand-row-inner__title {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
}

.expand-row-inner__empty {
    font-size: 13px;
    color: #909399;
}

.product-tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.product-tag {
    display: inline-block;
    padding: 4px 10px;
    font-size: 12px;
    color: #606266;
    background: #fff;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    line-height: 1.4;
}

.result-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    flex-wrap: wrap;
    gap: 10px;
}

.result-count {
    font-size: 13px;
    color: #909399;
}

// 响应式设计
@media (max-width: 768px) {
    .cluster-config__actions {
        flex-direction: column;
        align-items: flex-start;
    }

    .result-toolbar {
        flex-direction: column;
        align-items: stretch;
    }
}
</style>
