import request from './request'

export function getAnimeList() { return request.get('/anime') }
export function createAnime(data) { return request.post('/admin/anime', data) }
export function updateAnime(id, data) { return request.put(`/admin/anime/${id}`, data) }
export function deleteAnime(id) { return request.delete(`/admin/anime/${id}`) }
