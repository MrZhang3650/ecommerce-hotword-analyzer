import { get } from '@/utils/request'

// 可视化相关接口
export const visualApi = {
  getHotwordSource: (params?: any) => {
    return get('/visual/hotword/source', params)
  },
  getHotwordFrequency: (params?: any) => {
    return get('/visual/hotword/frequency', params)
  }
}

// 响应数据类型
export interface ChartData {
  name: string
  value: number
  sales?: number
}