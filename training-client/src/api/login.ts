import request from '@/utils/request'

export function login(username: string, password: string, code: string, uuid: string) {
  return request({
    url: '/login',
    method: 'post',
    data: {
      username,
      password,
      code,
      uuid,
    },
  })
}

export function getInfo() {
  return request({
    url: '/getInfo',
    method: 'get',
    skipErrorMessage: true,
  })
}

export function getCodeImg() {
  return request({
    url: '/captchaImage',
    method: 'get',
    skipErrorMessage: true,
  })
}
