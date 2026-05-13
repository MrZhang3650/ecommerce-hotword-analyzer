import { post, upload } from '@/utils/request'

export interface CommodityQueryParams {
  title?: string
  source?: string
  minPrice?: number
  maxPrice?: number
  collectTimeStart?: string
  collectTimeEnd?: string
}

export interface CommodityForm {
  id?: number
  itemId: string
  title: string
  price: number
  sales: number
  reviewCount: number
  seller: string
  category: string
  brand?: string
  link?: string
  keyword?: string
  source: string
  collectTime?: string | Date
}

export const commodityApi = {
  queryCommodityPageList: (param: CommodityQueryParams, pageNum: number, pageSize: number) => {
    return post(`/commodity/list?pageNum=${pageNum}&pageSize=${pageSize}`, param)
  },
  getCommodityDetail: (id: number) => {
    return post(`/commodity/detail?id=${id}`, {})
  },
  addCommodity: (param: CommodityForm) => {
    return post('/commodity/add', param)
  },
  updateCommodity: (param: CommodityForm) => {
    return post('/commodity/update', param)
  },
  deleteCommodity: (ids: number[]) => {
    return post(`/commodity/delete?ids=${ids.join(',')}`, {})
  },
  importCommodity: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return upload('/commodity/import', formData)
  },
}
