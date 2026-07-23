import request from './request'

export function getArticles(params) {
  return request.get('/articles', { params })
}
export function getAdminArticles(params) {
  return request.get('/admin/articles', { params })
}
export function getArticleDetail(id) {
  return request.get(`/articles/${id}`)
}
export function getPrevArticle(id) {
  return request.get(`/articles/${id}/prev`)
}
export function getNextArticle(id) {
  return request.get(`/articles/${id}/next`)
}
export function getHotArticles() {
  return request.get('/articles/hot')
}
export function createArticle(data) {
  return request.post('/admin/articles', data)
}
export function updateArticle(id, data) {
  return request.put(`/admin/articles/${id}`, data)
}
export function deleteArticle(id) {
  return request.delete(`/admin/articles/${id}`)
}
