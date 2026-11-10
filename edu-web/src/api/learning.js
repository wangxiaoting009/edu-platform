import request from './request'

export function getLearningCourse(courseId) {
  return request.get(`/learning/${courseId}`)
}

export function reportLearningProgress(data) {
  return request.put('/learning/progress', data)
}