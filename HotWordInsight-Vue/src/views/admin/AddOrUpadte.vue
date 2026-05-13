<template>
    <el-dialog v-model="visible" :title="!form.id ? '新增' : '编辑'" width="30%">
        <el-form :rules="rules" :model="form" label-width="100px" ref="formRef">
            <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" style="width: 50%;" />
            </el-form-item>

            <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" style="width: 50%;" />
            </el-form-item>

            <el-form-item label="角色" prop="role">
                <el-select v-model="form.role" placeholder="请选择" style="width: 50%;">
                    <el-option label="管理员" value="admin" />
                    <el-option label="用户" value="user" />
                </el-select>
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" style="width: 50%;" />
            </el-form-item>

            <el-form-item label="创建时间" prop="createTime">
                <div class="demo-datetime-picker">
                    <div class="block">
                        <el-date-picker v-model="form.createTime" style="width: 85%;" type="datetime"
                            placeholder="请选择创建时间" />
                    </div>
                </div>
            </el-form-item>

            <el-form-item label="更改时间" prop="updateTime">
                <div class="demo-datetime-picker">
                    <div class="block">
                        <el-date-picker v-model="form.updateTime" style="width: 85%;" type="datetime"
                            placeholder="请选择更改时间" />
                    </div>
                </div>
            </el-form-item>
        </el-form>

        <template #footer>
            <div class="dialog-footer">
                <el-button @click="visible = false">取消</el-button>
                <el-button type="primary" @click="onSubmit()" :loading="btnLoading">
                    确定
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { adminAPI } from '@/api/admin-api';
import { ElMessage } from 'element-plus'

//公开父组件可以调用的方法
defineExpose({ showModel })

//是否显示窗口
const visible = ref(false)
const btnLoading = ref(false)
const emit = defineEmits(['refresh'])
function showModel(row: any) {
    if (row) {
        Object.assign(form, row);
    } else {
        Object.assign(form, formDefault);
    }
    visible.value = true
}

//表单组件
const formRef = ref();

//表单初始值
const formDefault = {
    id: undefined,
    username: undefined,
    password: undefined,
    role: undefined,
    email: undefined,
    createTime: undefined,
    updateTime: undefined
}

let form = reactive({ ...formDefault })

// 辅助函数：将 Date 对象格式化为 yyyy-MM-dd HH:mm:ss
const formatDateTime = (date: Date | string) => {
    if (!date) return '';
    // 如果已经是字符串（虽然这里不太可能，因为 el-date-picker 返回的是 Date），直接返回
    if (typeof date === 'string') return date;
    const d = new Date(date);
    const pad = (n: number) => n < 10 ? '0' + n : n;
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

function onSubmit() {
    formRef.value.validate().then(async () => {
        try {
            btnLoading.value = true;
            if (form.id) {
                //修改
                // 1. 创建一个新的对象用于提交，避免直接修改 form 影响页面显示
                const submitData = {
                    ...form,
                    // 2. 将时间对象转换为字符串
                    createTime: formatDateTime(form.createTime as any),
                    updateTime: formatDateTime(form.updateTime as any)
                };
                // 3. 发送请求
                const responses = await adminAPI.updateUserInfo(submitData);
                console.log("后端返回的数据：" + responses.data.code)
                if (responses.data.code == 200) {
                    ElMessage.success('修改成功')
                    visible.value = false
                    emit('refresh')
                } else {
                    ElMessage.error('修改失败，' + responses.data.msg)
                }
            } else {
                //新增
                // 1. 创建一个新的对象用于提交，避免直接修改 form 影响页面显示
                const submitData = {
                    ...form,
                    // 2. 将时间对象转换为字符串
                    createTime: formatDateTime(form.createTime as any),
                    updateTime: formatDateTime(form.updateTime as any)
                };
                // 3. 发送请求
                const responses = await adminAPI.addUserInfo(submitData);
                console.log("后端返回的数据：" + responses.data.code)
                if (responses.data.code == 200) {
                    ElMessage.success('提交成功')
                    visible.value = false
                    emit('refresh')
                } else {
                    ElMessage.error('提交失败，' + responses.data.msg)
                }
            }
        } catch (e) {
            console.log('提交失败：', e);
        } finally {
            btnLoading.value = false;
        }
    });
}
//表单校验
const rules = reactive({
        username: [
            {
                required: true,
                message: '请输入用户名',
                trigger: 'blur',
            },
        ],
        password: [
            {
                required: true,
                message: '请输入密码',
                trigger: 'blur',
            },
        ],
        role: [
            {
                required: true,
                message: '请输入角色',
                trigger: 'blur',
            },
        ],
        email: [
            {
                required: true,
                message: '请输入邮箱',
                trigger: 'blur',
            },
        ],
        createTime: [
            {
                required: true,
                message: '请输入创建时间',
                trigger: 'change',
            },
        ],
        updateTime: [
            {
                required: true,
                message: '请输入更改时间',
                trigger: 'change',
            },
        ],
    })

</script>