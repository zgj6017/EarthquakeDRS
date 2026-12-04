/**
 * @Author: zgj
 * @Date: 2026/12/7 15:00
 * @Description: 能力评分相关API接口
 **/
import request from '@/utils/request'

/**
 * 根据演练ID获取能力评分
 * @param {Number} drillId - 演练ID
 * @returns {Promise} - 评分信息
 */
export function getScoreByDrillId(drillId) {
  return request({
    url: '/dr/scores',
    method: 'get',
    params: { drillId }
  })
}

/**
 * 获取评分趋势
 * @param {Number} configId - 集群配置ID（可选）
 * @param {String} userName - 用户名（可选）
 * @returns {Promise} - 评分趋势数据
 */
export function getScoreTrend(configId, userName) {
  const params = {}
  if (configId !== null && configId !== undefined) {
    params.configId = configId
  }
  if (userName !== null && userName !== undefined) {
    params.userName = userName
  }
  return request({
    url: '/dr/scores/trend',
    method: 'get',
    params: params
  })
}
