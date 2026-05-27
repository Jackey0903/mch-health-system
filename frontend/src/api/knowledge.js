import request from '@/utils/request'

// 获取知识列表（分页、筛选）
export function getKnowledgeList(params) {
  return request({
    url: '/knowledge/list',
    method: 'get',
    params
  })
}

// 按分类获取知识
export function getKnowledgeByCategory(category, params) {
  return request({
    url: `/knowledge/category/${category}`,
    method: 'get',
    params
  })
}

// 获取知识详情
export function getKnowledgeDetail(id) {
  return request({
    url: `/knowledge/${id}`,
    method: 'get'
  })
}

// 搜索知识
export function searchKnowledge(params) {
  return request({
    url: '/knowledge/search',
    method: 'get',
    params
  })
}

// 获取热门知识
export function getHotKnowledge(limit = 10) {
  return request({
    url: '/knowledge/hot',
    method: 'get',
    params: { limit }
  })
}

// 获取推荐知识
export function getRecommendKnowledge(limit = 10) {
  return request({
    url: '/knowledge/recommend',
    method: 'get',
    params: { limit }
  })
}

export function getManageContentList(params) {
  return request({
    url: '/knowledge/manage/list',
    method: 'get',
    params
  })
}

export function createManageContent(data) {
  return request({
    url: '/knowledge',
    method: 'post',
    data
  })
}

export function updateManageContent(id, data) {
  return request({
    url: `/knowledge/${id}`,
    method: 'put',
    data
  })
}

export function publishManageContent(id) {
  return request({
    url: `/knowledge/${id}/publish`,
    method: 'post'
  })
}

export function unpublishManageContent(id) {
  return request({
    url: `/knowledge/${id}/unpublish`,
    method: 'post'
  })
}

export function deleteManageContent(id) {
  return request({
    url: `/knowledge/${id}`,
    method: 'delete'
  })
}
