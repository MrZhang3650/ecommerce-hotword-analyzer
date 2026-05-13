<template>
    <div class="user-module">

        <el-row :gutter="16">
            <el-col :xs="24" :md="10">
                <el-card shadow="never" class="sub-card">
                    <template #header>个人信息</template>
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="用户名">{{ admin.username || '—' }}</el-descriptions-item>
                        <el-descriptions-item label="角色">
                            <el-tag :type="admin.role === 'user' ? 'success' : 'warning'" size="small">
                                {{ roleLabel }}
                            </el-tag>
                        </el-descriptions-item>
                        <el-descriptions-item label="用户 ID">{{ admin.id || '—' }}</el-descriptions-item>
                    </el-descriptions>
                </el-card>
            </el-col>
            <el-col :xs="24" :md="14">
                <el-card shadow="never" class="sub-card">
                    <template #header>修改密码</template>
                    <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 420px">
                        <el-form-item label="原密码" prop="oldPassword">
                            <el-input v-model="pwdForm.oldPassword" type="password" show-password autocomplete="off" />
                        </el-form-item>
                        <el-form-item label="新密码" prop="newPassword">
                            <el-input v-model="pwdForm.newPassword" type="password" show-password autocomplete="off" />
                        </el-form-item>
                        <el-form-item label="确认密码" prop="confirmPassword">
                            <el-input v-model="pwdForm.confirmPassword" type="password" show-password autocomplete="off" />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="primary" :loading="submitting" @click="submitPassword">保存</el-button>
                        </el-form-item>
                    </el-form>
                </el-card>
            </el-col>
        </el-row>

        <el-card shadow="never" class="sub-card sub-card--perm">
            <template #header>权限与可访问功能</template>
            <p class="perm-intro">当前为 <strong>普通用户</strong>，可在以下模块内操作（实际以服务端鉴权为准）：</p>
            <el-tag v-for="m in userModules" :key="m" class="perm-tag" type="info" effect="plain">{{ m }}</el-tag>
        </el-card>
    </div>
</template>

<script lang="ts" setup>
import { reactive, ref, computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useAdminStore } from '@/stores/admin'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { userApi } from '@/api/user-api'
import { adminAPI } from '@/api/admin-api'
import router from '@/router'

const adminStore = useAdminStore()
const { admin } = storeToRefs(adminStore)

const roleLabel = computed(() => (admin.value.role === 'user' ? '普通用户' : '管理员'))

const userModules = [
    '数据采集',
    '聚类分析',
    '数据可视化展示',
    '个人信息管理',
]

const pwdFormRef = ref<FormInstance>()
const submitting = ref(false)
const pwdForm = reactive({
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
})

const pwdRules: FormRules = {
    oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
    newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '至少 6 位', trigger: 'blur' },
    ],
    confirmPassword: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        {
            validator: (_r, v, cb) => {
                if (v !== pwdForm.newPassword) cb(new Error('两次密码不一致'))
                else cb()
            },
            trigger: 'blur',
        },
    ],
}

function sleep(ms: number) {
    return new Promise((resolve) => setTimeout(resolve, ms))
}

async function submitPassword() {
    if (submitting.value) return
    const ok = await pwdFormRef.value?.validate().catch(() => false)
    if (!ok) return

    try {
        submitting.value = true
        const result = await userApi.changePassword({
            oldPassword: pwdForm.oldPassword,
            newPassword: pwdForm.newPassword,
        })
        // request.ts 响应拦截器已返回 response.data
        if ((result as any)?.code === 200) {
            ElMessage.success((result as any)?.msg || '密码修改成功，请重新登录')
        } else {
            ElMessage.error((result as any)?.msg || '密码修改失败')
            return
        }
        pwdForm.oldPassword = ''
        pwdForm.newPassword = ''
        pwdForm.confirmPassword = ''
        ElMessage.info('2 秒后将自动退出并跳转到登录页')
        await sleep(2000)

        // 修改密码后强制退出，避免旧登录态继续使用。
        try {
            await adminAPI.loginout({})
        } catch (_e) {
            // 即使后端退出接口失败，也要清本地状态并跳转登录页。
        }
        adminStore.loginout()
        await router.replace('/login')
    } finally {
        submitting.value = false
    }
}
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
.sub-card {
    border-radius: 8px;
    margin-bottom: 16px;
}
.sub-card--perm {
    margin-bottom: 0;
}
.perm-intro {
    margin: 0 0 12px;
    font-size: 14px;
    color: #606266;
}
.perm-tag {
    margin: 0 8px 8px 0;
}
</style>
