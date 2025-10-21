import request from '@/utils/request'

/**
 * 认证相关API
 */

export const authApi = {
  /**
   * 用户登录
   */
  login: async (data) => {
    return request.post('/auth/login', data)
  },

  /**
   * 用户注册
   */
  register: async (data) => {
    return request.post('/auth/register', data)
  },

  /**
   * 获取验证码
   */
  getCaptcha: async () => {
    return request.get('/auth/captcha')
  },

  /**
   * 刷新token
   */
  refreshToken: async (token) => {
    return request.post('/auth/refresh', { token })
  },

  /**
   * 退出登录
   */
  logout: async () => {
    return request.post('/auth/logout')
  }
}