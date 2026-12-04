/**
 * @Author: zgj
 * @Date: 2026/12/3 14:30
 * @Description: 仪表盘相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取仪表盘数据
 * @returns {Promise} - 仪表盘数据，包含集群状态、演练统计等
 */
export function getDashboardData() {
  return request({
    url: '/dr/dashboard',
    method: 'get'
  })
}
