import request from '@/utils/request'

// 获取提醒列表
export function getReminderList(params) {
  return request({
    url: '/reminder/list',
    method: 'get',
    params
  })
}

// 获取提醒详情
export function getReminderDetail(id) {
  return request({
    url: `/reminder/${id}`,
    method: 'get'
  })
}

// 创建提醒
export function createReminder(data) {
  return request({
    url: '/reminder',
    method: 'post',
    data
  })
}

// 更新提醒
export function updateReminder(id, data) {
  return request({
    url: `/reminder/${id}`,
    method: 'put',
    data
  })
}

// 删除提醒
export function deleteReminder(id) {
  return request({
    url: `/reminder/${id}`,
    method: 'delete'
  })
}

// 标记提醒为已读
export function markReminderRead(id) {
  return request({
    url: `/reminder/${id}/read`,
    method: 'post'
  })
}

// 批量标记已读
export function markAllRead() {
  return request({
    url: '/reminder/read-all',
    method: 'post'
  })
}

// 获取未读提醒数量
export function getUnreadCount() {
  return request({
    url: '/reminder/unread/count',
    method: 'get'
  })
}
