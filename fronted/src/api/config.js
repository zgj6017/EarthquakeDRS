/**
 * @Author: zgj
 * @Date: 2026/12/3 11:30
 * @Description: 集群配置相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取所有集群配置
 * @returns {Promise} - 集群配置列表
 */
export function getConfigs() {
  return request({
    url: '/dr/configs',
    method: 'get'
  })
}

/**
 * 根据ID获取集群配置
 * @param {Number} id - 配置ID
 * @returns {Promise} - 集群配置
 */
export function getConfigById(id) {
  return request({
    url: `/dr/configs/${id}`,
    method: 'get'
  })
}

/**
 * 创建集群配置
 * @param {Object} data - 配置信息
 * @returns {Promise} - 创建结果
 */
export function createConfig(data) {
  return request({
    url: '/dr/configs',
    method: 'post',
    data
  })
}

/**
 * 更新集群配置
 * @param {Number} id - 配置ID
 * @param {Object} data - 配置信息
 * @returns {Promise} - 更新结果
 */
export function updateConfig(id, data) {
  return request({
    url: `/dr/configs/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除集群配置
 * @param {Number} id - 配置ID
 * @returns {Promise} - 删除结果
 */
export function deleteConfig(id) {
  return request({
    url: `/dr/configs/${id}`,
    method: 'delete'
  })
}
