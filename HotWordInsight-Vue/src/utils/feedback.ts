import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 操作反馈工具
 */
export const useFeedback = {
    /**
     * 成功提示
     * @param message 提示信息
     */
    success(message: string = '操作成功') {
        ElMessage.success({
            message,
            duration: 2000
        })
    },

    /**
     * 错误提示
     * @param message 提示信息
     */
    error(message: string = '操作失败') {
        ElMessage.error({
            message,
            duration: 3000
        })
    },

    /**
     * 警告提示
     * @param message 提示信息
     */
    warning(message: string = '警告信息') {
        ElMessage.warning({
            message,
            duration: 2500
        })
    },

    /**
     * 信息提示
     * @param message 提示信息
     */
    info(message: string = '信息提示') {
        ElMessage.info({
            message,
            duration: 2000
        })
    },

    /**
     * 确认对话框
     * @param message 确认信息
     * @param title 标题
     * @returns Promise<boolean>
     */
    async confirm(
        message: string = '确定要执行此操作吗？',
        title: string = '提示'
    ): Promise<boolean> {
        try {
            await ElMessageBox.confirm(message, title, {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            })
            return true
        } catch (e) {
            return false
        }
    },

    /**
     * 提示对话框
     * @param message 提示信息
     * @param title 标题
     * @returns Promise<void>
     */
    async alert(
        message: string = '提示信息',
        title: string = '提示'
    ): Promise<void> {
        await ElMessageBox.alert(message, title, {
            confirmButtonText: '确定'
        })
    }
}

/**
 * 操作结果处理
 * @param success 是否成功
 * @param successMessage 成功消息
 * @param errorMessage 失败消息
 */
export function handleOperationResult(
    success: boolean,
    successMessage: string = '操作成功',
    errorMessage: string = '操作失败'
) {
    if (success) {
        useFeedback.success(successMessage)
    } else {
        useFeedback.error(errorMessage)
    }
}

/**
 * 网络错误处理
 * @param error 错误对象
 * @param defaultMessage 默认错误信息
 */
export function handleNetworkError(error: any, defaultMessage: string = '网络连接错误') {
    const errorMsg = error?.message || error?.msg || defaultMessage
    useFeedback.error(errorMsg)
    console.error('网络错误:', error)
}