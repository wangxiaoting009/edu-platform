import request from './request'

export function getInstructor(id) {
  return request.get(`/instructor/${id}`)
}