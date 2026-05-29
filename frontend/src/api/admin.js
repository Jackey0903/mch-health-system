import request from '@/utils/request'

// 用户管理
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/admin/user/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function assignRole(userId, roleId) {
  return request({
    url: `/admin/user/${userId}/role/${roleId}`,
    method: 'put'
  })
}

// 角色管理
export function getRoles() {
  return request({
    url: '/admin/roles',
    method: 'get'
  })
}

export function createRole(data) {
  return request({
    url: '/admin/role',
    method: 'post',
    data
  })
}

export function updateRole(id, data) {
  return request({
    url: `/admin/role/${id}`,
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/admin/role/${id}`,
    method: 'delete'
  })
}

// 内容管理
export function getContentList(params) {
  return request({
    url: '/admin/content/list',
    method: 'get',
    params
  })
}

export function createContent(data) {
  return request({
    url: '/admin/content',
    method: 'post',
    data
  })
}

export function updateContent(id, data) {
  return request({
    url: `/admin/content/${id}`,
    method: 'put',
    data
  })
}

export function publishContent(id) {
  return request({
    url: `/admin/content/${id}/publish`,
    method: 'put'
  })
}

export function unpublishContent(id) {
  return request({
    url: `/admin/content/${id}/unpublish`,
    method: 'put'
  })
}

export function deleteContent(id) {
  return request({
    url: `/admin/content/${id}`,
    method: 'delete'
  })
}

// 预约项目管理
export function getServiceItemList(params) {
  return request({
    url: '/admin/service-items',
    method: 'get',
    params
  })
}

export function createServiceItem(data) {
  return request({
    url: '/admin/service-item',
    method: 'post',
    data
  })
}

export function updateServiceItem(id, data) {
  return request({
    url: `/admin/service-item/${id}`,
    method: 'put',
    data
  })
}

export function updateServiceItemStatus(id, status) {
  return request({
    url: `/admin/service-item/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function deleteServiceItem(id) {
  return request({
    url: `/admin/service-item/${id}`,
    method: 'delete'
  })
}

// 运维与故障反馈
export function getSystemIssueList(params) {
  return request({
    url: '/admin/system-issues',
    method: 'get',
    params
  })
}

export function getSystemIssue(id) {
  return request({
    url: `/admin/system-issues/${id}`,
    method: 'get'
  })
}

export function handleSystemIssue(id, data) {
  return request({
    url: `/admin/system-issues/${id}/handle`,
    method: 'put',
    data
  })
}
