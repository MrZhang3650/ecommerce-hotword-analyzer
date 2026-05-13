<template>
    <div class="user-module">

        <el-card shadow="never" class="user-module__card">
            <div class="preprocess-config">
                <div class="preprocess-config__section">
                    <div class="section-title">数据类型选择</div>
                    <el-radio-group v-model="dataType" size="default">
                        <el-radio-button value="hotword">热词数据</el-radio-button>
                        <el-radio-button value="commodity">商品数据</el-radio-button>
                    </el-radio-group>
                </div>

                <div class="preprocess-config__section">
                    <div class="section-title">处理流程</div>
                    <div class="process-flow">
                        <div 
                            v-for="(step, index) in processSteps" 
                            :key="step.key"
                            class="flow-step"
                            :class="{ active: currentStep === step.key }"
                        >
                            <div class="flow-step__number">{{ index + 1 }}</div>
                            <div class="flow-step__label">{{ step.label }}</div>
                            <div class="flow-step__arrow" v-if="index < processSteps.length - 1">→</div>
                        </div>
                    </div>
                </div>

                <div class="preprocess-config__section">
                    <div class="section-title">默认配置</div>
                    <div class="default-config">
                        <div class="config-item">
                            <span class="config-label">Z-score 阈值：</span>
                            <span class="config-value">3.0（默认）</span>
                            <span class="config-desc">用于异常值剔除，值越小剔除越严格</span>
                        </div>
                        <div class="config-item">
                            <span class="config-label">归一化范围：</span>
                            <span class="config-value">[0, 1]</span>
                            <span class="config-desc">Min-Max 归一化范围</span>
                        </div>
                    </div>
                </div>

                <div class="preprocess-config__actions">
                    <el-button type="primary" :loading="running" @click="runPreprocess">执行预处理</el-button>
                    <el-button @click="openPreviewDialog">查看结果</el-button>
                    <el-dropdown>
                        <el-button>
                            更多操作
                            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                        </el-button>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="openExportDialog">导出结果</el-dropdown-item>
                                <el-dropdown-item @click="fetchLogList">刷新日志</el-dropdown-item>
                                <el-dropdown-item @click="clearLog">清空日志</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </div>

            <div class="preprocess-result">
                <div class="result-header">
                    <h3>处理结果</h3>
                </div>
                
                <div class="stats-overview">
                    <el-row :gutter="20">
                        <el-col :span="6">
                            <div class="stat-card">
                                <div class="stat-card__value">{{ statistics.totalProcessed }}</div>
                                <div class="stat-card__label">总处理记录</div>
                            </div>
                        </el-col>
                        <el-col :span="6">
                            <div class="stat-card">
                                <div class="stat-card__value stat-card__value--success">{{ statistics.totalCleaned }}</div>
                                <div class="stat-card__label">清洗记录数</div>
                            </div>
                        </el-col>
                        <el-col :span="6">
                            <div class="stat-card">
                                <div class="stat-card__value stat-card__value--warning">{{ statistics.totalOutliers }}</div>
                                <div class="stat-card__label">剔除异常数</div>
                            </div>
                        </el-col>
                        <el-col :span="6">
                            <div class="stat-card">
                                <div class="stat-card__value stat-card__value--info">{{ statistics.totalVectorized }}</div>
                                <div class="stat-card__label">向量化记录</div>
                            </div>
                        </el-col>
                    </el-row>
                    
                    <el-row :gutter="20" style="margin-top: 20px;">
                        <el-col :span="12">
                            <div class="stat-card stat-card--full">
                                <div class="stat-card__title">处理前后对比</div>
                                <div class="comparison-info">
                                    <span class="comparison-item">处理前：{{ statistics.totalProcessed + statistics.totalOutliers }} 条</span>
                                    <span class="comparison-arrow">→</span>
                                    <span class="comparison-item comparison-item--highlight">处理后：{{ statistics.totalProcessed }} 条</span>
                                </div>
                            </div>
                        </el-col>
                        <el-col :span="12">
                            <div class="stat-card stat-card--full">
                                <div class="stat-card__title">当前数据状态</div>
                                <div class="status-badges">
                                    <el-tag v-if="statistics.hasCleaned" type="success" size="small">已清洗</el-tag>
                                    <el-tag v-if="statistics.hasSegmented" type="primary" size="small">已分词</el-tag>
                                    <el-tag v-if="statistics.hasNormalized" type="warning" size="small">已标准化</el-tag>
                                    <el-tag v-if="statistics.hasVectorized" type="info" size="small">已向量化</el-tag>
                                    <el-tag v-if="!statistics.hasCleaned" type="info" plain size="small">待处理</el-tag>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </div>
                
                <div class="log-section">
                    <div class="log-section__header">
                        <span class="log-section__title">核心处理日志</span>
                        <span class="log-section__time" v-if="currentExecution">
                            {{ currentExecution.startTime }} - {{ currentExecution.endTime }}
                        </span>
                    </div>
                    <el-input
                        v-model="logText"
                        type="textarea"
                        :rows="8"
                        readonly
                        placeholder="执行预处理后将在此显示核心处理日志…"
                        class="log-section__content"
                    />
                </div>
            </div>

            <el-dialog v-model="previewDialogVisible" title="预处理结果预览" width="900px">
                <el-table v-if="dataType === 'hotword'" :data="previewList" border stripe max-height="400" v-loading="loadingPreview">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="keyword" label="热词文本" min-width="150" show-overflow-tooltip />
                    <el-table-column prop="heat" label="热度值" min-width="100" />
                    <el-table-column prop="searchCount" label="搜索人数" min-width="100" />
                    <el-table-column prop="relatedCount" label="相关商品数量" min-width="120" />
                    <el-table-column prop="source" label="来源平台" min-width="120" />
                    <el-table-column prop="collectTime" label="采集时间" min-width="160" />
                </el-table>
                <el-table v-else :data="previewList" border stripe max-height="400" v-loading="loadingPreview">
                    <el-table-column prop="id" label="ID" width="80" />
                    <el-table-column prop="itemId" label="商品编号" min-width="120" show-overflow-tooltip />
                    <el-table-column prop="title" label="商品标题" min-width="200" show-overflow-tooltip />
                    <el-table-column prop="price" label="价格" min-width="100" />
                    <el-table-column prop="sales" label="销量" min-width="100" />
                    <el-table-column prop="reviewCount" label="评价数" min-width="100" />
                    <el-table-column prop="seller" label="卖家/店铺" min-width="150" show-overflow-tooltip />
                    <el-table-column prop="category" label="商品类别" min-width="120" />
                    <el-table-column prop="source" label="来源平台" min-width="120" />
                    <el-table-column prop="collectTime" label="采集时间" min-width="160" />
                </el-table>
                <template #footer>
                    <el-button @click="previewDialogVisible = false">关闭</el-button>
                </template>
            </el-dialog>

            <el-dialog v-model="exportDialogVisible" title="导出预处理结果" width="400px">
                <el-form :label-width="100">
                    <el-form-item label="数据类型">
                        <el-radio-group v-model="exportForm.dataType">
                            <el-radio value="hotword">热词数据</el-radio>
                            <el-radio value="commodity">商品数据</el-radio>
                        </el-radio-group>
                    </el-form-item>
                    <el-form-item label="导出格式">
                        <el-radio-group v-model="exportForm.format">
                            <el-radio value="csv">CSV</el-radio>
                            <el-radio value="excel">Excel</el-radio>
                        </el-radio-group>
                    </el-form-item>
                </el-form>
                <template #footer>
                    <el-button @click="exportDialogVisible = false">取消</el-button>
                    <el-button type="primary" :loading="exporting" @click="handleExport">导出</el-button>
                </template>
            </el-dialog>
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { preprocessApi, PREPROCESS_STEPS, DATA_TYPES } from '@/api/preprocess-api'

