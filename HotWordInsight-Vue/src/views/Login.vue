<template>
    <div class="login-container">
        <div class="login-container-content">
            <div class="login-container-content-bg">
                <div class="login-container-content-top">
                    <div>
                        <div style="text-align: center; padding-bottom:25px ;"><img alt="logo" class="login-logo"
                                src="../assets/images/login/logo.png" style="width: 50px; height: 100%" />
                            <span class="login-title">热词洞察</span>
                        </div>
                    </div>
                </div>
                <div class="login-container-content-main">
                    <el-form :model="form" ref="formRef" :rules="rules" size="large">
                        <el-form-item prop="username" height="80px">
                            <el-input :prefix-icon="User" v-model="form.username" style="width: 368px; height: 40px;"
                                placeholder="用户名" @keyup.enter="onSubmit" />
                        </el-form-item>
                        <el-form-item prop="password">
                            <el-input :prefix-icon="Lock" v-model="form.password" style="width: 368px; height: 40px;" placeholder="密码" @keyup.enter="onSubmit" show-password />
                        </el-form-item>
                        <el-form-item prop="captchaCode">
                            <div style="display: flex; justify-items: flex-start;">
                                <el-input style="width: 268px; height: 40px;font-size: 16px;" v-model="form.captchaCode"
                                    placeholder="验证码" @keyup.enter="onSubmit" />
                                <img :src="captchaImage" @click="getCaptcha"
                                    style="width: 100px; height: 40px; margin-left: 10px; cursor: pointer;" alt="验证码" />
                            </div>
                        </el-form-item>
                        <el-form-item>
                            <el-button style="width: 368px; height: 40px; font-size: 16px;" type="primary"
                                :loading="btnLoading" @click="onSubmit">登 录</el-button>
                        </el-form-item>
                    </el-form>
                </div>
            </div>
        </div>
    </div>
</template>
<script lang="ts" setup>
import { Lock, User } from '@element-plus/icons-vue';
import { reactive, ref, onMounted } from 'vue';
import { commonApi } from '@/api/common-api';
import { adminAPI } from '@/api/admin-api';
import { ElMessage } from 'element-plus';
import router from '@/router';
import { useAdminStore } from '@/stores/admin';

const captchaImage = ref('');
const formRef = ref();
const btnLoading = ref(false);
async function getCaptcha() {
    try {
        let captchaResult = await commonApi.getCaptcha();
        console.log('验证码响应结构:', captchaResult);
        console.log('captchaResult.data:', captchaResult?.data);
        // request.ts 响应拦截器已返回 response.data，直接使用即可
        captchaImage.value = (captchaResult as any)?.data?.captchaImage || (captchaResult as any)?.captchaImage;
        form.captchaId = (captchaResult as any)?.data?.captchaId || (captchaResult as any)?.captchaId;
    } catch (error) {
        console.log(error);
    }
}

const form = reactive({
    username: undefined,
    password: undefined,
    captchaId: undefined,
    captchaCode: undefined
})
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
    captchaCode: [
        {
            required: true,
            message: '请输入验证码',
            trigger: 'blur',
        },
    ],
});
function onSubmit() {
    if (btnLoading.value) return
    formRef.value.validate().then(async () => {
        try {
            btnLoading.value = true;
            let result = await adminAPI.login(form);
            console.log('登录响应:', result);
            console.log('result.code:', (result as any)?.code);
            console.log('result.data:', result?.data);
            // request.ts 响应拦截器已返回 response.data
            if ((result as any).code == 200) {
                const data = result.data;
                useAdminStore().setAdminInfo(data);
                if (data.role === 'user') {
                    router.push('/user/collection');
                } else {
                    router.push('/welcome');
                }
            } else {
                // 登录失败，显示错误信息
                ElMessage.error((result as any)?.msg || '登录失败');
                getCaptcha();
            }
        } catch (e) {
            console.log('登录异常:', e);
            getCaptcha();
        } finally {
            btnLoading.value = false;
        }
    })
}
onMounted(getCaptcha)
</script>
<style lang="less">
@import '../styles/login.less';
</style>