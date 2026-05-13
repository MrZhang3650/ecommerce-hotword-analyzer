<template>
    <div v-if="loading" class="global-loading">
        <div class="loading-content">
            <el-loading v-model="loading" :text="message" />
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps({
    loading: {
        type: Boolean,
        default: false
    },
    message: {
        type: String,
        default: '加载中...'
    }
})

const emit = defineEmits(['update:loading'])

watch(() => props.loading, (newValue) => {
    emit('update:loading', newValue)
})
</script>

<style scoped>
.global-loading {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(255, 255, 255, 0.7);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 9999;
}

.loading-content {
    padding: 40px;
    border-radius: 8px;
    background-color: white;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>