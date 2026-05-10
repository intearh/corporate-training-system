import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

type RequestConfig = AxiosRequestConfig & {
  skipErrorMessage?: boolean
}

type RequestError = Error & {
  code?: number | string
  msg?: string
  response?: any
  __handled?: boolean
  config?: RequestConfig
}

const TOKEN_KEY = 'Portal-Token'
const LEGACY_TOKEN_KEYS = ['Admin-Token', 'token']

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || LEGACY_TOKEN_KEYS.map((key) => localStorage.getItem(key)).find(Boolean) || ''
}

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 10000,
})

function extractMessage(payload: any) {
  const rawMessage =
    payload?.msg || payload?.message || payload?.data?.msg || payload?.data?.message

  if (typeof rawMessage === 'string' && rawMessage.trim()) {
    return rawMessage.trim()
  }

  return '请求失败，请稍后重试'
}

function shouldShowError(config?: RequestConfig) {
  return !config?.skipErrorMessage
}

function showError(message: string, config?: RequestConfig) {
  if (!shouldShowError(config) || !message.trim()) {
    return false
  }

  ElMessage.error(message.trim())
  return true
}

function createBusinessError(payload: any, config?: RequestConfig, handled = false) {
  const error = new Error(extractMessage(payload)) as RequestError
  error.name = 'BusinessError'
  error.code = payload?.code
  error.msg = extractMessage(payload)
  error.response = payload
  error.__handled = handled
  error.config = config
  return error
}

service.interceptors.request.use(
  (config) => {
    const token = getToken()

    if (!config.headers) {
      config.headers = {} as any
    }

    if (token) {
      ;(config.headers as any).Authorization = `Bearer ${token}`
    }

    return config
  },
  (error) => Promise.reject(error),
)

service.interceptors.response.use(
  (response) => {
    const result = response.data
    const code = result?.code

    if (code === undefined || code === null || code === 200 || code === 0) {
      return result
    }

    const config = response.config as RequestConfig
    const handled = showError(extractMessage(result), config)
    return Promise.reject(createBusinessError(result, config, handled))
  },
  (error) => {
    const message =
      typeof error?.response?.data?.msg === 'string' && error.response.data.msg.trim()
        ? error.response.data.msg.trim()
        : typeof error?.response?.data?.message === 'string' && error.response.data.message.trim()
          ? error.response.data.message.trim()
          : typeof error?.message === 'string' && error.message.trim()
            ? error.message.trim()
            : '网络异常，请稍后重试'

    const normalizedError = (error instanceof Error ? error : new Error(message)) as RequestError
    normalizedError.msg = message
    normalizedError.config = error?.config as RequestConfig | undefined
    normalizedError.__handled = showError(message, normalizedError.config)

    return Promise.reject(normalizedError)
  },
)

function request(config: RequestConfig): Promise<any> {
  return service(config as AxiosRequestConfig) as Promise<any>
}

export default request

