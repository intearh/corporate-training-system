import request from '@/utils/request'

/**
 * AI文本生成API
 * @param {Object} data - 请求参数
 * @param {string} data.prompt - 提示词
 * @returns {Promise<string>} 生成的文本
 */
export function generateText(data) {
  return request({
    url: '/system/ai/chat',
    method: 'post',
    data,
    timeout: 60000 // 大模型响应往往较慢，将超时时间延长至60秒
  })
}