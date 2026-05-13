import { post, upload } from '@/utils/request'

export interface HotWordQueryParams {
  keyword?: string
  source?: string
}

export interface HotWordForm {
  id?: number
  keyword: string
  heat: number
  searchCount: number
  relatedCount: number
  source: string
  collectTime?: string | Date
}

export const hotwordApi = {
  queryHotwordPageList: (param: HotWordQueryParams, pageNum: number, pageSize: number) => {
    return post(`/hotword/list?pageNum=${pageNum}&pageSize=${pageSize}`, param)
  },
  getHotwordDetail: (id: number) => {
    return post(`/hotword/detail?id=${id}`, {})
  },
  addHotword: (param: HotWordForm) => {
    return post('/hotword/add', param)
  },
  updateHotword: (param: HotWordForm) => {
    return post('/hotword/update', param)
  },
  deleteHotword: (id: number) => {
    return post(`/hotword/del?id=${id}`, {})
  },
  importHotword: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return upload('/hotword/import', formData)
  },
}
