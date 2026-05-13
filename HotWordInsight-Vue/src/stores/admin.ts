import { defineStore } from 'pinia'
import { computed, reactive, ref } from 'vue'
import constants from '@/utils/constants'
import { clearLocalStorage, getLocalStorage, saveLocalStorage } from '@/utils/utils'

//  `defineStore()` 的返回值的命名是自由的
// 但最好含有 store 的名字，且以 `use` 开头，以 `Store` 结尾。
// (比如 `useUserStore`，`useCartStore`，`useProductStore`)
// 第一个参数是你的应用中 Store 的唯一 ID。
export const useAdminStore = defineStore('admin', () => {
    const token = ref('')
    const admin = reactive({
        id: '',
        role: getLocalStorage(constants.USER_ROLE) || '',
        username: getLocalStorage(constants.USER_NAME) || '',
        password: ''
    })
    const getToken = computed(() => {
        if (token.value) {
            return token.value;
        }
        return getLocalStorage(constants.USER_TOKEN)
    })

    function setAdminInfo(data: any) {
        admin.id = data.id
        admin.role = data.role ?? ''
        admin.username = data.username ?? ''
        admin.password = data.password
        token.value = data.token
        saveLocalStorage(constants.USER_TOKEN, data.token)
        saveLocalStorage(constants.USER_ROLE, admin.role)
        saveLocalStorage(constants.USER_NAME, admin.username)
    }

    function loginout() {
        admin.id = ""
        admin.role = ""
        admin.username = ""
        admin.password = ""
        token.value = ""
        clearLocalStorage();
    }

    return { token, setAdminInfo, loginout,admin,getToken }
})