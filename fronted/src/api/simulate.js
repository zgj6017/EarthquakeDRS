/**
 * @Author: zgj
 * @Date: 2026/12/4 10:30
 * @Description: 故障模拟相关API接口
 **/
import request from '@/utils/request'

/**
 * 模拟故障
 * @param {Object} data - 故障模拟参数
 * @returns {Promise} - 模拟结果
 */
export function simulateFault(data) {
  return request({
    url: '/dr/simulate/fault',
    method: 'post',
    data
  })
}

/**
 * 停止故障模拟
 * @param {Number} id - 故障模拟ID
 * @returns {Promise} - 停止结果
 */
export function stopFaultSimulation(id) {
  return request({
    url: `/dr/simulate/fault/${id}/stop`,
    method: 'post'
  })
}

/**
 * 获取故障模拟列表
 * @returns {Promise} - 故障模拟列表
 */
export function getFaultSimulations() {
  return request({
    url: '/dr/simulate/faults',
    method: 'get'
  })
}
