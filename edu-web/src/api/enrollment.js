import request from './request'

export function enrollCourse(courseId) {
  return request.post(`/enrollment/${courseId}`)
}

export function cancelEnrollment(courseId) {
  return request.delete(`/enrollment/${courseId}`)
}

export function listMyCourses(params) {
  return request.get('/enrollment/my', { params })
}