<template>
    <div class="user-module">
        <div class="user-module__head">
            <!-- 流程线 -->
            <div class="process-flow">
                <div 
                    v-for="(step, index) in processSteps" 
                    :key="step.key"
                    class="flow-step"
                >
                    <div class="flow-step__number">{{ index + 1 }}</div>
                    <div class="flow-step__label">{{ step.label }}</div>
                    <div class="flow-step__arrow" v-if="index < processSteps.length - 1">→</div>
                </div>
            </div>
        </div>

        <el-card shadow="never" class="user-module__card">
            <div class="relation-config">
                <div class="relation-config__section">
                    <div class="section-title">数据类型选择</div>
                    <el-radio-group v-model="dataType" size="default">
                        <el-radio-button value="hotword">热词数据</el-radio-button>
                        <el-radio-button value="commodity">商品数据</el-radio-button>
                    </el-radio-group>
                </div>

                <div class="relation-config__section">
                    <div class="section-title">关联参数设置</div>
                    <el-form :inline="true" class="config-form">
                        <el-form-item label="最小支持度" :tooltip="'项集在所有事务中出现的频率，值越高规则越普遍'">
                            <el-input-number v-model="relationParams.minSupport" :min="0.01" :max="1" :step="0.05" :precision="2" />
                            <span class="config-tip">电商场景推荐：0.1-0.3</span>
                        </el-form-item>
                        <el-form-item label="最小置信度" :tooltip="'前项出现时，后项出现的概率，值越高规则越可信'">
                            <el-input-number v-model="relationParams.minConfidence" :min="0.1" :max="1" :step="0.1" :precision="2" />
                            <span class="config-tip">电商场景推荐：0.5-0.8</span>
                        </el-form-item>
                    </el-form>
                </div>

                <div class="relation-config__actions">
                    <el-button type="primary" :loading="running" @click="runRelation">
                        {{ running ? '分析中...' : '执行关联分析' }}
                    </el-button>
                    <el-button @click="refreshData" :title="'重新加载关联规则数据'">
                        <el-icon><Refresh /></el-icon>
                        刷新数据
                    </el-button>
                    <el-button type="danger" @click="clearRelation" :title="'清空当前类型的关联规则'">
                        <el-icon><Delete /></el-icon>
                        清空历史
                    </el-button>
                </div>
            </div>

            <el-tabs v-model="activeTab" class="result-tabs">
                <el-tab-pane label="关联统计" name="stats">
                    <div class="stats-overview">
                        <el-row :gutter="20">
                            <el-col :span="6">
                                <div class="stat-card">
                                    <div class="stat-card__value">{{ statistics.totalTransactions }}</div>
                                    <div class="stat-card__label">事务总数</div>
                                </div>
                            </el-col>
                            <el-col :span="6">
                                <div class="stat-card">
                                    <div class="stat-card__value stat-card__value--primary">{{ statistics.frequentItemSets }}</div>
                                    <div class="stat-card__label">频繁项集</div>
                                </div>
                            </el-col>
                            <el-col :span="6">
                                <div class="stat-card">
                                    <div class="stat-card__value stat-card__value--success">{{ statistics.rulesCount }}</div>
                                    <div class="stat-card__label">关联规则</div>
                                </div>
                            </el-col>
                            <el-col :span="6">
                                <div class="stat-card">
                                    <div class="stat-card__value stat-card__value--warning">{{ statistics.executionTime }}ms</div>
                                    <div class="stat-card__label">执行耗时</div>
                                </div>
                            </el-col>
                        </el-row>

                        <el-row :gutter="20" style="margin-top: 20px;">
                            <el-col :span="12">
                                <div class="stat-card stat-card--full">
                                    <div class="stat-card__title">关联规则提升度排行</div>
                                    <div ref="graphChartRef" class="graph-chart"></div>
                                </div>
                            </el-col>
                            <el-col :span="12">
                                <div class="stat-card stat-card--full">
                                    <div class="stat-card__title">最强关联规则</div>
                                    <div v-if="strongestRule" class="strongest-rule">
                                        <div class="rule-item">
                                            <el-tag type="primary">{{ strongestRule.antecedent }}</el-tag>
                                            <el-icon style="margin: 0 8px; color: #909399;"><Right /></el-icon>
                                            <el-tag type="success">{{ strongestRule.consequent }}</el-tag>
                                        </div>
                                        <div class="rule-metrics">
                                            <div class="metric">支持度: <strong>{{ (strongestRule.support * 100).toFixed(2) }}%</strong></div>
                                            <div class="metric">置信度: <strong>{{ (strongestRule.confidence * 100).toFixed(2) }}%</strong></div>
                                            <div class="metric">提升度: <strong>{{ strongestRule.lift?.toFixed(2) }}</strong></div>
                                        </div>
                                    </div>
                                    <el-empty v-else description="暂无关联规则数据" />
                                </div>
                            </el-col>
                        </el-row>
                    </div>
                </el-tab-pane>

                <el-tab-pane label="关联规则" name="result">
                    <div class="result-toolbar">
                        <el-select v-model="sortBy" placeholder="排序方式" style="width: 150px">
                            <el-option label="默认排序" :value="undefined" />
                            <el-option label="支持度降序" value="support_desc" />
                            <el-option label="置信度降序" value="confidence_desc" />
                            <el-option label="提升度降序" value="lift_desc" />
                        </el-select>
                        <el-button type="primary" size="small" @click="refreshData">
                            <el-icon><Refresh /></el-icon>
                            刷新
                        </el-button>
                        <span class="result-count">共 {{ ruleList.length }} 条规则</span>
                    </div>

                    <el-table :data="sortedRuleList" border stripe max-height="450" v-loading="loadingResult">
                        <el-table-column type="index" label="#" width="60" />
                        <el-table-column prop="antecedent" label="前项 (A)" min-width="150">
                            <template #default="{ row }">
                                <el-tag type="primary" size="small" @click="filterByKeyword(row.antecedent)">{{ row.antecedent }}</el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column label="→" width="50" align="center">
                            <template #default>
                                <el-icon><Right /></el-icon>
                            </template>
                        </el-table-column>
                        <el-table-column prop="consequent" label="后项 (B)" min-width="150">
                            <template #default="{ row }">
                                <el-tag type="success" size="small" @click="filterByKeyword(row.consequent)">{{ row.consequent }}</el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column prop="support" label="支持度" width="100" align="right">
                            <template #default="{ row }">
                                <span class="num-badge">{{ (row.support * 100).toFixed(2) }}%</span>
                            </template>
                        </el-table-column>
                        <el-table-column prop="confidence" label="置信度" width="100" align="right">
                            <template #default="{ row }">
                                <span class="num-badge num-badge--primary">{{ (row.confidence * 100).toFixed(2) }}%</span>
                            </template>
                        </el-table-column>
                        <el-table-column prop="lift" label="提升度" width="100" align="right">
                            <template #default="{ row }">
                                <span :class="['num-badge', row.lift > 1 ? 'num-badge--success' : 'num-badge--warning']">
                                    {{ row.lift?.toFixed(2) || '-' }}
                                </span>
                            </template>
                        </el-table-column>
                        <el-table-column label="标签" width="120">
                            <template #default="{ row }">
                                <el-tag v-if="row.lift > 1.5" size="small" type="success">强关联</el-tag>
                                <el-tag v-else-if="row.confidence > 0.8" size="small" type="primary">高置信度</el-tag>
                                <el-tag v-else size="small" type="info">一般</el-tag>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-tab-pane>

                <el-tab-pane label="推荐结果" name="recommend">
                    <div class="recommend-section">
                        <div class="recommend-title">关联推荐（输入关键词）</div>
                        <el-input v-model="recommendKeyword" placeholder="输入关键词查询推荐" style="width: 300px; margin-bottom: 15px;" clearable>
                            <template #append>
                                <el-button @click="queryRecommend">查询</el-button>
                            </template>
                        </el-input>

                        <div v-if="recommendList.length > 0" class="recommend-list">
                            <el-card v-for="(item, idx) in recommendList" :key="idx" shadow="hover" style="margin-bottom: 12px;">
                                <div class="recommend-item">
                                    <div class="recommend-item__antecedent">
                                        <el-tag type="primary">{{ item.antecedent }}</el-tag>
                                        <el-icon style="margin: 0 8px; color: #909399;"><Right /></el-icon>
                                    </div>
                                    <div class="recommend-item__consequent">
                                        <el-tag type="success" size="large">{{ item.consequent }}</el-tag>
                                    </div>
                                    <div class="recommend-item__metrics">
                                        <div class="metric">支持度: <strong>{{ (item.support * 100).toFixed(2) }}%</strong></div>
                                        <div class="metric">置信度: <strong>{{ (item.confidence * 100).toFixed(2) }}%</strong></div>
                                        <div class="metric">提升度: <strong>{{ item.lift?.toFixed(2) }}</strong></div>
                                    </div>
                                </div>
                                <div class="recommend-reason" v-if="item.lift > 1">
                                    <span class="reason-label">推荐理由：</span>
                                    <span>与"{{ item.antecedent }}"强关联，支持度 {{ (item.support * 100).toFixed(1) }}%</span>
                                </div>
                                <el-button type="text" size="small" class="view-rule-btn" @click="viewRule(item)">查看关联规则</el-button>
                            </el-card>
                        </div>
                        <el-empty v-else description="暂无推荐数据，先执行关联分析" />
                    </div>
                </el-tab-pane>
            </el-tabs>
        </el-card>
    </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Right, Delete } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { relationApi, type RelationRule } from '@/api/relation-api'
