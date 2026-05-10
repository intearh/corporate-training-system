import request from '@/utils/request'

const path = '/system/notice'

export const getNotice = (params: any, options: any = {}) =>
  request({
    url: `${path}/clientList`,
    method: 'get',
    params,
    ...options,
  })

export const getNoticeById = (id: any) =>
  request({
    url: `${path}/${id}`,
    method: 'get',
  })
