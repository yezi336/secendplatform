/**
 * 认证相关 API：对接后端 /api/auth/*，供登录页与 userStore 使用。
 */
import request from './request'

export default {
  // 用户注册
  register(data) {
    return request({
      url: '/auth/register',
      method: 'post',
      data
    })
  },

  // 用户登录
  login(data) {
    return request({
      url: '/auth/login',
      method: 'post',
      data
    })
  },

  // 用户注销
  logout() {
    return request({
      url: '/auth/logout',
      method: 'post'
    })
  },

  // 忘记密码：发送验证码（验证手机号是否已注册）
  sendResetCode(phone) {
    return request({
      url: '/auth/sendResetCode',
      method: 'post',
      params: { phone }
    })
  },

  // 忘记密码：手机号 + 验证码 + 新密码 重置
  resetPasswordByPhone(phone, code, newPassword) {
    return request({
      url: '/auth/resetPasswordByPhone',
      method: 'post',
      data: { phone, code, newPassword }
    })
  }
}