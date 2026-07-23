import request from './request'

export function getGallery(params) { return request.get('/gallery', { params }) }
export function uploadImage(formData) { return request.post('/admin/gallery', formData) }
export function updateImage(id, data) { return request.put(`/admin/gallery/${id}`, data) }
export function deleteImage(id) { return request.delete(`/admin/gallery/${id}`) }
export function uploadFile(formData) { return request.post('/admin/upload', formData) }
