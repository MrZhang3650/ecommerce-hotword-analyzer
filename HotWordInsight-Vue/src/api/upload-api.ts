import { post, upload } from '@/utils/request'

export interface HotwordDataItem {
  id?: number
  taskId: number
  keyword: string
  heat: number
  productCount: number
  products: string
  createTime?: string
}

export const uploadApi = {
  uploadFile: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return upload('/api/upload/csv', formData)
  },
}

export const hotwordDataApi = {
  list: (params: { taskId?: number; keyword?: string }, pageNum: number, pageSize: number) => {
    return post(`/hotworddata/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },
  detail: (id: number) => {
    return post(`/hotworddata/detail?id=${id}`, {})
  },
  add: (data: HotwordDataItem) => {
    return post('/hotworddata/add', data)
  },
  update: (data: HotwordDataItem) => {
    return post('/hotworddata/update', data)
  },
  del: (ids: number[]) => {
    const query = ids.map(id => `ids=${id}`).join('&')
    return post(`/hotworddata/del?${query}`, {})
  },
}