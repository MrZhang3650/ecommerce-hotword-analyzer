<template>
    <div class="common-layout">
        <el-container>
            <el-header style="height: 90px;">
                <Header></Header>
            </el-header>
            <el-container>
                <el-aside class="zcm-sidebar zcm-sidebar--dark">
                    <UserLeftMenu></UserLeftMenu>
                </el-aside>
                <el-container>
                    <div class="zcm-content_wrapper">
                        <el-main class="zcm-content">
                            <el-card :body-style=" siteCountent.siteCountentHeight ">
                                <router-view />
                            </el-card>
                        </el-main>
                        <el-footer class="layout-footer">
                            <Footer></Footer>
                        </el-footer>
                    </div>
                </el-container>
            </el-container>
        </el-container>
    </div>
</template>

<script setup lang="ts">
import Header from '../components/Header.vue'
import UserLeftMenu from '../components/UserLeftMenu.vue'
import Footer from '../components/Footer.vue'
import { reactive } from 'vue'
const siteCountent = reactive({
    documentClientHeight: 0,
    siteCountentHeight: {}
})

function getSiteContentHeight(){
    siteCountent.documentClientHeight = document.documentElement.clientHeight
    let height = siteCountent.documentClientHeight - 90 -100;
    siteCountent.siteCountentHeight = { minHeight: height + 'px' }
}
getSiteContentHeight();

window.onresize = function () {
    getSiteContentHeight();
}
</script>

<style lang="less">
@import url('../styles/style.less');
</style>
