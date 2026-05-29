import request from '@/utils/request'

// 获取统计数据
export function getStatistics() {
  return request({
    url: '/doctor/statistics',
    method: 'get'
  })
}

// 孕产妇列表
export function getMaternalList(params) {
  return request({
    url: '/doctor/maternal/list',
    method: 'get',
    params
  })
}

export function getParentUsers() {
  return request({
    url: '/doctor/parents',
    method: 'get'
  })
}

export function createMaternalProfile(data) {
  return request({
    url: '/doctor/maternal',
    method: 'post',
    data
  })
}

export function updateMaternalProfile(id, data) {
  return request({
    url: `/doctor/maternal/${id}`,
    method: 'put',
    data
  })
}

export function bindMaternalParent(id, userId) {
  return request({
    url: `/doctor/maternal/${id}/bind-parent`,
    method: 'put',
    params: { userId }
  })
}

export function unbindMaternalParent(id) {
  return request({
    url: `/doctor/maternal/${id}/unbind-parent`,
    method: 'put'
  })
}

export function getMaternalCheckups(maternalId) {
  return request({
    url: `/doctor/maternal/${maternalId}/checkups`,
    method: 'get'
  })
}

export function addMaternalCheckup(maternalId, data) {
  return request({
    url: `/doctor/maternal/${maternalId}/checkup`,
    method: 'post',
    data
  })
}

export function updateMaternalCheckup(maternalId, id, data) {
  return request({
    url: `/doctor/maternal/${maternalId}/checkup/${id}`,
    method: 'put',
    data
  })
}

export function deleteMaternalCheckup(maternalId, id) {
  return request({
    url: `/doctor/maternal/${maternalId}/checkup/${id}`,
    method: 'delete'
  })
}

// 高危孕产妇
export function getHighRiskMaternal() {
  return request({
    url: '/doctor/maternal/high-risk',
    method: 'get'
  })
}

// 预产期临近
export function getUpcomingDueDates() {
  return request({
    url: '/doctor/maternal/upcoming-due',
    method: 'get'
  })
}

// 更新高危状态
export function updateHighRiskStatus(id, data) {
  return request({
    url: `/doctor/maternal/${id}/high-risk`,
    method: 'put',
    params: data
  })
}

// 儿童列表
export function getChildList(params) {
  return request({
    url: '/doctor/child/list',
    method: 'get',
    params
  })
}

// 医生预约列表
export function getDoctorAppointments(params) {
  return request({
    url: '/doctor/appointments',
    method: 'get',
    params
  })
}

export function getDoctorFeedbacks() {
  return request({
    url: '/doctor/feedbacks',
    method: 'get'
  })
}

// 确认预约
export function confirmAppointment(id) {
  return request({
    url: `/doctor/appointment/${id}/confirm`,
    method: 'put'
  })
}

// 完成预约
export function completeAppointment(id) {
  return request({
    url: `/doctor/appointment/${id}/complete`,
    method: 'put'
  })
}

export function getDeliveryRecords(maternalId) {
  return request({
    url: `/doctor/maternal/${maternalId}/delivery`,
    method: 'get'
  })
}

export function saveDeliveryRecord(maternalId, data) {
  return request({
    url: `/doctor/maternal/${maternalId}/delivery`,
    method: 'post',
    data
  })
}

export function updateDeliveryRecord(maternalId, id, data) {
  return request({
    url: `/doctor/maternal/${maternalId}/delivery/${id}`,
    method: 'put',
    data
  })
}

export function deleteDeliveryRecord(maternalId, id) {
  return request({
    url: `/doctor/maternal/${maternalId}/delivery/${id}`,
    method: 'delete'
  })
}

export function createMaternalReminder(maternalId, data) {
  return request({
    url: `/doctor/maternal/${maternalId}/reminder`,
    method: 'post',
    data
  })
}

export function createChildReminder(childId, data) {
  return request({
    url: `/doctor/child/${childId}/reminder`,
    method: 'post',
    data
  })
}
