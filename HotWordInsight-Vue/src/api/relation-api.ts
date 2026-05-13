import { post } from '@/utils/request'

export interface RelationRunParams {
  dataType: 'hotword' | 'commodity'
  minSupport?: number
  minConfidence?: number
}

export interface RelationListParams {
  dataType: 'hotword' | 'commodity'
  pageNum?: number
  pageSize?: number
}

export interface RelationChartParams {
  dataType: 'hotword' | 'commodity'
}

export interface RelationRule {
  id: number
  antecedent: string
  consequent: string
  support: number
  confidence: number
  lift?: number
  dataType?: string
  createTime?: string
}

export interface RelationRunResult {
  success: boolean
  message: string
  totalTransactions: number
  frequentItemSets: number
  rulesCount: number
  rules: RelationRule[]
}

export interface RelationChartResult {
  nodes: Array<{
    id: string
    name: string
    symbolSize: number
  }>
  links: Array<{
    source: string
    target: string
    value: number
  }>
}

export const relationApi = {
  // 执行关联分析
  run: (params: RelationRunParams) => {
    return post('/relation/run', params)
  },

  // 获取关联规则列表
  getList: (params: RelationListParams) => {
    return post('/relation/list', params)
  },

  // 获取图表数据
  getChartData: (params: RelationChartParams) => {
    return post('/relation/chart', params)
  },

  // 清空历史规则
  clear: (params: { dataType: 'hotword' | 'commodity' }) => {
    return post('/relation/clear', params)
  }
}

export const DATA_TYPES = [
  { value: 'hotword', label: '热词数据' },
  { value: 'commodity', label: '商品数据' }
]
