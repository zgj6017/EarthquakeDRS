/**
 * @Author: zgj
 * @Date: 2026/12/3 10:00
 * @Description: 灾难场景相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取所有灾难场景
 * @returns {Promise} - 灾难场景列表
 */
export function getScenarios() {
  return request({
    url: '/dr/scenarios',
    method: 'get'
  })
}

/**
 * 根据ID获取灾难场景
 * @param {Number} id - 场景ID
 * @returns {Promise} - 灾难场景
 */
export function getScenarioById(id) {
  return request({
    url: `/dr/scenarios/${id}`,
    method: 'get'
  })
}

/**
 * 创建灾难场景
 * @param {Object} data - 场景信息
 * @returns {Promise} - 创建结果
 */
export function createScenario(data) {
  return request({
    url: '/dr/scenarios',
    method: 'post',
    data
  })
}

/**
 * 更新灾难场景
 * @param {Number} id - 场景ID
 * @param {Object} data - 场景信息
 * @returns {Promise} - 更新结果
 */
export function updateScenario(id, data) {
  return request({
    url: `/dr/scenarios/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除灾难场景
 * @param {Number} id - 场景ID
 * @returns {Promise} - 删除结果
 */
export function deleteScenario(id) {
  return request({
    url: `/dr/scenarios/${id}`,
    method: 'delete'
  })
}
