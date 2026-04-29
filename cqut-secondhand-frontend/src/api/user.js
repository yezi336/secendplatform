/**
 * 用户 API：当前用户信息、资料更新、收件箱角标等。
 */
import request from './request'

export default {
  /** 未读角标：privateUnread、productMessageUnread */
  getInboxBadge() {
    return request({
      url: '/user/inbox-badge',
      method: 'get'
    })
  },

  // 获取当前登录用户信息
  getCurrentUserInfo() {
    return request({
      url: '/user/info',
      method: 'get'
    })
  },

  // 根据 ID 获取用户信息
  getUserInfoById(userId) {
    return request({
      url: `/user/info/${userId}`,
      method: 'get'
    })
  },

  // 更新用户信息
  updateUserInfo(data) {
    return request({
      url: '/user/info',
      method: 'put',
      data
    })
  },

  // 修改密码
  updatePassword(userId, oldPassword, newPassword) {
    return request({
      url: '/user/password/update',
      method: 'post',
      params: { userId, oldPassword, newPassword }
    })
  },

  // 更新头像
  updateAvatar(userId, avatarUrl) {
    return request({
      url: '/user/avatar/update',
      method: 'post',
      params: { userId, avatarUrl }
    })
  }
}
