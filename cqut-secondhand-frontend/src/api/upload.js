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

/** @param {File|Blob} file 图片或视频 */
export function uploadMedia(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/media',
    method: 'post',
    data: formData
  })
}
