/**
 * 上传图片到后端，返回可访问 URL。
 */
import request from './request'

/** @param {File|Blob} file */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/image',
    method: 'post',
    data: formData
  })
}
