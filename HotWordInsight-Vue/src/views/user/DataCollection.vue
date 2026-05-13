<template>
    <div class="user-module">

        <el-card shadow="never" class="user-module__card">
            <div class="user-module__topbar">
                <span class="module-title">热词数据</span>
                <div class="user-module__topbar-actions">
                    <el-button :icon="Download" @click="openTemplateDialog">下载模板</el-button>
                    <el-button :icon="Upload" @click="openImportDialog">导入数据</el-button>
                </div>
            </div>

            <el-form :inline="true" :model="hotwordQueryForm" class="product-query">
                <el-form-item label="热词">
                    <el-input v-model="hotwordQueryForm.keyword" placeholder="请输入热词（模糊查询）" clearable />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="onSearchHotword">查询</el-button>
                    <el-button :icon="CirclePlus" @click="openHotwordAddDialog">新增</el-button>
                    <el-button type="danger" :icon="Delete" @click="batchDeleteHotword">批量删除</el-button>
                </el-form-item>
            </el-form>

            <el-table border stripe v-loading="hotwordLoading" :data="hotwordTableData" style="width: 100%"
                :header-cell-style="{ background: '#f5f7fa' }" @selection-change="handleHotwordSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="keyword" label="热词" min-width="180" />
                <el-table-column prop="heat" label="热度值" min-width="100" align="center" />
                <el-table-column prop="productCount" label="关联商品数" min-width="110" align="center" />
                <el-table-column label="关联商品" min-width="200">
                    <template #default="{ row }">
                        <span>{{ row.products || '-' }}</span>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="160" fixed="right">
                    <template #default="{ row }">
                        <el-button type="primary" link :icon="Edit"
                            @click="openHotwordEditDialog(row)">编辑</el-button>
                        <el-button type="danger" link :icon="Delete"
                            @click="confirmHotwordDelete(row.id)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <el-pagination class="product-pagination" background layout="prev, pager, next, total"
                :total="hotwordTotal" :page-size="hotwordQueryForm.pageSize"
                :current-page="hotwordQueryForm.pageNum" @current-change="handleHotwordCurrentPageChange" />

            <el-dialog v-model="hotwordDialogVisible" :title="hotwordIsEdit ? '编辑热词' : '新增热词'" width="520px" :close-on-click-modal="false">
                <el-form ref="hotwordDialogFormRef" :model="hotwordDialogForm" :rules="hotwordDialogRules" label-width="100px">
                    <el-form-item label="热词文本" prop="keyword">
                        <el-input v-model="hotwordDialogForm.keyword" placeholder="请输入热词文本" />
                    </el-form-item>
                    <el-form-item label="热度值" prop="heat">
                        <el-input-number v-model="hotwordDialogForm.heat" :min="0" style="width: 100%" />
                    </el-form-item>
                    <el-form-item label="关联商品数" prop="productCount">
                        <el-input-number v-model="hotwordDialogForm.productCount" :min="0" style="width: 100%" />
                    </el-form-item>
                    <el-form-item label="关联商品" prop="products">
                        <el-input v-model="hotwordDialogForm.products" placeholder="请输入关联商品，逗号分隔" />
                    </el-form-item>
                </el-form>
                <template #footer>
                    <el-button @click="hotwordDialogVisible = false">取消</el-button>
                    <el-button type="primary" :loading="hotwordDialogSubmitting" @click="submitHotwordDialog">确定</el-button>
                </template>
            </el-dialog>

            <el-dialog v-model="templateDialogVisible" title="下载模板" width="420px">
                <el-form :model="templateForm" label-width="80px">
                    <el-form-item label="文件格式">
                        <el-radio-group v-model="templateForm.fileType">
                            <el-radio value="excel">Excel (.xlsx)</el-radio>
                            <el-radio value="csv">CSV (.csv)</el-radio>
                        </el-radio-group>
                    </el-form-item>
                </el-form>
                <div class="template-preview">
                    <p class="template-preview__title">模板格式预览：</p>
                    <el-table :data="templatePreviewData" border size="small" max-height="200">
                        <el-table-column prop="keyword" label="热词" width="140" />
                        <el-table-column prop="heat" label="热度值" width="90" align="center" />
                        <el-table-column prop="productCount" label="关联商品数" width="110" align="center" />
                        <el-table-column prop="products" label="关联商品" min-width="180" />
                    </el-table>
                </div>
                <template #footer>
                    <el-button @click="templateDialogVisible = false">取消</el-button>
                    <el-button type="primary" :loading="templateDownloading" @click="downloadTemplate">下载模板</el-button>
                </template>
            </el-dialog>

            <el-dialog v-model="importDialogVisible" title="导入数据" width="520px" :close-on-click-modal="false">
                <el-upload
                    drag
                    :auto-upload="false"
                    :limit="1"
                    :on-change="handleUploadChange"
                    :on-remove="handleUploadRemove"
                    accept=".csv,.xls,.xlsx"
                >
                    <el-icon :size="48" color="#409eff"><Upload /></el-icon>
                    <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                    <template #tip>
                        <div class="el-upload__tip">
                            仅支持 .csv / .xls / .xlsx 格式，文件大小不超过 10MB
                        </div>
                    </template>
                </el-upload>
                <template #footer>
                    <el-button @click="importDialogVisible = false">取消</el-button>
                    <el-button type="primary" :loading="importing" @click="submitImport">开始导入</el-button>
                </template>
            </el-dialog>

            <el-dialog v-model="importResultVisible" title="导入结果" width="750px">
                <div v-if="importResult.success">
                    <p style="margin-bottom:12px">
                        任务ID：<el-tag type="success">{{ importResult.taskId }}</el-tag>
                        &nbsp;预览（前 {{ importResult.preview.length }} 条）：
                    </p>
                    <el-table :data="importResult.preview" border stripe size="small" max-height="400">
                        <el-table-column type="index" label="#" width="50" />
                        <el-table-column prop="keyword" label="热词" min-width="140" />
                        <el-table-column prop="heat" label="热度值" width="100" align="center" />
                        <el-table-column prop="productCount" label="关联商品数" width="120" align="center" />
                        <el-table-column prop="products" label="关联商品" min-width="180">
                            <template #default="{ row }">{{ row.products || '-' }}</template>
                        </el-table-column>
                    </el-table>
                </div>
                <div v-else>
                    <el-alert :title="importResult.message" type="error" show-icon :closable="false" />
                </div>
                <template #footer>
                    <el-button type="primary" @click="importResultVisible = false">确定</el-button>
                </template>
            </el-dialog>
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { Search, CirclePlus, Edit, Delete, Download, Upload } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadInstance } from 'element-plus'
import dayjs from 'dayjs'
import { uploadApi, hotwordDataApi, type HotwordDataItem } from '@/api/upload-api'
import * as XLSX from 'xlsx'
import { unwrapResponsePayload } from '@/utils/response'

