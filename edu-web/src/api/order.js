import request from './request'

export function createOrder(courseId) {
  return request.post('/order', { courseId })
}

export function payOrder(id) {
  return request.post(`/order/${id}/pay`)
}

export function cancelOrder(id) {
  return request.post(`/order/${id}/cancel`)
}

export function listMyOrders(params) {
  return request.get('/order/my', { params })
}

export function listAdminOrders(params) {
  return request.get('/admin/order/list', { params })
}