const dataType = ref<'hotword' | 'commodity'>('hotword')
const currentStep = ref<string>('')

// 处理流程步骤
const processSteps = ref([
    { key: 'clean', label: '数据清洗' },
    { key: 'segment', label: '分词/去停用词' },
    { key: 'outlier', label: '异常值剔除' },
    { key: 'normalize', label: '数据标准化' },
    { key: 'vectorize', label: '特征向量生成' }
])

const running = ref(false)
const loadingLogs = ref(false)

const logText = ref('')
const logList = ref<any[]>([])

const previewDialogVisible = ref(false)
const loadingPreview = ref(false)
const previewList = ref<any[]>([])

const exportDialogVisible = ref(false)
const exporting = ref(false)
const exportForm = reactive({
    dataType: 'hotword',
    format: 'csv'
})

const currentExecution = ref<{
    startTime: string
    endTime: string
} | null>(null)

const statistics = reactive({
    totalProcessed: 0,
    totalCleaned: 0,
    totalOutliers: 0,
    totalVectorized: 0,
    hasCleaned: false,
    hasSegmented: false,
    hasNormalized: false,
    hasVectorized: false
})

function appendLog(line: string) {
    const timestamp = new Date().toLocaleTimeString('zh-CN', { hour12: false })
    logText.value += (logText.value ? '\n' : '') + `[${timestamp}] ${line}`
}