import { unwrapResponsePayload } from '@/utils/response'

const dataType = ref<'hotword' | 'commodity'>('hotword')
const activeTab = ref('stats')
const running = ref(false)
const loadingResult = ref(false)

// 流程步骤
const processSteps = ref([
    { key: 'dataInput', label: '数据输入' },
    { key: 'apriori', label: 'Apriori 算法挖掘' },
    { key: 'ruleOutput', label: '关联规则输出' },
    { key: 'recommend', label: '推荐应用' }
])

const relationParams = reactive({
    minSupport: 0.1,
    minConfidence: 0.5
})

const statistics = reactive({
    totalTransactions: 0,
    frequentItemSets: 0,
    rulesCount: 0,
    executionTime: 0
})

const ruleList = ref<RelationRule[]>([])
const recommendKeyword = ref('')
const recommendList = ref<RelationRule[]>([])
const sortBy = ref<string | undefined>()
const filteredKeyword = ref<string | undefined>()

const pieChartRef = ref<HTMLElement>()
const graphChartRef = ref<HTMLElement>()
let graphChartInstance: echarts.ECharts | null = null

// 计算最强关联规则
const strongestRule = computed(() => {
    if (ruleList.value.length === 0) return null
    return ruleList.value.reduce((max, rule) => {
        return (rule.lift || 0) > (max.lift || 0) ? rule : max
    })
})

