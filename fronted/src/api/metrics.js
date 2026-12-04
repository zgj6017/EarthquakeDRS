/**
 * @Author: zgj
 * @Date: 2026/12/2 15:30
 * @Description: 监控指标相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取最新监控指标
 * @param {Number} configId - 集群配置ID
 * @returns {Promise} - 最新监控指标
 */
export function getLatestMetric(configId) {
  return request({
    url: '/dr/metrics/latest',
    method: 'get',
    params: { configId }
  })
}

/**
 * 获取历史监控指标
 * @param {Number} configId - 集群配置ID
 * @param {String} startTime - 开始时间
 * @param {String} endTime - 结束时间
 * @returns {Promise} - 历史监控指标
 */
export function getHistoryMetrics(configId, startTime, endTime) {
  return request({
    url: '/dr/metrics/history',
    method: 'get',
    params: { configId, startTime, endTime }
  })
}

/**
 * 获取所有集群状态
 * @returns {Promise} - 所有集群的健康状态
 */
export function getAllClustersStatus() {
  return request({
    url: '/dr/metrics/all-clusters',
    method: 'get'
  })
}
