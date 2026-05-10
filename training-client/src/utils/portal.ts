type TagType = 'success' | 'warning' | 'danger' | 'info'

export function getAssetUrl(baseApi: string, url = '') {
  if (!url) {
    return ''
  }

  if (/^https?:\/\//.test(url) || url.startsWith('data:')) {
    return url
  }

  return `${baseApi}${url}`
}

export function getByPath(source: any, path: string) {
  return path.split('.').reduce((current, key) => current?.[key], source)
}

export function getFirstValue(source: any, paths: string[], fallback = '') {
  for (const path of paths) {
    const value = getByPath(source, path)

    if (value !== undefined && value !== null && String(value).trim() !== '') {
      return value
    }
  }

  return fallback
}

export function getFirstValidHtml(candidates: any[], fallback = '') {
  for (const candidate of candidates) {
    if (typeof candidate === 'string' && candidate.trim()) {
      return candidate
    }
  }

  return fallback
}

export function getCourseId(course: any) {
  return getFirstValue(course, ['courseId', 'id'])
}

export function getCourseName(course: any, fallback = '精品课程') {
  return getFirstValue(course, ['courseName', 'title', 'name'], fallback)
}

export function getCourseSummary(course: any, fallback = '聚焦岗位能力与业务成长打造的高质量课程内容。') {
  return getFirstValue(
    course,
    ['courseDescription', 'courseIntro', 'introduce', 'description', 'remark'],
    fallback,
  )
}

export function getCourseTeacher(course: any, fallback = '企业讲师团') {
  return getFirstValue(course, ['teacherName', 'lecturer', 'instructor', 'author'], fallback)
}

export function getCourseCover(baseApi: string, course: any) {
  return getAssetUrl(
    baseApi,
    getFirstValue(course, ['coverUrl', 'coverImg', 'cover', 'courseCover', 'imageUrl']),
  )
}

export function getCourseDetailPath(course: any) {
  const courseId = getCourseId(course)
  return courseId ? `/course/detail/${courseId}` : '/course'
}

export function getNoticeDetailPath(noticeId: string | number) {
  return noticeId ? `/notice-details?id=${noticeId}` : '/notice'
}

export function getRecordCourseName(record: any) {
  return getFirstValue(
    record,
    [
      'courseName',
      'trainingCourseName',
      'taskCourseName',
      'task.courseName',
      'task.course.courseName',
      'task.course.title',
      'course.courseName',
      'course.title',
      'trainingTask.courseName',
      'trainingTask.course.courseName',
      'taskVo.courseName',
      'taskVo.course.courseName',
    ],
    '未命名课程',
  )
}

export function getRecordTrainingTime(record: any) {
  const directTime = getFirstValue(record, [
    'trainingTime',
    'taskTime',
    'task.trainingTime',
    'task.taskTime',
    'trainingTask.trainingTime',
    'trainingTask.taskTime',
    'taskVo.trainingTime',
    'taskVo.taskTime',
  ])

  if (directTime) {
    return directTime
  }

  const startTime = getFirstValue(record, [
    'startTime',
    'task.startTime',
    'trainingTask.startTime',
    'taskVo.startTime',
  ])
  const endTime = getFirstValue(record, ['endTime', 'task.endTime', 'trainingTask.endTime', 'taskVo.endTime'])

  if (startTime && endTime) {
    return `${startTime} 至 ${endTime}`
  }

  return startTime || endTime || '时间待定'
}

export function getRecordTrainingLocation(record: any) {
  return getFirstValue(
    record,
    [
      'trainingLocation',
      'location',
      'address',
      'task.trainingLocation',
      'task.location',
      'task.address',
      'trainingTask.trainingLocation',
      'trainingTask.location',
      'trainingTask.address',
      'taskVo.trainingLocation',
      'taskVo.location',
      'taskVo.address',
    ],
    '地点待定',
  )
}

export function getRecordRawStatus(record: any) {
  return String(
    getFirstValue(record, ['auditStatus', 'status', 'recordStatus', 'approvalStatus', 'task.auditStatus', 'task.status']),
  )
    .trim()
    .toLowerCase()
}

export function getRecordStatusInfo(record: any): { text: string; type: TagType; approved: boolean } {
  const normalizedStatus = getRecordRawStatus(record)

  if (
    normalizedStatus === '1' ||
    normalizedStatus === 'approved' ||
    normalizedStatus === 'pass' ||
    normalizedStatus === 'passed' ||
    normalizedStatus === '通过' ||
    normalizedStatus === '已通过'
  ) {
    return { text: '已通过', type: 'success', approved: true }
  }

  if (
    normalizedStatus === '2' ||
    normalizedStatus === '3' ||
    normalizedStatus === 'rejected' ||
    normalizedStatus === 'reject' ||
    normalizedStatus === 'refused' ||
    normalizedStatus === '拒绝' ||
    normalizedStatus === '已拒绝'
  ) {
    return { text: '已拒绝', type: 'danger', approved: false }
  }

  return { text: '待审核', type: 'warning', approved: false }
}

export function canCheckInRecord(record: any) {
  return getRecordStatusInfo(record).approved
}

export function getRecordScoreValue(record: any) {
  const rawScore = getFirstValue(record, [
    'score',
    'examScore',
    'assessmentScore',
    'finalScore',
    'task.score',
    'trainingTask.score',
    'taskVo.score',
  ])

  if (rawScore === '') {
    return null
  }

  const scoreValue = Number(rawScore)
  return Number.isNaN(scoreValue) ? null : scoreValue
}

export function getRecordScoreText(record: any) {
  const scoreValue = getRecordScoreValue(record)

  if (scoreValue === null || scoreValue <= 0) {
    return '未出成绩'
  }

  return scoreValue
}

export function getRecordScoreLevel(record: any): { text: string; type: TagType } {
  const scoreValue = getRecordScoreValue(record)

  if (scoreValue === null || scoreValue <= 0) {
    return { text: '暂无成绩', type: 'info' }
  }

  if (scoreValue < 60) {
    return { text: '不合格', type: 'danger' }
  }

  if (scoreValue >= 90) {
    return { text: '优秀', type: 'success' }
  }

  if (scoreValue >= 80) {
    return { text: '良好', type: 'success' }
  }

  return { text: '合格', type: 'success' }
}

export function getTaskId(task: any) {
  return getFirstValue(task, ['taskId', 'id', 'trainingTaskId'])
}

export function getTaskTitle(task: any) {
  return getFirstValue(task, ['taskTitle', 'trainingTitle', 'title'], '培训安排')
}

export function getTaskTime(task: any) {
  const directTime = getFirstValue(task, ['trainingTime', 'taskTime'])

  if (directTime) {
    return directTime
  }

  if (task?.startTime && task?.endTime) {
    return `${task.startTime} 至 ${task.endTime}`
  }

  return task?.startTime || task?.endTime || '时间待定'
}

export function getTaskLocation(task: any) {
  return getFirstValue(task, ['trainingLocation', 'location', 'address'], '地点待定')
}

export function getTaskTeacher(task: any) {
  // 讲师姓名：优先使用后端培训任务的 instructorName 字段
  return getFirstValue(
    task,
    ['instructorName', 'instructor_name', 'teacherName', 'lecturerName', 'instructor', 'teacher'],
    '待安排',
  )
}
