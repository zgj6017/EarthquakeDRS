/**
 * @Author: zgj
 * @Date: 2026/12/3 15:30
 * @Description: 应急任务相关API接口
 **/
import request from '@/utils/request'

/**
 * 根据演练ID获取任务列表
 * @param {Number} drillId - 演练ID
 * @returns {Promise} - 任务列表
 */
export function getTasksByDrillId(drillId) {
  return request({
    url: '/dr/tasks',
    method: 'get',
    params: { drillId }
  })
}

/**
 * 完成任务
 * @param {Number} id - 任务ID
 * @param {Object} data - 任务完成信息
 * @returns {Promise} - 完成结果
 */
export function completeTask(id, data) {
  return request({
    url: `/dr/tasks/${id}/complete`,
    method: 'put',
    data
  })
}
