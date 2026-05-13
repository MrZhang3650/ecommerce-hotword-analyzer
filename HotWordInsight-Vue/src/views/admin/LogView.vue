<template>
    <div class="admin-module">
        <el-card shadow="never" v-loading="loading">
            <el-form :inline="true" :model="queryForm" class="filter-form">
                <el-form-item label="数据类型">
                    <el-select v-model="queryForm.dataType" placeholder="全部" clearable style="width: 160px">
                        <el-option label="全部" value="" />
                        <el-option label="热词数据" value="hotword" />
                        <el-option label="商品数据" value="commodity" />
                        <el-option label="登录" value="login" />
                    </el-select>
                </el-form-item>
                <el-form-item label="状态">
                    <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 140px">
                        <el-option label="全部" value="" />
                        <el-option label="成功" value="success" />
                        <el-option label="失败" value="failed" />
                    </el-select>
                </el-form-item>
                <el-form-item label="时间范围">
                    <el-date-picker
                        v-model="queryForm.timeRange"
                        type="datetimerange"
                        range-separator="至"
                        start-placeholder="开始时间"
                        end-placeholder="结束时间"
                        format="YYYY-MM-DD HH:mm:ss"
                        value-format="YYYY-MM-DD HH:mm:ss"
                        style="width: 360px"
                    />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="handleQuery">查询</el-button>
                    <el-button @click="handleReset">重置</el-button>
                </el-form-item>
            </el-form>

            <el-table :data="tableData" stripe border style="width: 100%">
                <el-table-column prop="createTime" label="时间" width="180">
                    <template #default="{ row }">
                        {{ formatTime(row.createTime) }}
                    </template>
                </el-table-column>
                <el-table-column prop="dataType" label="模块" width="120">
                    <template #default="{ row }">
                        <el-tag v-if="row.dataType === 'hotword'" type="primary" size="small">热词数据</el-tag>
                        <el-tag v-else-if="row.dataType === 'commodity'" type="warning" size="small">商品数据</el-tag>
                        <el-tag v-else-if="row.dataType === 'login'" type="success" size="small">登录</el-tag>
                        <span v-else>{{ row.dataType }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="operation" label="操作" min-width="140" />
                <el-table-column prop="totalCount" label="总记录数" width="100" align="center">
                    <template #default="{ row }">
                        {{ row.dataType === 'login' ? '-' : row.totalCount }}
                    </template>
                </el-table-column>
                <el-table-column prop="cleanCount" label="清洗数" width="90" align="center">
                    <template #default="{ row }">
                        {{ row.dataType === 'login' ? '-' : row.cleanCount }}
                    </template>
                </el-table-column>
                <el-table-column prop="outlierCount" label="异常剔除数" width="110" align="center">
                    <template #default="{ row }">
                        {{ row.dataType === 'login' ? '-' : row.outlierCount }}
                    </template>
                </el-table-column>
                <el-table-column prop="vectorCount" label="向量化数" width="100" align="center">
                    <template #default="{ row }">
                        {{ row.dataType === 'login' ? '-' : row.vectorCount }}
                    </template>
                </el-table-column>
                <el-table-column prop="status" label="结果" width="90">
                    <template #default="{ row }">
                        <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
                            {{ row.status === 'success' ? '成功' : '失败' }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="message" label="详情" min-width="200" show-overflow-tooltip />
            </el-table>

            <el-pagination
                class="log-pagination"
                background
                layout="total, sizes, prev, pager, next, jumper"
                :total="total"
                :page-size="queryForm.pageSize"
                :current-page="queryForm.pageNum"
                :page-sizes="[10, 20, 50, 100]"
                @current-change="handlePageChange"
                @size-change="handleSizeChange"
            />
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminAPI } from '@/api/admin-api'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const queryForm = reactive({
    dataType: '',
    status: '',
    timeRange: [] as string[],
    pageNum: 1,
    pageSize: 10,
})

async function fetchLogList() {
    loading.value = true
    try {
        const startTime = queryForm.timeRange?.[0] || ''
        const endTime = queryForm.timeRange?.[1] || ''
        const resp = await adminAPI.getLogList({
            pageNum: queryForm.pageNum,
            pageSize: queryForm.pageSize,
            dataType: queryForm.dataType || '',
            status: queryForm.status || '',
            startTime,
            endTime,
        })
        if (resp && (resp.code === 200 || resp.code === '200')) {
            const data = resp.data || {}
            tableData.value = data.list || []
            total.value = data.total || 0
        } else {
            tableData.value = []
            total.value = 0
            ElMessage.error(resp?.msg || '获取日志列表失败')
        }
    } catch (_e) {
        tableData.value = []
        total.value = 0
        ElMessage.error('查询日志失败，请检查网络')
    } finally {
        loading.value = false
    }
}

function handleQuery() {
    queryForm.pageNum = 1
    fetchLogList()
}

function handleReset() {
    queryForm.dataType = ''
    queryForm.status = ''
    queryForm.timeRange = []
    queryForm.pageNum = 1
    queryForm.pageSize = 10
    fetchLogList()
}

function handlePageChange(page: number) {
    queryForm.pageNum = page
    fetchLogList()
}

function handleSizeChange(size: number) {
    queryForm.pageNum = 1
    queryForm.pageSize = size
    fetchLogList()
}

function formatTime(time: string): string {
    if (!time) return ''
    if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(time)) {
        return time
    }
    try {
        const d = new Date(time)
        if (isNaN(d.getTime())) return time
        const y = d.getFullYear()
        const M = String(d.getMonth() + 1).padStart(2, '0')
        const D = String(d.getDate()).padStart(2, '0')
        const h = String(d.getHours()).padStart(2, '0')
        const m = String(d.getMinutes()).padStart(2, '0')
        const s = String(d.getSeconds()).padStart(2, '0')
        return `${y}-${M}-${D} ${h}:${m}:${s}`
    } catch {
        return time
    }
}

onMounted(() => {
    fetchLogList()
})
</script>

<style lang="less" scoped>
.admin-module {
    padding: 4px 2px;
}
.filter-form {
    margin-bottom: 12px;
}
.log-pagination {
    margin-top: 15px;
    justify-content: flex-end;
}
</style>