const hotwordLoading = ref(false)

function normalizeQueryValue(v: string | null | undefined): string | undefined {
    const s = (v ?? '').trim()
    return s || undefined
}

const hotwordQueryForm = reactive({
    keyword: '',
    pageNum: 1,
    pageSize: 20,
})

const hotwordTableData = ref<any[]>([])
const hotwordTotal = ref(0)
const hotwordSelectedRows = ref<any[]>([])

const hotwordDialogVisible = ref(false)
const hotwordIsEdit = ref(false)
const hotwordDialogSubmitting = ref(false)
const hotwordDialogFormRef = ref<FormInstance | null>(null)
const hotwordDialogForm = reactive<HotwordDataItem>({
    id: undefined,
    taskId: 0,
    keyword: '',
    heat: 0,
    productCount: 0,
    products: '',
})

const hotwordDialogRules = reactive<FormRules<typeof hotwordDialogForm>>({
    keyword: [
        { required: true, message: '请输入热词文本', trigger: 'blur' },
        { max: 100, message: '热词文本长度不能超过100个字符', trigger: 'blur' },
    ],
    heat: [
        { required: true, type: 'number', min: 0, message: '热度值不能为空且不小于0', trigger: 'blur' },
    ],
    productCount: [
        { required: true, type: 'number', min: 0, message: '关联商品数不能为空且不小于0', trigger: 'blur' },
    ],
})

const templateDialogVisible = ref(false)
const templateDownloading = ref(false)
const templateForm = reactive({
    fileType: 'excel',
})

const templatePreviewData = [
    { keyword: '连衣裙', heat: 5800, productCount: 45, products: '碎花裙,吊带裙,A字裙' },
    { keyword: '蓝牙耳机', heat: 4200, productCount: 32, products: '降噪耳机,运动耳机' },
    { keyword: '小众香薰', heat: 1200, productCount: 3, products: '无火香薰,精油' },
]

const importDialogVisible = ref(false)
const importing = ref(false)
const importForm = reactive({
    file: null as File | null,
})

const importResultVisible = ref(false)
const importResult = ref({
    success: false,
    message: '',
    taskId: 0 as number,
    preview: [] as any[],
})

function openTemplateDialog() {
    templateForm.fileType = 'excel'
    templateDialogVisible.value = true
}

