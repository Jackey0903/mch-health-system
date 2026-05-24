import request from '@/utils/request'

// 获取孕产妇档案
export function getProfile() {
  return request({
    url: '/maternal/profile',
    method: 'get'
  })
}

// 保存孕产妇档案
export function saveProfile(data) {
  return request({
    url: '/maternal/profile',
    method: 'post',
    data
  })
}

// 获取产检记录列表
export function getCheckups() {
  return request({
    url: '/maternal/checkups',
    method: 'get'
  })
}

// 添加产检记录
export function addCheckup(data) {
  return request({
    url: '/maternal/checkup',
    method: 'post',
    data
  })
}

// 更新产检记录
export function updateCheckup(id, data) {
  return request({
    url: `/maternal/checkup/${id}`,
    method: 'put',
    data
  })
}

// 获取最近一次产检
export function getLatestCheckup() {
  return request({
    url: '/maternal/checkup/latest',
    method: 'get'
  })
}

// 删除产检记录
export function deleteCheckup(id) {
  return request({
    url: `/maternal/checkup/${id}`,
    method: 'delete'
  })
}

export function getDeliveryRecords() {
  return request({
    url: '/maternal/delivery',
    method: 'get'
  })
}

export function getLatestDeliveryRecord() {
  return request({
    url: '/maternal/delivery/latest',
    method: 'get'
  })
}
