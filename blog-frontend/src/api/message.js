import request from './request'

export function getMessages() { return request.get('/messages') }
export function submitMessage(data) { return request.post('/messages', data) }
export function getAdminMessages() { return request.get('/admin/messages') }
export function approveMessage(id) { return request.put(`/admin/messages/${id}/approve`) }
export function deleteMessage(id) { return request.delete(`/admin/messages/${id}`) }
