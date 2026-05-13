<template>
    <div class="admin-module">
        <!-- <div class="admin-module__head">
            <h2>数据管理模块</h2>
            <p class="admin-module__desc">
                <strong>设计思路：</strong>对系统热词、商品、聚类结果、关联结果等核心数据进行统一管理，支持查看、清理、备份与恢复，保证数据规范与安全。
            </p>
            <div class="admin-module__impl">
                <div class="admin-module__impl-title">实现步骤</div>
                <ol>
                    <li>按数据域划分存储与访问接口，定义保留周期与归档策略。</li>
                    <li>管理端提供列表检索、批量清理与操作二次确认。</li>
                    <li>备份：定时全量/增量导出；恢复前校验版本与校验和。</li>
                    <li>关键操作写入审计日志，与「日志查看」模块联动。</li>
                </ol>
            </div>
        </div> -->

        <el-card shadow="never">
            <el-tabs v-model="activeTab" @tab-change="onTabChange">
                <el-tab-pane v-for="t in tabs" :key="t.name" :label="t.label" :name="t.name">
                    <el-space wrap style="margin-bottom: 12px">
                        <el-button type="danger" plain @click="onClean(t.label)">清理</el-button>
                        <el-button type="primary" plain @click="onBackup">备份</el-button>
                        <el-button type="warning" plain @click="onRestore">恢复</el-button>
                    </el-space>
                    <el-table :data="tableData" stripe border style="width: 100%">
                        <el-table-column prop="id" label="标识" width="120" />
                        <el-table-column prop="name" label="名称/摘要" min-width="140" />
                        <el-table-column prop="size" label="体量" width="100" />
                        <el-table-column prop="updated" label="最近更新" width="180" />
                    </el-table>
                </el-tab-pane>
            </el-tabs>
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const tabs = [
    { name: 'hotword', label: '热词数据' },
    { name: 'product', label: '商品数据' },
    { name: 'cluster', label: '聚类结果' },
    { name: 'assoc', label: '关联结果' },
] as const

const activeTab = ref<string>('hotword')

const mockByTab: Record<string, { id: string; name: string; size: string; updated: string }[]> = {
    hotword: [
        { id: 'HW-9001', name: '热词条目批次 #12', size: '2.1 MB', updated: '2026-04-11 09:20' },
        { id: 'HW-9002', name: '热词条目批次 #11', size: '1.8 MB', updated: '2026-04-10 14:05' },
    ],
    product: [
        { id: 'PD-3001', name: '商品目录快照', size: '5.4 MB', updated: '2026-04-11 08:00' },
        { id: 'PD-3002', name: 'SKU 增量', size: '640 KB', updated: '2026-04-09 19:12' },
    ],
    cluster: [
        { id: 'CL-501', name: 'KMeans++ K=4 运行结果', size: '320 KB', updated: '2026-04-10 11:40' },
    ],
    assoc: [
        { id: 'AS-701', name: '关联规则集 v3', size: '210 KB', updated: '2026-04-09 17:22' },
    ],
}

const tableData = ref(mockByTab.hotword)

function onTabChange(name: string | number) {
    tableData.value = mockByTab[String(name)] || []
}

function onClean(label: string) {
    ElMessageBox.confirm(`确定清理「${label}」相关选中数据？（演示）`, '清理确认', { type: 'warning' }).then(() => {
        ElMessage.success('演示：已触发清理任务')
    })
}

function onBackup() {
    ElMessage.info('演示：可调用后端生成备份快照')
}

function onRestore() {
    ElMessage.warning('演示：恢复前请确认备份版本与影响范围')
}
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
</style>
