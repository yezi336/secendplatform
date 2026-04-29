/**
 * 管理员 API：举报审核、用户管理、帖子管理、统计看板。
 */
import request from './request'

export default {
  dashboard() {
    return request({ url: '/admin/dashboard', method: 'get' })
  },
  reportGroups(params) {
    return request({ url: '/admin/reports', method: 'get', params })
  },
  reportDetails(productId) {
    return request({ url: `/admin/reports/${productId}`, method: 'get' })
  },
  reviewReport(reportId, data) {
    return request({ url: `/admin/reports/${reportId}/review`, method: 'post', data })
  },
  batchReview(data) {
    return request({ url: '/admin/reports/batch-review', method: 'post', data })
  },
  reportLogs(productId) {
    return request({ url: '/admin/report-logs', method: 'get', params: { productId } })
  },
  userList(params) {
    return request({ url: '/admin/users', method: 'get', params })
  },
  updateUserStatus(userId, status) {
    return request({ url: `/admin/users/${userId}/status`, method: 'post', data: { status } })
  },
  productList(params) {
    return request({ url: '/admin/products', method: 'get', params })
  },
  offShelfProduct(productId) {
    return request({ url: `/admin/products/${productId}`, method: 'delete' })
  }
}