// 排序后的规则列表
const sortedRuleList = computed(() => {
    const list = [...ruleList.value]
    if (!sortBy.value) return list
    
    return list.sort((a, b) => {
        switch (sortBy.value) {
            case 'support_desc':
                return (b.support || 0) - (a.support || 0)
            case 'confidence_desc':
                return (b.confidence || 0) - (a.confidence || 0)
            case 'lift_desc':
                return (b.lift || 0) - (a.lift || 0)
            default:
                return 0
        }
    })
})

async function runRelation() {
    running.value = true
    try {
        const startTime = Date.now()
        console.log('开始执行关联分析, params:', {
            dataType: dataType.value,
            minSupport: relationParams.minSupport,
            minConfidence: relationParams.minConfidence
        })
        const resp = await relationApi.run({
            dataType: dataType.value,
            minSupport: relationParams.minSupport,
            minConfidence: relationParams.minConfidence
        })
        console.log('关联分析响应:', resp)
        const endTime = Date.now()
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            const data = payload.data || {}
            if (data.success) {
                ElMessage.success(`关联分析执行成功，挖掘到 ${data.rulesCount || 0} 条关联规则`)
                statistics.totalTransactions = data.totalTransactions || 0
                statistics.frequentItemSets = data.frequentItemSets || 0
                statistics.rulesCount = data.rulesCount || 0
                statistics.executionTime = endTime - startTime
                
                // 切换到统计页
                activeTab.value = 'stats'
            } else {
                ElMessage.error(data.message || '关联分析执行失败')
            }
            await refreshData()
        } else {
            ElMessage.error(payload?.msg || '关联分析执行失败')
        }
    } catch (e: any) {
        console.error('关联分析异常:', e)
        ElMessage.error('关联分析执行失败: ' + (e?.message || e?.msg || '网络错误'))
    } finally {
        running.value = false
    }
}

