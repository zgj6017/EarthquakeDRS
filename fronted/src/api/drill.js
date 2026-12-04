/**
 * @Author: zgj
 * @Date: 2026/12/4 10:00
 * @Description: 演练记录相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取演练列表
 * @returns {Promise} - 演练列表
 */
export function getDrills() {
  return request({
    url: '/dr/drills',
    method: 'get'
  })
}

/**
 * 根据ID获取演练详情
 * @param {Number} id - 演练ID
 * @returns {Promise} - 演练详情
 */
export function getDrillById(id) {
  return request({
    url: `/dr/drills/${id}`,
    method: 'get'
  })
}

/**
 * 获取演练详情（同getDrillById）
 * @param {Number} id - 演练ID
 * @returns {Promise} - 演练详情
 */
export function getDrillDetail(id) {
  return request({
    url: `/dr/drills/${id}`,
    method: 'get'
  })
}

/**
 * 开始演练（管理员发布任务）
 * @param {Object} data - 演练信息
 * @returns {Promise} - 开始结果
 */
export function startDrill(data) {
  return request({
    url: '/dr/drills/start',
    method: 'post',
    data
  })
}

/**
 * 执行故障切换
 * @param {Number} id - 演练ID
 * @returns {Promise} - 切换结果
 */
export function executeFailover(id) {
  return request({
    url: `/dr/drills/${id}/failover`,
    method: 'post'
  })
}

/**
 * 执行演练（应急响应人员开始执行）
 * @param {Number} id - 演练ID
 * @returns {Promise} - 执行结果
 */
export function executeDrill(id) {
  return request({
    url: `/dr/drills/${id}/execute`,
    method: 'post'
  })
}

/**
 * 完成演练
 * @param {Number} id - 演练ID
 * @returns {Promise} - 完成结果，包含RTO、RPO和评分
 */
export function completeDrill(id) {
  return request({
    url: `/dr/drills/${id}/complete`,
    method: 'post'
  })
}
