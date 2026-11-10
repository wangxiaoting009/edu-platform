import request from './request'

export function addFavorite(courseId) {
  return request.post(`/favorite/${courseId}`)
}

export function removeFavorite(courseId) {
  return request.delete(`/favorite/${courseId}`)
}

export function listMyFavorites(params) {
  return request.get('/favorite/my', { params })
}