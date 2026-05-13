<template>
    <div class="stat-card" :class="{ 'stat-card--full': fullWidth }">
        <div v-if="title" class="stat-card__title">{{ title }}</div>
        <div class="stat-card__value" :class="valueClass">{{ value }}</div>
        <div v-if="label" class="stat-card__label">{{ label }}</div>
        <slot></slot>
    </div>
</template>

<script lang="ts" setup>
defineProps<{
    title?: string
    value: string | number
    label?: string
    valueClass?: string
    fullWidth?: boolean
}>()
</script>

<style scoped>
.stat-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 20px;
    text-align: center;
}

.stat-card--full {
    text-align: left;
    height: 100%;
}

.stat-card__title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

.stat-card__value {
    font-size: 32px;
    font-weight: 700;
    color: #303133;
}

.stat-card__value--primary {
    color: #409EFF;
}

.stat-card__value--success {
    color: #67C23A;
}

.stat-card__value--warning {
    color: #E6A23C;
}

.stat-card__value--danger {
    color: #F56C6C;
}

.stat-card__value--info {
    color: #909399;
}

.stat-card__label {
    font-size: 14px;
    color: #606266;
    margin-top: 8px;
}
</style>
