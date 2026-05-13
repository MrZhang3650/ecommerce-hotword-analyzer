<template>
    <div class="header">
        <div class="header-menu">
            <div class="header-loge">
                <div class="header-title">{{ headerTitle }}</div>
            </div>
        </div>
        <div class="header-rinfo">
                当前角色：{{ roleText }}，用户名：
                <span>{{ admin.username}}</span>
                <span class="header-exit">
                    <a @click="loginOut()">退出</a>
                </span>
            </div>
    </div>
</template>

<script setup lang="ts">
import { adminAPI } from '@/api/admin-api';
import { useAdminStore } from '@/stores/admin';
import { storeToRefs } from 'pinia';
import { computed } from 'vue';
const adminStore = useAdminStore();
const { admin } = storeToRefs(adminStore);

const headerTitle = computed(() => {
    return admin.value.role === 'user' ? '热词洞察' : '热词洞察后台管理系统';
});

const roleText = computed(() => {
    return admin.value.role === 'admin' ? '管理员' : '用户';
});

 async function loginOut() {
      try {
        // 检查 admin.value 是否存在
        if (!admin.value) {
            console.error('用户信息不存在');
            window.location.href = '/login';
            return;
        }
        // 退出登录不需要参数
        await adminAPI.loginout();
        window.location.href = '/login';
    } catch (error) {
        console.error('退出登录失败:', error);
        // 即使退出登录失败，也跳转到登录页面
        window.location.href = '/login';
    }finally{
       useAdminStore().loginout() // 重置 store 状态
    }
}
</script>
