import request from '@/utils/request'

// 获取服务列表
export function getServices() {
  return request({
    url: '/appointment/services',
    method: 'get'
  })
}

// 根据分类获取服务
export function getServicesByCategory(category) {
  return request({
    url: `/appointment/services/${category}`,
    method: 'get'
  })
}

// 获取可预约医生
export function getDoctors() {
  return request({
    url: '/appointment/doctors',
    method: 'get'
  })
}

// 创建预约
export function createAppointment(data) {
  return request({
    url: '/appointment',
    method: 'post',
    data
  })
}

// 获取预约列表
export function getAppointments() {
  return request({
    url: '/appointment/list',
    method: 'get'
  })
}

// 获取预约详情
export function getAppointment(id) {
  return request({
    url: `/appointment/${id}`,
    method: 'get'
  })
}

// 取消预约
export function cancelAppointment(id, reason) {
  return request({
    url: `/appointment/${id}/cancel`,
    method: 'put',
    params: { reason }
  })
}

export function getAppointmentFeedback(id) {
  return request({
    url: `/appointment/${id}/feedback`,
    method: 'get'
  })
}

export function createAppointmentFeedback(id, data) {
  return request({
    url: `/appointment/${id}/feedback`,
    method: 'post',
    data
  })
}

export function replyAppointmentFeedback(id, data) {
  return request({
    url: `/appointment/${id}/feedback/reply`,
    method: 'post',
    data
  })
}
