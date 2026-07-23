import request from './request'

export function getSiteConfig() { return request.get('/config/site') }
export function updateSiteConfig(data) { return request.put('/admin/config/site', data) }
