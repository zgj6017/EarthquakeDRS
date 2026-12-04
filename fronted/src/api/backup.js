/**
 * @Author: zgj
 * @Date: 2026/12/4 14:00
 * @Description: 备份集相关API接口
 **/
import request from '@/utils/request'

/**
 * 根据配置ID获取备份列表
 * @param {Number} configId - 集群配置ID
 * @returns {Promise} - 备份列表
 */
export function getBackupsByConfigId(configId) {
  return request({
    url: '/dr/backups',
    method: 'get',
    params: { configId }
  })
}

/**
 * 创建备份记录
 * @param {Object} data - 备份信息
 * @returns {Promise} - 创建结果
 */
export function createBackup(data) {
  return request({
    url: '/dr/backups',
    method: 'post',
    data
  })
}

/**
 * 校验备份完整性
 * @param {Number} id - 备份ID
 * @returns {Promise} - 校验结果
 */
export function checkBackupIntegrity(id) {
  return request({
    url: `/dr/backups/${id}/check`,
    method: 'post'
  })
}
