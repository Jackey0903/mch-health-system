import request from '@/utils/request'

// 获取儿童列表
export function getChildren() {
  return request({
    url: '/child/list',
    method: 'get'
  })
}

// 获取儿童详情
export function getChild(id) {
  return request({
    url: `/child/${id}`,
    method: 'get'
  })
}

// 创建儿童档案
export function createChild(data) {
  return request({
    url: '/child',
    method: 'post',
    data
  })
}

// 更新儿童档案
export function updateChild(id, data) {
  return request({
    url: `/child/${id}`,
    method: 'put',
    data
  })
}

// 删除儿童档案
export function deleteChild(id) {
  return request({
    url: `/child/${id}`,
    method: 'delete'
  })
}

// 生长记录
export function getGrowthRecords(childId) {
  return request({
    url: `/child/${childId}/growth`,
    method: 'get'
  })
}

export function addGrowthRecord(childId, data) {
  return request({
    url: `/child/${childId}/growth`,
    method: 'post',
    data
  })
}

export function updateGrowthRecord(id, data) {
  return request({
    url: `/child/growth/${id}`,
    method: 'put',
    data
  })
}

export function deleteGrowthRecord(id) {
  return request({
    url: `/child/growth/${id}`,
    method: 'delete'
  })
}

// 疫苗记录
export function getVaccineRecords(childId) {
  return request({
    url: `/child/${childId}/vaccine`,
    method: 'get'
  })
}

export function addVaccineRecord(childId, data) {
  return request({
    url: `/child/${childId}/vaccine`,
    method: 'post',
    data
  })
}

export function updateVaccineRecord(id, data) {
  return request({
    url: `/child/vaccine/${id}`,
    method: 'put',
    data
  })
}

export function deleteVaccineRecord(id) {
  return request({
    url: `/child/vaccine/${id}`,
    method: 'delete'
  })
}