async function refreshData() {
    await fetchList()
    nextTick(() => {
        renderGraphChart()
    })
}

async function fetchList() {
    loadingResult.value = true
    try {
        const resp = await relationApi.getList({
            dataType: dataType.value
        })
        console.log('关联规则列表原始响应:', resp)
        const payload = unwrapResponsePayload(resp)
        console.log('关联规则列表 payload:', payload)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            const data = payload.data || []
            console.log('关联规则数据:', data)
            ruleList.value = Array.isArray(data) ? data : []
            recommendList.value = ruleList.value.slice(0, 10)
            nextTick(() => {
                renderGraphChart()
            })
        }
    } catch (e) {
        console.error('获取关联规则失败', e)
    } finally {
        loadingResult.value = false
    }
}

function renderGraphChart() {
    if (!graphChartRef.value) return
    if (!graphChartInstance) {
        graphChartInstance = echarts.init(graphChartRef.value)
    }

    // 只取前10个关联规则
    const topRules = ruleList.value.slice(0, 10)
    
    const xAxisData = topRules.map(rule => {
        return `${rule.antecedent} → ${rule.consequent}`
    })
    
    const seriesData = topRules.map(rule => {
        return (rule.lift || 0) // 展示提升度
    })

    const option = {
        title: {
            text: '前10个关联规则提升度',
            left: 'center',
            top: 10
        },
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow'
            },
            formatter: function(params: any) {
                const data = params[0]
                const rule = topRules[params[0].dataIndex]
                return `${data.name}<br/>提升度: ${data.value.toFixed(2)}<br/>支持度: ${(rule.support * 100).toFixed(2)}%<br/>置信度: ${(rule.confidence * 100).toFixed(2)}%`
            }
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '15%',
            top: '15%',
            containLabel: true
        },
        xAxis: {
            type: 'category',
            data: xAxisData,
            axisLabel: {
                rotate: 45,
                interval: 0,
                fontSize: 11
            }
        },
        yAxis: {
            type: 'value',
            name: '提升度',
            min: 0,
            axisLabel: {
                formatter: '{value}'
            }
        },
        series: [{
            name: '提升度',
            type: 'bar',
            data: seriesData,
            itemStyle: {
                color: function(params: any) {
                    const rule = topRules[params.dataIndex]
                    return rule.lift > 1.5 ? '#67c23a' : '#409eff'
                }
            },
            label: {
                show: true,
                position: 'top',
                formatter: '{c}'
            }
        }]
    }

    graphChartInstance.setOption(option)
}

function queryRecommend() {
    if (!recommendKeyword.value.trim()) {
        recommendList.value = ruleList.value.slice(0, 10)
        return
    }
    const keyword = recommendKeyword.value.trim()
    recommendList.value = ruleList.value.filter(item =>
        item.antecedent.includes(keyword) || item.consequent.includes(keyword)
    ).slice(0, 20)
}

function filterByKeyword(keyword: string) {
    filteredKeyword.value = keyword
    ElMessage.info(`已筛选包含关键词 "${keyword}" 的关联规则`)
    // 这里可以添加筛选逻辑
}

function viewRule(rule: RelationRule) {
    activeTab.value = 'result'
    // 这里可以添加跳转到具体规则的逻辑
}

async function clearRelation() {
    try {
        await ElMessageBox.confirm('确定要清空历史关联规则吗？', '提示', {
            type: 'warning',
            confirmButtonText: '确定',
            cancelButtonText: '取消'
        })
        const resp = await relationApi.clear({ dataType: dataType.value })
        const payload = unwrapResponsePayload(resp)
        if (payload && (payload.code === 200 || payload.code === '200')) {
            ElMessage.success('清空成功')
            await refreshData()
        } else {
            ElMessage.error(payload?.msg || '清空失败')
        }
    } catch (e: any) {
        if (e !== 'cancel') {
            ElMessage.error('清空失败: ' + (e?.message || '未知错误'))
        }
    }
}

