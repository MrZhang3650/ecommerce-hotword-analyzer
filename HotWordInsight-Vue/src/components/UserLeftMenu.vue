<template>
    <div class="zcm-sidebar__inner">
        <el-menu 
            :collapseTransition="false" 
            class="zcm-sidebar__menu" 
            background-color="#263238"
            active-text-color="#409eff" 
            text-color="#8a979e" 
            :default-active="activeMenu"
            router
        >
            <el-menu-item index="/user/collection">
                <el-icon>
                    <Download />
                </el-icon>
                <span>数据采集</span>
            </el-menu-item>
            <!-- <el-menu-item index="/user/preprocess">
                <el-icon>
                    <Operation />
                </el-icon>
                <span>数据预处理</span>
            </el-menu-item> -->
            <el-menu-item index="/user/cluster">
                <el-icon>
                    <PieChart />
                </el-icon>
                <span>聚类分析</span>
            </el-menu-item>
            <!-- <el-menu-item index="/user/association">
                <el-icon>
                    <Connection />
                </el-icon>
                <span>关联分析</span>
            </el-menu-item> -->
            <el-menu-item index="/user/visualization">
                <el-icon>
                    <DataLine />
                </el-icon>
                <span>数据可视化</span>
            </el-menu-item>
            <el-menu-item index="/user/account">
                <el-icon>
                    <User />
                </el-icon>
                <span>个人信息</span>
            </el-menu-item>
        </el-menu>
    </div>
</template>

<script lang="ts" setup>
import { Download, Operation, PieChart, Connection, DataLine, User } from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => {
    if (route.path.startsWith('/user/account')) return '/user/account'
    if (route.path.startsWith('/user/visualization')) return '/user/visualization'
    if (route.path.startsWith('/user/association')) return '/user/association'
    if (route.path.startsWith('/user/cluster')) return '/user/cluster'
    if (route.path.startsWith('/user/preprocess')) return '/user/preprocess'
    if (route.path.startsWith('/user/collection')) return '/user/collection'
    return '/user/collection'
})
</script>

<style scoped>
.zcm-sidebar__menu {
    border-right: none;
}

.el-menu-item {
    height: 60px;
    line-height: 60px;
    margin: 8px 10px;
    border-radius: 8px;
    transition: all 0.3s ease;
}

.el-menu-item:hover {
    background-color: rgba(64, 158, 255, 0.1) !important;
}

.el-menu-item.is-active {
    background-color: rgba(64, 158, 255, 0.2) !important;
    font-weight: 600;
}

.el-menu-item .el-icon {
    margin-right: 12px;
    font-size: 18px;
}

@media (max-width: 768px) {
    .el-menu-item {
        height: 50px;
        line-height: 50px;
    }
    
    .el-menu-item .el-icon {
        font-size: 16px;
        margin-right: 8px;
    }
    
    .el-menu-item span {
        font-size: 14px;
    }
}
</style>
