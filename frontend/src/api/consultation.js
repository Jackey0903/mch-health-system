import request from '@/utils/request'

export function getMyConsultationList(params) {
  return request({
    url: '/consultation/my',
    method: 'get',
    params
  })
}

export function getDoctorConsultationList(params) {
  return request({
    url: '/consultation/doctor',
    method: 'get',
    params
  })
}

export function getAllConsultationList(params) {
  return request({
    url: '/consultation/all',
    method: 'get',
    params
  })
}

export function getPendingConsultations() {
  return request({
    url: '/consultation/pending',
    method: 'get'
  })
}

// 获取咨询详情
export function getConsultationDetail(id) {
  return request({
    url: `/consultation/${id}`,
    method: 'get'
  })
}

// 创建咨询
export function createConsultation(data) {
  return request({
    url: '/consultation',
    method: 'post',
    data
  })
}

// 医生回复咨询
export function replyConsultation(id, data) {
  return request({
    url: `/consultation/${id}/reply`,
    method: 'post',
    data
  })
}

// 关闭咨询
export function closeConsultation(id) {
  return request({
    url: `/consultation/${id}/close`,
    method: 'post'
  })
}

export function rateConsultation(id, params) {
  return request({
    url: `/consultation/${id}/evaluate`,
    method: 'post',
    params
  })
}
