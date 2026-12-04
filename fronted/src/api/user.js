/**
 * @Author: zgj
 * @Date: 2026/12/1 10:00
 * @Description: 用户相关API接口
 **/
import request from '@/utils/request'

/**
 * 用户登录
 * @param {Object} data - 登录信息（包含username和password）
 * @returns {Promise} - 登录结果
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 * @param {Object} data - 用户信息
 * @returns {Promise} - 注册结果
 */
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

/**
 * 获取用户列表
 * @returns {Promise} - 用户列表
 */
export function getUserList() {
  return request({
    url: '/user/list',
    method: 'get'
  })
}

/**
 * 根据角色获取用户列表
 * @param {String} role - 用户角色
 * @returns {Promise} - 指定角色的用户列表
 */
export function getUsersByRole(role) {
  return request({
    url: `/user/role/${role}`,
    method: 'get'
  })
}

/**
 * 添加用户
 * @param {Object} data - 用户信息
 * @returns {Promise} - 添加结果
 */
export function addUser(data) {
  return request({
    url: '/user/add',
    method: 'post',
    data
  })
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息
 * @returns {Promise} - 更新结果
 */
export function updateUser(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

/**
 * 删除用户
 * @param {Number} id - 用户ID
 * @returns {Promise} - 删除结果
 */
export function deleteUser(id) {
  return request({
    url: `/user/delete/${id}`,
    method: 'delete'
  })
}
