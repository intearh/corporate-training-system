import request from '@/utils/request'

export function listRecord(query: Record<string, any>, options = {}) {
  return request({
    url: '/system/record/list',
    method: 'get',
    params: query,
    ...options,
  })
}

export function addRecord(data: Record<string, any>, options = {}) {
  return request({
    url: '/system/record',
    method: 'post',
    data,
    ...options,
  })
}

// 获取当前登录用户已报名/参加的培训列表。调用后端专供个人查询的接口
export function listMyEnroll(query: Record<string, any>, options = {}) {
  return request({
    url: '/system/record/myList',
    method: 'get',
    params: query,
    ...options,
  })
}

// 取消培训报名
export function cancelEnroll(recordId: number) {
  return request({
    url: `/system/record/cancel/${recordId}`,
    method: 'put'
  })
}
