/**
 * 日期时间工具函数
 * 统一处理后端返回的各种日期时间格式
 */

/**
 * 严格解析日期时间字符串（兼容 YYYY-MM-DD / YYYY-MM-DD HH:mm:ss），按本地时间解析
 * @param value 后端返回的时间字段，支持：字符串、数字（时间戳）、null/undefined
 * @returns 解析后的 Date 对象，或 null（无法解析）
 */
export const parseLocalDateTime = (value: unknown): Date | null => {
  if (value === null || value === undefined || value === '') {
    return null
  }

  // 处理时间戳格式
  if (typeof value === 'number' && Number.isFinite(value)) {
    const ms = value < 1e12 ? value * 1000 : value
    const date = new Date(ms)
    return Number.isNaN(date.getTime()) ? null : date
  }

  const raw = String(value).trim()
  if (!raw) {
    return null
  }

  // 如果包含"至"，只取开始时间部分
  const datePart = raw.includes('至') ? raw.split('至')[0].trim() : raw

  // 严格匹配 YYYY-MM-DD HH:mm:ss 或 YYYY-MM-DD 或 YYYY/MM/DD 格式
  const match = datePart.match(
    /^(\d{4})[-/](\d{1,2})[-/](\d{1,2})(?:\s+(\d{1,2}):(\d{1,2})(?::(\d{1,2}))?)?$/,
  )
  if (match) {
    const year = Number(match[1])
    const month = Number(match[2]) - 1
    const day = Number(match[3])
    const hour = match[4] ? Number(match[4]) : 0
    const minute = match[5] ? Number(match[5]) : 0
    const second = match[6] ? Number(match[6]) : 0
    const date = new Date(year, month, day, hour, minute, second)
    return Number.isNaN(date.getTime()) ? null : date
  }

  // fallback: 使用浏览器的日期解析
  const fallbackDate = new Date(datePart)
  return Number.isNaN(fallbackDate.getTime()) ? null : fallbackDate
}

/**
 * 解析时间范围字符串（如 "2024-01-01 至 2024-12-31"）
 * @param value 后端返回的时间范围字段
 * @returns 包含 start 和 end 的对象，无法解析时为 null
 */
export const parseTimeRange = (
  value: unknown,
): { start: Date | null; end: Date | null } => {
  const raw = String(value || '').trim()
  if (!raw) {
    return { start: null, end: null }
  }

  const [startText, endText] = raw.split(/\s*[至到]\s*/)
  return {
    start: parseLocalDateTime(startText || raw),
    end: parseLocalDateTime(endText || ''),
  }
}
