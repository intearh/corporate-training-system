import request from '@/utils/request'

export function listTask(query: Record<string, any>, options = {}) {
  return request({
    url: '/system/task/list',
    method: 'get',
    params: query,
    ...options,
  })
}
