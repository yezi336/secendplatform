/**
 * 私信 API：线程列表、消息记录、发送、标记已读。
 */
import request from './request'

export default {
  // 私信线程列表
  getThreads() {
    return request({
      url: '/chat/threads',
      method: 'get'
    })
  },

  // 获取与某人的私信消息
  getMessages(receiverId) {
    return request({
      url: '/chat/messages',
      method: 'get',
      params: { receiverId }
    })
  },

  // 发送私信
  sendMessage(receiverId, content) {
    return request({
      url: '/chat/messages/send',
      method: 'post',
      data: { receiverId, content }
    })
  },

  // 当前用户将与 partnerId 的会话标为已读
  markConversationRead(partnerId) {
    return request({
      url: '/chat/messages/read',
      method: 'post',
      data: { partnerId }
    })
  }
}

