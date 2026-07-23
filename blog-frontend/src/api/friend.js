import request from './request'

export function getFriends() { return request.get('/friends') }
export function createFriend(data) { return request.post('/admin/friends', data) }
export function updateFriend(id, data) { return request.put(`/admin/friends/${id}`, data) }
export function deleteFriend(id) { return request.delete(`/admin/friends/${id}`) }
