import { defineStore } from 'pinia'
import { getInfo, login } from '@/api/login'

const TOKEN_KEY = 'Portal-Token'
const LEGACY_TOKEN_KEYS = ['Admin-Token', 'token']

// 用户状态类型定义
type UserState = {
  token: string      // 登录令牌
  name: string       // 用户昵称
  realName: string   // 用户真实姓名
  avatar: string     // 用户头像
  userId: number     // 用户ID
  username: string   // 用户账号
  phone: string      // 用户手机号
  roles: any[]       // 用户角色列表
  permissions: any[] // 用户权限列表
  title: string      // 页面标题
}

type LoginForm = {
  username?: string
  password?: string
  code?: string
  uuid?: string
}

function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY) || LEGACY_TOKEN_KEYS.map((key) => localStorage.getItem(key)).find(Boolean) || ''
}

function setStoredToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem('token', token)
}

function clearStoredToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem('token')
}

// 默认用户状态
const defaultState = (): UserState => ({
  token: getStoredToken(),
  name: '',
  realName: '',
  avatar: '',
  userId: 0,
  username: '',
  phone: '',
  roles: [],
  permissions: [],
  title: '',
})

export const useUserStore = defineStore('user', {
  state: defaultState,

  actions: {
    async login(userInfo: LoginForm) {
      const username = userInfo.username?.trim?.() || ''
      const password = userInfo.password || ''
      const code = userInfo.code || ''
      const uuid = userInfo.uuid || ''

      const response = await login(username, password, code, uuid)
      const token = response?.token || ''

      if (!token) {
        const message = response?.msg || response?.message || '登录失败，请检查账号、密码或验证码后重试'
        return Promise.reject(new Error(message))
      }

      this.token = token
      setStoredToken(token)

      return response
    },

    // 获取用户信息
async getInfo() {
      const response = await getInfo()
      const user = response?.user || {}

      this.name = user.nickName || user.userName || user.username || ''
      this.realName = user.nickName || user.realName || user.nickName || ''
      this.avatar = user.avatar || ''
      this.userId = Number(user.userId || user.id || 0)
      this.username = user.userName || user.username || ''
      this.phone = user.phonenumber || user.phone || ''
      this.roles = response?.roles || []
      this.permissions = response?.permissions || []

      return response
    },

    // 退出登录
async logout() {
      clearStoredToken()
      this.token = ''
      this.name = ''
      this.realName = ''
      this.avatar = ''
      this.userId = 0
      this.username = ''
      this.phone = ''
      this.roles = []
      this.permissions = []
      this.title = ''
    },

    // 重置用户状态（除了 token）
    resetUser() {
      this.name = ''
      this.realName = ''
      this.avatar = ''
      this.userId = 0
      this.username = ''
      this.phone = ''
      this.roles = []
      this.permissions = []
      this.title = ''
    },
  },
})

export default useUserStore


