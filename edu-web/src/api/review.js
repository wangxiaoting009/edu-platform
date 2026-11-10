import request from './request'

export function getCourseReviews(courseId) {
  return request.get(`/review/course/${courseId}`)
}

export function submitReview(courseId, data) {
  return request.post(`/review/course/${courseId}`, data)
}

export function deleteReview(courseId) {
  return request.delete(`/review/course/${courseId}`)
}