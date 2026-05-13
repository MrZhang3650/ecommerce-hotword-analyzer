<template>
    <div class="version">
        <a target="_blank" class="copyright" href="http://www.baidu.com"> @2020-{{ currentYear }} 张宸鸣毕业设计</a>
        <a target="_blank" class="version" href="http://www.baidu.com">公众号: 暂无 </a>
    </div>
</template>
<script setup>
import dayjs from 'dayjs';
const currentYear = dayjs().year();
</script>
<style lang="less" scoped>
.version,
.copyright {
    font-size: 14px;
    font-size: 14px;
    color: rgba(0, 0, 0, 0.45);

    a:hover {
        color: #0a0e14;
    }
}
</style>