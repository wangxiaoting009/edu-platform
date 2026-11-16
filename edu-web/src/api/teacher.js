import request from './request'

export function listTeacherCourses(params) {
  return request.get('/teacher/course/list', { params })
}

export function getTeacherCourse(id) {
  return request.get(`/teacher/course/${id}`)
}

export function getCourseContent(id) {
  return request.get(`/teacher/course/${id}/content`)
}

export function createChapter(courseId, data) {
  return request.post(`/teacher/course/${courseId}/chapter`, data)
}

export function updateChapter(id, data) {
  return request.put(`/teacher/chapter/${id}`, data)
}

export function deleteChapter(id) {
  return request.delete(`/teacher/chapter/${id}`)
}

export function createLesson(chapterId, data) {
  return request.post(`/teacher/chapter/${chapterId}/lesson`, data)
}

export function updateLesson(id, data) {
  return request.put(`/teacher/lesson/${id}`, data)
}

export function deleteLesson(id) {
  return request.delete(`/teacher/lesson/${id}`)
}

export function getTeacherDashboard() {
  return request.get('/teacher/dashboard')
}

export function getTeacherProfile() {
  return request.get('/teacher/profile')
}

export function updateTeacherProfile(data) {
  return request.put('/teacher/profile', data)
}

export function submitCourseReview(id) {
  return request.put(`/course/${id}/submit`)
}