onMounted(() => {
    refreshData()
})
</script>

<style scoped>
.relation-config {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: flex-start;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
}
.relation-config__section {
    flex: 1;
    min-width: 200px;
}
.section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
}
.config-form {
    display: flex;
    align-items: center;
}
.config-tip {
    margin-left: 10px;
    font-size: 12px;
    color: #909399;
}
.relation-config__actions {
    display: flex;
    gap: 10px;
}
.result-tabs {
    margin-top: 20px;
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
    height: 380px;
}
.stat-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}
.stat-card__value {
    font-size: 32px;
    font-weight: 700;
    color: #303133;
}
.stat-card__value--primary {
    color: #409eff;
}
.stat-card__value--success {
    color: #67c23a;
}
.stat-card__value--warning {
    color: #e6a23c;
}
.stat-card__label {
    font-size: 14px;
    color: #909399;
    margin-top: 8px;
}
.cluster-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    justify-content: center;
}
.cluster-tag {
    min-width: 180px;
}
.pie-chart,
.graph-chart {
    width: 100%;
    height: 320px;
}
.result-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    flex-wrap: wrap;
    gap: 10px;
}
.result-count {
    font-size: 13px;
    color: #909399;
}
.num-badge {
    display: inline-block;
    background: #f0f9eb;
    color: #67c23a;
    padding: 2px 10px;
    border-radius: 12px;
    font-weight: 600;
    font-size: 13px;
}
.num-badge--primary {
    background: #ecf5ff;
    color: #409eff;
}
.num-badge--success {
    background: #f0f9eb;
    color: #67c23a;
}
.num-badge--warning {
    background: #fdf6ec;
    color: #e6a23c;
}
.recommend-section {
    padding: 10px 0;
}
.recommend-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}
.recommend-item {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
}
.recommend-item__antecedent,
.recommend-item__consequent {
    display: flex;
    align-items: center;
}
.recommend-item__metrics {
    margin-left: auto;
    display: flex;
    gap: 20px;
    font-size: 13px;
    color: #606266;
}
.recommend-item__metrics .metric strong {
    color: #303133;
    font-weight: 600;
}

/* 流程线样式 */
.process-flow {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
}

.flow-step {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    border-radius: 20px;
    background: #e6f7ff;
    transition: all 0.3s ease;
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

.flow-step__label {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.flow-step__arrow {
    font-size: 16px;
    color: #909399;
    margin-left: 4px;
}

/* 最强关联规则样式 */
.strongest-rule {
    padding: 16px;
    background: #f0f9eb;
    border-radius: 8px;
    height: 280px;
    display: flex;
    flex-direction: column;
}

.rule-item {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}

.rule-metrics {
    display: flex;
    flex-direction: column;
    gap: 12px;
    font-size: 14px;
    color: #606266;
}

.rule-metrics .metric strong {
    color: #303133;
    font-weight: 600;
}

/* 推荐理由样式 */
.recommend-reason {
    margin-top: 12px;
    padding: 8px 12px;
    background: #ecf5ff;
    border-radius: 6px;
    font-size: 13px;
    color: #409eff;
}

.reason-label {
    font-weight: 600;
}

/* 查看规则按钮 */
.view-rule-btn {
    margin-top: 12px;
    padding: 0;
    color: #409eff;
}

.view-rule-btn:hover {
    color: #66b1ff;
}

/* 响应式设计 */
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
    
    .relation-config {
        flex-direction: column;
    }
    
    .relation-config__actions {
        flex-direction: column;
        align-items: flex-start;
    }
    
    .result-toolbar {
        flex-direction: column;
        align-items: flex-start;
        align-items: stretch;
    }
    
    .recommend-item {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
    }
    
    .recommend-item__metrics {
        margin-left: 0;
        flex-wrap: wrap;
    }
    
    .el-row {
        flex-direction: column;
    }
    
    .el-col {
        width: 100% !important;
        margin-bottom: 20px !important;
    }
}
</style>
