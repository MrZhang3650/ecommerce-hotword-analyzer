<template>
    <div class="zcm-sidebar__inner">
        <el-menu :collapseTransition="false" class="zcm-sidebar__menu" background-color="#263238"
            active-text-color="#fff" text-color="#8a979e" :default-active="activeMenu">
            <el-menu-item index="welcome" @click="$router.push({ path: '/welcome' })">
                <el-icon>
                    <Document />
                </el-icon>
                <span>首页</span>
            </el-menu-item>
            <!-- <el-sub-menu index="admin-users" :popper-class="'pdm-sidebar--dark-popper'">
                <template #title>
                    <el-icon>
                        <Document />
                    </el-icon>
                    <span>管理员信息管理</span>
                </template> -->
                <el-menu-item index="admin" @click="$router.push({ path: '/admin' })">
                    <el-icon>
                        <Document />
                    </el-icon>
                    <span>管理员信息管理</span>
                </el-menu-item>
            <!-- </el-sub-menu> -->
            <el-menu-item index="data-management" @click="$router.push({ path: '/data-management' })">
                <el-icon>
                    <FolderOpened />
                </el-icon>
                <span>数据管理</span>
            </el-menu-item>
            <el-menu-item index="log-view" @click="$router.push({ path: '/log-view' })">
                <el-icon>
                    <List />
                </el-icon>
                <span>日志查看</span>
            </el-menu-item>
            <el-menu-item index="system-monitor" @click="$router.push({ path: '/system-monitor' })">
                <el-icon>
                    <Monitor />
                </el-icon>
                <span>系统监控</span>
            </el-menu-item>
        </el-menu>
    </div>
</template>
<script lang="ts" setup>
import { Document, FolderOpened, List, Monitor } from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => {
    if (route.path.startsWith('/system-monitor')) return 'system-monitor'
    if (route.path.startsWith('/log-view')) return 'log-view'
    if (route.path.startsWith('/data-management')) return 'data-management'
    if (route.path.startsWith('/admin')) return 'admin'
    if (route.path.startsWith('/welcome')) return 'welcome'
    return 'welcome'
})
</script>
