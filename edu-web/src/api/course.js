import request from './request'

export function listCourses(params) {
  return request.get('/course/list', { params })
}

export function getCourseDetail(id) {
  return request.get(`/course/${id}`)
}

export function createCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/course/${id}`, data)
}

export function publishCourse(id) {
  return request.put(`/course/${id}/publish`)
}

export function unpublishCourse(id) {
  return request.put(`/course/${id}/unpublish`)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}

export function getCategoryTree() {
  return request.get('/course/category/tree')
}
