/**
 * @Author: zgj
 * @Date: 2026/12/6 10:00
 * @Description: AI评价相关API接口
 **/
import request from '@/utils/request'

/**
 * 获取用户综合评价（调用DeepSeek AI）
 * @param {Object} data - 评价请求数据，包含用户ID、姓名、角色、演练历史、任务历史、能力评分
 * @returns {Promise} - 评价结果，包含AI生成的评价报告和改进建议
 */
export function evaluateResponder(data) {
  return request({
    url: '/dr/evaluation/evaluate',
    method: 'post',
    data
  })
}
