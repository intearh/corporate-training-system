import request from '@/utils/request'

export interface AiChatPayload {
  prompt: string
  temperature?: number
  maxOutputTokens?: number
}

export function chatWithAssistant(data: AiChatPayload, options = {}) {
  return request({
    url: '/system/ai/chat',
    method: 'post',
    data: {
      temperature: 0.7,
      maxOutputTokens: 1200,
      ...data,
    },
    skipErrorMessage: true,
    ...options,
  })
}
