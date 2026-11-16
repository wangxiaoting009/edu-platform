import request from './request'

export function listUsers(params) {
  return request.get('/admin/user/list', { params })
}

export function updateUserRole(id, role) {
  return request.put(`/admin/user/${id}/role`, { role })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/user/${id}/status`, { status })
}

export function resetUserPassword(id, password) {
  return request.put(`/admin/user/${id}/password`, { password })
}

export function getAdminDashboard() {
  return request.get('/admin/dashboard')
}

export function listAuditCourses(params) {
  return request.get('/admin/course/list', { params })
}

export function approveCourse(id) {
  return request.put(`/admin/course/${id}/approve`)
}

export function rejectCourse(id, note) {
  return request.put(`/admin/course/${id}/reject`, { note })
}