function getTemplateHeaders() {
    return ['热词', '热度值', '关联商品数', '关联商品']
}

function downloadBlob(filename: string, blob: Blob) {
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
}

async function downloadTemplate() {
    if (templateDownloading.value) return
    try {
        templateDownloading.value = true
        const headers = getTemplateHeaders()
        const sampleRows = templatePreviewData.map(item => [
            item.keyword,
            String(item.heat),
            String(item.productCount),
            item.products
        ])
        if (templateForm.fileType === 'csv') {
            const csv = '\ufeff' + [headers, ...sampleRows].map(row => row.join(',')).join('\n') + '\n'
            const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
            downloadBlob('热词导入模板.csv', blob)
            ElMessage.success('模板下载成功')
            templateDialogVisible.value = false
            return
        }
        const wb = XLSX.utils.book_new()
        const sheetData = [headers, ...sampleRows]
        const ws = XLSX.utils.aoa_to_sheet(sheetData)
        ws['!cols'] = [{ wch: 18 }, { wch: 12 }, { wch: 14 }, { wch: 30 }]
        ws['!rows'] = [{ hpt: 24 }]
        XLSX.utils.book_append_sheet(wb, ws, '热词数据模板')
        const out = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
        const blob = new Blob([out], {
            type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        })
        downloadBlob('热词导入模板.xlsx', blob)
        ElMessage.success('模板下载成功')
        templateDialogVisible.value = false
    } catch (_e) {
        ElMessage.error('模板生成失败，请重试')
    } finally {
        templateDownloading.value = false
    }
}

function openImportDialog() {
    importForm.file = null
    importDialogVisible.value = true
}

function handleUploadChange(file: any) {
    importForm.file = file.raw as File
}

function handleUploadRemove() {
    importForm.file = null
}

async function submitImport() {
    if (!importForm.file) { ElMessage.warning('请选择要导入的文件'); return }
    const file = importForm.file
    const ext = file.name.split('.').pop()?.toLowerCase() || ''
    if (!['csv', 'xls', 'xlsx'].includes(ext)) {
        ElMessage.error('仅支持 .csv/.xls/.xlsx 文件')
        return
    }
    if (file.size > 10 * 1024 * 1024) {
        ElMessage.error('文件大小不能超过10MB')
        return
    }
    if (importing.value) return
    try {
        importing.value = true
        const resp: any = await uploadApi.uploadFile(file)
        const payload = unwrapResponsePayload(resp)
        if (Number(payload?.code) === 200 && payload?.data) {
            const { taskId, preview } = payload.data
            ElNotification({
                title: '导入成功',
                message: `任务已创建，预览前 ${preview?.length || 0} 条数据`,
                type: 'success',
            })
            importResult.value = {
                success: true,
                message: `导入完成`,
                taskId: taskId,
                preview: preview || [],
            }
            importResultVisible.value = true
            onSearchHotword()
        } else {
            ElMessage.error(payload?.msg || '导入失败')
        }
    } catch (_e) {
        ElMessage.error('导入失败，请检查网络或文件格式')
    } finally {
        importing.value = false
        importDialogVisible.value = false
    }
}

onMounted(() => {
    onSearchHotword()
})

async function getHotwordList() {
    hotwordLoading.value = true
    const resp: any = await hotwordDataApi.list(
        { keyword: normalizeQueryValue(hotwordQueryForm.keyword) },
        hotwordQueryForm.pageNum,
        hotwordQueryForm.pageSize
    )
    const payload = unwrapResponsePayload(resp)
    if (Number(payload?.code) === 200) {
        hotwordTableData.value = payload?.data?.list || []
        hotwordTotal.value = Number(payload?.data?.total || 0)
    } else {
        hotwordTableData.value = []
        hotwordTotal.value = 0
        ElMessage.error(payload?.msg || '获取数据失败')
    }
    hotwordLoading.value = false
}

function onSearchHotword() { hotwordQueryForm.pageNum = 1; getHotwordList() }

function handleHotwordCurrentPageChange(page: number) { hotwordQueryForm.pageNum = page; getHotwordList() }

function handleHotwordSelectionChange(rows: any[]) { hotwordSelectedRows.value = rows }

function resetHotwordDialogForm() {
    hotwordDialogForm.id = undefined
    hotwordDialogForm.taskId = 0
    hotwordDialogForm.keyword = ''
    hotwordDialogForm.heat = 0
    hotwordDialogForm.productCount = 0
    hotwordDialogForm.products = ''
}

function openHotwordAddDialog() {
    hotwordIsEdit.value = false
    hotwordDialogVisible.value = true
    resetHotwordDialogForm()
}

