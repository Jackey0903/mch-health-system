import request from '@/utils/request'

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// 用户登出
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 更新用户信息
export function updateUserInfo(data) {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

// 获取家庭成员列表
export function getFamilyMembers() {
  return request({
    url: '/user/family',
    method: 'get'
  })
}

// 添加家庭成员
export function addFamilyMember(data) {
  return request({
    url: '/user/family',
    method: 'post',
    data
  })
}

// 更新家庭成员
export function updateFamilyMember(id, data) {
  return request({
    url: `/user/family/${id}`,
    method: 'put',
    data
  })
}

// 删除家庭成员
export function deleteFamilyMember(id) {
  return request({
    url: `/user/family/${id}`,
    method: 'delete'
  })
}
