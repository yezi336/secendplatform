/**
 * 举报 API：用户提交举报与查看自己的举报记录。
 */
import request from './request'

export default {
  submit(productId, reason, detail) {
    return request({
      url: '/report',
      method: 'post',
      data: { productId, reason, detail }
    })
  },
  myReports() {
    return request({
      url: '/report/my',
      method: 'get'
    })
  }
}

