/**
 * 响应数据处理工具
 */

/**
 * 解析响应数据，处理不同的响应结构
 * @param resp 响应数据
 * @returns 解析后的数据
 */
export function unwrapResponsePayload(resp: any) {
    // 兼容不同的响应结构
    if (resp && (resp.code !== undefined || resp.data !== undefined)) {
        if (resp.data && (resp.data.code !== undefined || resp.data.data !== undefined)) {
            return resp.data;
        }
        return resp;
    }
    return resp?.data || resp;
}

/**
 * 检查响应是否成功
 * @param resp 响应数据
 * @returns 是否成功
 */
export function isResponseSuccess(resp: any): boolean {
    const payload = unwrapResponsePayload(resp);
    return payload && (payload.code === 200 || payload.code === '200');
}

/**
 * 获取响应数据
 * @param resp 响应数据
 * @returns 响应数据
 */
export function getResponseData(resp: any) {
    const payload = unwrapResponsePayload(resp);
    return payload?.data || payload;
}
