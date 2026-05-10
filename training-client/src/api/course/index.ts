import request from '@/utils/request'

export function listCourse(query: Record<string, any>, options = {}) {
  return request({
    url: '/system/course/list',
    method: 'get',
    params: query,
    ...options,
  })
}

export function getCourse(courseId: string | number, options = {}) {
  return request({
    url: `/system/course/${courseId}`,
    method: 'get',
    ...options,
  })
}
