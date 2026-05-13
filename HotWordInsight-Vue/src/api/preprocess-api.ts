import { post, postBlob } from '@/utils/request'

export interface PreprocessLogQuery {
  dataType?: string
  operation?: string
  status?: string
  startTime?: string
  endTime?: string
  pageNum?: number
  pageSize?: number
}

export interface PreprocessLog {
  id: number
  dataType: string
  operation: string
  totalCount: number
  cleanCount: number
  outlierCount: number
  vectorCount: number
  status: string
  message: string
  createTime: string
}

export interface PreprocessStep {
  step: string
  label: string
  description: string
}

export const preprocessApi = {
  // 执行预处理
  execute: (params: {
    dataType: 'hotword' | 'commodity'
    steps: string[]
  }) => {
    return post('/preprocess/execute', params)
  },

  // 获取预处理日志列表
  getLogList: (params: PreprocessLogQuery) => {
    return post('/preprocess/log/list', params)
  },

  // 获取预处理配置参数
  getConfig: () => {
    return post('/preprocess/config', {})
  },

  // 更新预处理配置
  updateConfig: (config: {
    outlierThreshold?: number
    normalizationMin?: number
    normalizationMax?: number
  }) => {
    return post('/preprocess/config/update', config)
  },

  // 获取预处理结果预览
  getPreview: (params: {
    dataType: 'hotword' | 'commodity'
    limit?: number
  }) => {
    return post('/preprocess/preview', params)
  },

  // 导出预处理结果
  exportResult: (params: {
    dataType: 'hotword' | 'commodity'
    format?: string
  }) => {
    return postBlob('/preprocess/export', params)
  },
}

export const PREPROCESS_STEPS: PreprocessStep[] = [
  {
    step: 'clean',
    label: '数据清洗',
    description: '去除空值、乱码、特殊符号、无效记录'
  },
  {
    step: 'segment',
    label: '中文分词',
    description: '对热词与商品标题智能分词（支持电商词典）'
  },
  {
    step: 'stopwords',
    label: '去停用词',
    description: '过滤无意义助词，突出核心关键词'
  },
  {
    step: 'outlier',
    label: '异常值剔除',
    description: '基于 Z-score 自动剔除极端热度、销量、价格'
  },
  {
    step: 'normalize',
    label: '数据标准化',
    description: 'Min-Max 归一化，消除量纲差异'
  },
  {
    step: 'vectorize',
    label: '特征向量生成',
    description: 'TF-IDF + Word2Vec 生成向量化数据'
  }
]

export const DATA_TYPES = [
  { value: 'hotword', label: '热词数据' },
  { value: 'commodity', label: '商品数据' }
]