function formatTime(date: Date) {
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
    })
}

async function fetchLogList() {
    loadingLogs.value = true
    try {
        const resp = await preprocessApi.getLogList({
            dataType: dataType.value,
            pageNum: 1,
            pageSize: 100
        })
        const payload = unwrapResponsePayload(resp)
        if (Number(payload?.code) === 200) {
            logList.value = payload?.data?.list || []
        }
    } catch (e) {
        console.error('获取日志列表失败', e)
    } finally {
        loadingLogs.value = false
    }
}

async function runPreprocess() {
    running.value = true
    logText.value = ''
    
    const startTime = new Date()
    currentExecution.value = {
        startTime: formatTime(startTime),
        endTime: ''
    }
    
    appendLog('======== 预处理任务开始 ========')
    appendLog(`数据类型：${dataType.value === 'hotword' ? '热词数据' : '商品数据'}`)
    appendLog('处理流程：数据清洗 → 分词/去停用词 → 异常值剔除 → 数据标准化 → 特征向量生成')
    appendLog('')
    
    try {
        // 模拟处理步骤
        const steps = ['clean', 'segment', 'stopwords', 'outlier', 'normalize', 'vectorize']
        
        for (const step of steps) {
            currentStep.value = step
            appendLog(`正在执行：${getStepLabel(step)}`)
            await new Promise(resolve => setTimeout(resolve, 500))
        }
        
        // 调用后端 API 执行预处理
        appendLog('正在调用后端接口...')
        const resp = await preprocessApi.execute({
            dataType: dataType.value,
            steps: steps
        })
        
        const payload = unwrapResponsePayload(resp)
        
        if (payload && (payload.code === 200 || payload.code === '200')) {
            const result = payload.data || {}
            
            appendLog('-------- 预处理结果 --------')
            if (result.cleanResult) {
                appendLog(`【数据清洗】处理数量: ${result.totalCount || 0}, 清洗数量: ${result.cleanResult.failCount || 0}, 有效数量: ${result.cleanResult.successCount || 0}`)
            }
            if (result.segmentResult) {
                appendLog(`【中文分词】处理数量: ${result.totalCount || 0}, 分词数量: ${result.segmentResult.successCount || 0}, 失败数量: ${result.segmentResult.failCount || 0}`)
            }
            if (result.stopwordsResult) {
                appendLog(`【去停用词】处理数量: ${result.totalCount || 0}, 过滤数量: ${result.stopwordsResult.removedCount || 0}, 保留数量: ${result.stopwordsResult.successCount || 0}`)
            }
            if (result.outlierResult) {
                appendLog(`【异常值剔除】处理数量: ${result.totalCount || 0}, 剔除数量: ${result.outlierResult.removedCount || 0}, 保留数量: ${result.outlierResult.successCount || 0}`)
            }
            if (result.normalizeResult) {
                appendLog(`【数据标准化】处理数量: ${result.totalCount || 0}, 范围: [${result.normalizeResult.range?.min || 0}, ${result.normalizeResult.range?.max || 1}]`)
            }
            if (result.vectorizeResult) {
                appendLog(`【特征向量生成】处理数量: ${result.totalCount || 0}, 向量维度: ${result.vectorizeResult.dimension || 128}`)
            }
            
            // 更新统计数据
            statistics.totalProcessed = result.totalCount || 0
            statistics.totalCleaned = result.cleanResult?.failCount || 0
            statistics.totalOutliers = result.outlierResult?.removedCount || 0
            statistics.totalVectorized = result.vectorizeResult?.successCount || 0
            statistics.hasCleaned = !!result.cleanResult
            statistics.hasSegmented = !!result.segmentResult
            statistics.hasNormalized = !!result.normalizeResult
            statistics.hasVectorized = !!result.vectorizeResult
            
            appendLog('')
            appendLog('======== 预处理任务完成 ========')
            appendLog(`处理前：${result.totalCount + (result.outlierResult?.removedCount || 0)} 条 → 处理后：${result.totalCount} 条`)
            
            // 刷新日志列表
            await fetchLogList()
            
            ElMessage.success('预处理流程执行完成')
        } else {
            appendLog(`执行失败: ${payload?.msg || payload?.message || '未知错误'}`)
            appendLog(`响应码: ${payload?.code}`)
            ElMessage.error(payload?.msg || payload?.message || '预处理执行失败')
        }
    } catch (e: any) {
        appendLog(`执行异常: ${e?.message || '网络错误'}`)
        ElMessage.error('预处理执行失败: ' + (e?.message || '网络错误'))
    } finally {
        const endTime = new Date()
        if (currentExecution.value) {
            currentExecution.value.endTime = formatTime(endTime)
        }
        currentStep.value = ''
        running.value = false
    }
}

