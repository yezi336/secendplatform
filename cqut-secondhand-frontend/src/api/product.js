/**
 * 商品/帖子相关 API：列表、详情、发布、留言、收藏、订单等。
 */
import request from './request'

export default {
  // 分页查询帖子列表（type: 1出售 2求购 不传为全部；支持分类、关键词）
  getList(params) {
    return request({
      url: '/product/list',
      method: 'get',
      params
    })
  },

  // 商品详情（返回 { product, seller }，兼容旧接口仅返回商品字段）
  getDetail(id) {
    return request({
      url: `/product/${id}`,
      method: 'get'
    }).then(data => {
      if (data && data.product != null) return data
      return { product: data, seller: null }
    })
  },

  // 发布商品
  publish(data) {
    return request({
      url: '/product/publish',
      method: 'post',
      data
    })
  },

  // 更新商品
  update(id, data) {
    return request({
      url: `/product/${id}`,
      method: 'put',
      data
    })
  },

  /** 仅更新帖子状态：0 下架 1 在售/有效 2 已售/已解决（使用 PUT，与 CORS 白名单一致，避免跨域 PATCH 返回 403） */
  updateStatus(id, status) {
    return request({
      url: `/product/${id}/status`,
      method: 'put',
      data: { status }
    })
  },

  // 下架/删除商品
  remove(id) {
    return request({
      url: `/product/${id}`,
      method: 'delete'
    })
  },

  // 获取分类列表
  getCategories() {
    return request({
      url: '/product/categories',
      method: 'get'
    })
  },

  // 收藏商品
  collect(productId) {
    return request({
      url: '/product/collect',
      method: 'post',
      params: { productId }
    })
  },

  // 取消收藏
  uncollect(productId) {
    return request({
      url: '/product/collect',
      method: 'delete',
      params: { productId }
    })
  },

  // 是否已收藏
  checkCollect(productId) {
    return request({
      url: '/product/collect/check',
      method: 'get',
      params: { productId }
    })
  },

  // 我的收藏列表
  getMyCollections(params) {
    return request({
      url: '/user/collection/list',
      method: 'get',
      params
    })
  },

  // 留言
  addMessage(productId, content, parentMessageId) {
    const data = { productId, content }
    if (parentMessageId != null) data.parentMessageId = parentMessageId
    return request({
      url: '/product/message',
      method: 'post',
      data
    })
  },

  // 商品留言列表
  getMessages(productId) {
    return request({
      url: `/product/${productId}/messages`,
      method: 'get'
    })
  },

  // 交易相关：创建订单/意向
  createOrder(productId, remark) {
    return request({
      url: '/order/create',
      method: 'post',
      data: { productId, remark }
    })
  },

  /** 卖家在私信中生成购买链接订单（指定买家与帖子） */
  createOrderBySeller(productId, buyerId, remark) {
    return request({
      url: '/order/create-by-seller',
      method: 'post',
      data: { productId, buyerId, remark }
    })
  },

  /** 订单详情（买家/卖家可看，用于支付页展示） */
  getOrderDetail(orderId) {
    return request({
      url: `/order/${orderId}`,
      method: 'get'
    })
  },

  /** 买家模拟支付确认 */
  payOrder(orderId) {
    return request({
      url: `/order/${orderId}/pay`,
      method: 'post'
    })
  },

  // 我的订单/交易列表
  getMyOrders(params) {
    return request({
      url: '/order/my',
      method: 'get',
      params
    })
  },

  // 更新交易状态
  updateOrderStatus(orderId, status) {
    return request({
      url: `/order/${orderId}/status`,
      method: 'put',
      params: { status }
    })
  },

  /** 卖家处理购买意向：sold | delist | cancel */
  sellerHandleOrder(orderId, outcome) {
    return request({
      url: `/order/${orderId}/seller-handle`,
      method: 'post',
      data: { outcome }
    })
  },

  /** 删除自己的留言（无下级回复时） */
  deleteMessage(messageId) {
    return request({
      url: `/product/message/${messageId}`,
      method: 'delete'
    })
  },

  // 我的帖子列表
  getMyProducts(params) {
    return request({
      url: '/product/my/list',
      method: 'get',
      params
    })
  },

  // 我收到的留言
  getMyMessages() {
    return request({
      url: '/product/message/my',
      method: 'get'
    })
  },

  // 将收到的商品留言标为已读
  markProductMessagesRead() {
    return request({
      url: '/product/message/mark-read',
      method: 'post'
    })
  },

  // 回复留言
  replyMessage(messageId, content) {
    return request({
      url: '/product/message/reply',
      method: 'post',
      data: { messageId, content }
    })
  }
}
