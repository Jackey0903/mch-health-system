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
