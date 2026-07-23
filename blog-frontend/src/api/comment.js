import request from './request'

export function getComments(articleId) {
  return request.get(`/articles/${articleId}/comments`)
}
export function submitComment(data) {
  return request.post('/comments', data)
}
export function getAdminComments() {
  return request.get('/admin/comments')
}
export function approveComment(id) {
  return request.put(`/admin/comments/${id}/approve`)
}
export function deleteComment(id) {
  return request.delete(`/admin/comments/${id}`)
}