function getStepLabel(step: string): string {
    const stepMap: Record<string, string> = {
        clean: '数据清洗',
        segment: '分词',
        stopwords: '去停用词',
        outlier: '异常值剔除',
        normalize: '数据标准化',
        vectorize: '特征向量生成'
    }
    return stepMap[step] || step
}

function formatDate(dateStr: string) {
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
}

async function openPreviewDialog() {
    previewDialogVisible.value = true
    loadingPreview.value = true
    try {
        const resp = await preprocessApi.getPreview({
            dataType: dataType.value
        })
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            previewList.value = payload.data || []
        } else {
            ElMessage.error(payload?.msg || '获取预览数据失败')
        }
    } catch (e: any) {
        ElMessage.error('获取预览数据失败: ' + (e?.message || '网络错误'))
    } finally {
        loadingPreview.value = false
    }
}

function openExportDialog() {
    exportForm.dataType = dataType.value
    exportDialogVisible.value = true
}

async function handleExport() {
    exporting.value = true
    try {
        const resp = await preprocessApi.exportResult({
            dataType: exportForm.dataType as 'hotword' | 'commodity',
            format: exportForm.format
        })
        
        const isExcel = exportForm.format === 'excel' || exportForm.format === 'xlsx'
        const fileExtension = isExcel ? 'xlsx' : 'csv'
        const mimeType = isExcel ? 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' : 'text/csv;charset=utf-8'
        const blob = new Blob([resp.data], { type: mimeType })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `${exportForm.dataType}_preprocess_${new Date().getTime()}.${fileExtension}`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        
        exportDialogVisible.value = false
        ElMessage.success('导出成功')
    } catch (e: any) {
        ElMessage.error('导出失败: ' + (e?.message || '网络错误'))
    } finally {
        exporting.value = false
    }
}

