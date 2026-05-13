import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios';
import { saveLocalStorage, getLocalStorage, clearLocalStorage } from '@/utils/utils';
import Constants from '@/utils/constants';
import { ElMessage, ElMessageBox } from 'element-plus';

// token的名称 需要和服务端配置的对应
const TOKEN_NAME = 'hotwordtoken';

// 创建axios对象
const request = axios.create({
    baseURL: import.meta.env.VITE_APP_API_URL,
});

// 退出系统
function logout() {
    clearLocalStorage();
    location.href = '/';
}

// 错误处理函数
function handleError(error: any) {
    // 处理 axios 错误对象
    if (error.response) {
        // 服务器返回了错误状态码
        const status = error.response.status;
        const data = error.response.data;

        if (status === 404) {
            ElMessage.closeAll();
            ElMessage.error('请求的接口不存在 (404)');
        } else if (status === 500) {
            ElMessage.closeAll();
            ElMessage.error('服务器内部错误 (500)');
        } else if (status === 403) {
            ElMessage.closeAll();
            ElMessage.error('没有权限访问该资源');
        } else if (status === 401) {
            ElMessage.closeAll();
            ElMessage.error('未授权，请重新登录');
        } else if (data?.msg) {
            ElMessage.closeAll();
            ElMessage.error(data.msg);
        } else {
            ElMessage.closeAll();
            ElMessage.error(`请求失败 (${status})`);
        }
    } else if (error.request) {
        // 请求已发出但没有收到响应
        ElMessage.closeAll();
        ElMessage.error('网络连接错误，请检查网络');
    } else {
        // 请求配置出错
        const errorMsg = error.message || error.msg || '请求失败';
        if (errorMsg.includes('timeout')) {
            ElMessage.closeAll();
            ElMessage.error('网络超时');
        } else {
            ElMessage.closeAll();
            ElMessage.error(errorMsg);
        }
    }
    return Promise.reject(error);
}

// 响应处理函数
function handleResponse(response: AxiosResponse) {
    // 如果是 blob 类型，直接返回 response.data
    if (response.config.responseType === 'blob' || (response.data && response.data instanceof Blob)) {
        return Promise.resolve(response.data);
    }

    const res = response.data;
    console.log(`res:${res?.code}`);

    if (!res) {
        return Promise.resolve(response);
    }

    if (res.code && res.code !== 200) {
        // 'token'过期或者账号已在别处登录
        if (res.code === 11012 || res.code === 11011) {
            ElMessage.closeAll();
            ElMessage.error('登录失效，请重新登录');
            setTimeout(logout, 300);
            return Promise.reject(response);
        }

        // 长时间未操作系统，需要重新登录
        if (res.code === 30001) {
            ElMessageBox.confirm('长时间未操作，请重新登录', '确认退出登录', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                logout();
            });
            setTimeout(logout, 300);
            return Promise.reject(response);
        }

        ElMessage.closeAll();
        if (res.msg) {
            ElMessage.error(res.msg);
        }
        return Promise.reject(response);
    } else {
        return Promise.resolve(res);
    }
}

// 请求拦截器
request.interceptors.request.use(
    (config) => {
        // 在发送请求之前消息头加入token
        const token = getLocalStorage(Constants.USER_TOKEN);
        if (token) {
            config.headers[TOKEN_NAME] = token;
        } else {
            delete config.headers[TOKEN_NAME];
        }
        return config;
    },
    handleError
);

// 响应拦截器
request.interceptors.response.use(
    handleResponse,
    handleError
);

// 通用请求封装
export const http = (config: AxiosRequestConfig<any>) => {
    return request.request(config);
};

// get请求封装
export const get = (url: string, params: any) => {
    return http({ url, method: 'get', params });
};

// post请求封装
export const post = (url: string, data: {}) => {
    return http({ data, url, method: 'post' });
};

// 文件上传
export const upload = (url: string, data: FormData) => {
    return http({
        data,
        url,
        method: 'post',
        headers: {
            'Content-Type': 'multipart/form-data',
        },
    });
};

// post请求返回blob
export const postBlob = (url: string, data: {}) => {
    return http({
        data,
        url,
        method: 'post',
        responseType: 'blob',
    });
};

// 导出默认实例
export default request;