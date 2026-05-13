import { post } from '@/utils/request'

export interface ClusterScatterPointDTO {
  keyword: string
  x: number
  y: number
  clusterId: number
  clusterLabel: string
  heat: number
  productCount: number
}

/** 与 cluster_result 表及 /cluster/result 接口字段对齐 */
export interface ClusterResultRowDTO {
  id: number
  taskId: number
  keyword: string
  clusterId: number
  clusterLabel: string
  strategyType: string
  productCount: number
  products: string | null
  mainProduct: string | null
  heat: number
}

export const clusterApi = {
  run: () => post('/cluster/run', {}),
  /** 查询当前最新任务下 cluster_result 聚类结果列表 */
  getResult: () => post('/cluster/result', {}),
  getChartData: () => post('/cluster/chart', {}),
  clear: () => post('/cluster/clear', {}),
}