async function openHotwordEditDialog(row: any) {
    hotwordIsEdit.value = true
    hotwordDialogVisible.value = true
    resetHotwordDialogForm()
    hotwordDialogForm.id = row.id
    try {
        const res = await hotwordDataApi.detail(row.id)
        const payload = unwrapResponsePayload(res)
        if (Number(payload?.code) === 200 && payload?.data) {
            const d = payload.data
            hotwordDialogForm.keyword = d.keyword || ''
            hotwordDialogForm.heat = Number(d.heat ?? 0)
            hotwordDialogForm.productCount = Number(d.productCount ?? 0)
            hotwordDialogForm.products = d.products || ''
            hotwordDialogForm.taskId = Number(d.taskId ?? 0)
            return
        }
    } catch (_e) {}
    hotwordDialogForm.keyword = row.keyword || ''
    hotwordDialogForm.heat = Number(row.heat ?? 0)
    hotwordDialogForm.productCount = Number(row.productCount ?? 0)
    hotwordDialogForm.products = row.products || ''
    hotwordDialogForm.taskId = Number(row.taskId ?? 0)
}

async function submitHotwordDialog() {
    if (hotwordDialogSubmitting.value) return
    const ok = await hotwordDialogFormRef.value?.validate().catch(() => false)
    if (!ok) return
    try {
        hotwordDialogSubmitting.value = true
        if (hotwordIsEdit.value) {
            const resp: any = await hotwordDataApi.update({
                id: hotwordDialogForm.id,
                taskId: hotwordDialogForm.taskId,
                keyword: hotwordDialogForm.keyword,
                heat: Number(hotwordDialogForm.heat),
                productCount: Number(hotwordDialogForm.productCount),
                products: hotwordDialogForm.products,
            })
            const r = unwrapResponsePayload(resp)
            if (Number(r?.code) === 200) {
                ElMessage.success(r?.msg || '修改热词成功')
                hotwordDialogVisible.value = false
                getHotwordList()
                return
            }
            ElMessage.error(r?.msg || '修改热词失败')
        } else {
            const resp: any = await hotwordDataApi.add({
                taskId: 0,
                keyword: hotwordDialogForm.keyword,
                heat: Number(hotwordDialogForm.heat),
                productCount: Number(hotwordDialogForm.productCount),
                products: hotwordDialogForm.products,
            })
            const r = unwrapResponsePayload(resp)
            if (Number(r?.code) === 200) {
                ElMessage.success(r?.msg || '新增热词成功')
                hotwordDialogVisible.value = false
                getHotwordList()
                return
            }
            ElMessage.error(r?.msg || '新增热词失败')
        }
    } finally { hotwordDialogSubmitting.value = false }
}

function confirmHotwordDelete(id: number) {
    ElMessageBox.confirm('确定删除该热词吗？', '提示', {
        type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消',
    }).then(() => deleteHotwordByIds([id]))
}

async function batchDeleteHotword() {
    if (hotwordSelectedRows.value.length === 0) { ElMessage.warning('请先勾选要删除的热词'); return }
    const ids = hotwordSelectedRows.value.map((it: any) => it.id)
    ElMessageBox.confirm(`确定删除选中的 ${ids.length} 条热词数据吗？`, '提示', {
        type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消',
    }).then(() => deleteHotwordByIds(ids))
}

async function deleteHotwordByIds(ids: number[]) {
    hotwordLoading.value = true
    const resp: any = await hotwordDataApi.del(ids)
    const payload = unwrapResponsePayload(resp)
    if (Number(payload?.code) === 200) {
        ElMessage.success('删除成功')
        if (hotwordTableData.value.length === ids.length && hotwordQueryForm.pageNum > 1) {
            hotwordQueryForm.pageNum -= 1
        }
        onSearchHotword()
    } else {
        ElMessage.error(payload?.msg || '删除失败')
    }
    hotwordLoading.value = false
}
</script>

<style lang="less" scoped>
.user-module {
    padding: 4px 2px;
}
.user-module__card {
    border-radius: 8px;
}
.user-module__topbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
}
.module-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}
.user-module__topbar-actions {
    display: flex;
    gap: 10px;
}
.product-query {
    .el-form-item {
        margin-bottom: 16px;
    }
}
.product-pagination {
    margin-top: 15px;
    justify-content: center;
}
.template-preview {
    margin-top: 8px;
}
.template-preview__title {
    font-size: 13px;
    color: #606266;
    margin-bottom: 8px;
}
.range-inline {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    .range-input {
        width: 110px;
    }
    .range-sep {
        color: #909399;
    }
}
</style>