function clearLog() {
    logText.value = ''
    currentExecution.value = null
}

function unwrapResponsePayload(resp: any) {
    // 检查 resp 是否已经是 payload（已经通过响应拦截器处理过）
    if (resp && (resp.code !== undefined || resp.data !== undefined)) {
        // 检查是否是嵌套结构：{ data: { code: 200, data: {...} } }
        if (resp.data && (resp.data.code !== undefined || resp.data.data !== undefined)) {
            return resp.data
        }
        return resp
    }
    return resp?.data || resp
}

onMounted(() => {
    fetchLogList()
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

.preprocess-config {
    margin-bottom: 20px;
}
.preprocess-config__section {
    margin-bottom: 20px;
}
.section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

// 处理流程样式
.process-flow {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
}

.flow-step {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    border-radius: 20px;
    background: #e6f7ff;
    transition: all 0.3s ease;

    &.active {
        background: #409eff;
        color: white;
    }
}

.flow-step__number {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: #409eff;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 600;
}

.flow-step.active .flow-step__number {
    background: white;
    color: #409eff;
}

.flow-step__label {
    font-size: 14px;
    font-weight: 500;
}

.flow-step__arrow {
    font-size: 16px;
    color: #909399;
    margin-left: 4px;
}

// 默认配置样式
.default-config {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
}

.config-item {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;
}

.config-label {
    font-size: 14px;
    color: #606266;
}

.config-value {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
}

.config-desc {
    font-size: 12px;
    color: #909399;
}

.preprocess-config__actions {
    margin-top: 20px;
    display: flex;
    gap: 12px;
}

// 处理结果样式
.preprocess-result {
    margin-top: 24px;
}

.result-header {
    margin-bottom: 16px;
    h3 {
        margin: 0;
        font-size: 18px;
        font-weight: 600;
        color: #303133;
    }
}

.stats-overview {
    padding: 10px 0;
}

.stat-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 20px;
    text-align: center;
}

.stat-card--full {
    text-align: left;
}

.stat-card__value {
    font-size: 32px;
    font-weight: 700;
    color: #303133;
}

.stat-card__value--success {
    color: #67C23A;
}

.stat-card__value--warning {
    color: #E6A23C;
}

.stat-card__value--info {
    color: #409EFF;
}

.stat-card__label {
    font-size: 14px;
    color: #606266;
    margin-top: 8px;
}

.stat-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

// 处理前后对比样式
.comparison-info {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 12px;
    background: white;
    border-radius: 6px;
    border: 1px solid #e4e7ed;
}

.comparison-item {
    font-size: 14px;
    color: #606266;
}

.comparison-item--highlight {
    font-weight: 600;
    color: #409EFF;
}

.comparison-arrow {
    font-size: 16px;
    color: #909399;
}

.status-badges {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

// 日志区域样式
.log-section {
    margin-top: 24px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
}

.log-section__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
}

.log-section__title {
    font-weight: 600;
    color: #303133;
}

.log-section__time {
    font-size: 13px;
    color: #909399;
}

.log-section__content :deep(textarea) {
    font-family: ui-monospace, Consolas, monospace;
    font-size: 13px;
    line-height: 1.6;
    background: #1e1e1e;
    color: #d4d4d4;
}

// 响应式设计
@media (max-width: 768px) {
    .process-flow {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;
    }
    
    .flow-step {
        width: 100%;
        justify-content: space-between;
    }
    
    .flow-step__arrow {
        display: none;
    }
    
    .default-config {
        flex-direction: column;
        align-items: flex-start;
    }
    
    .preprocess-config__actions {
        flex-direction: column;
        align-items: flex-start;
    }
}
</style>
