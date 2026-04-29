/**
 * 将后端返回的相对资源路径（如 /uploads/xxx）转为页面可用的绝对或根路径 URL。
 * 已是 http(s) 的地址原样返回。
 */
export function resolveMediaUrl(url) {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  return url.startsWith('/') ? url : `/${url}`
}
