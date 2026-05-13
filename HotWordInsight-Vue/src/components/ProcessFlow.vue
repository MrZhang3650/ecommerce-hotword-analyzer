<template>
    <div class="process-flow">
        <div 
            v-for="(step, index) in steps" 
            :key="step.key"
            class="flow-step"
        >
            <div class="flow-step__number">{{ index + 1 }}</div>
            <div class="flow-step__label">{{ step.label }}</div>
            <div class="flow-step__arrow" v-if="index < steps.length - 1">→</div>
        </div>
    </div>
</template>

<script lang="ts" setup>
defineProps<{
    steps: Array<{
        key: string
        label: string
    }>
}>()
</script>

<style scoped>
.process-flow {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
}

.flow-step {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    border-radius: 20px;
    background: #e6f7ff;
    transition: all 0.3s ease;
}

.flow-step__number {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: #409eff;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 600;
}

.flow-step__label {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.flow-step__arrow {
    font-size: 16px;
    color: #909399;
    margin-left: 4px;
}

@media (max-width: 768px) {
    .process-flow {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;
    }
    
    .flow-step {
        width: 100%;
        justify-content: space-between;
    }
    
    .flow-step__arrow {
        display: none;
    }
}
</style>
