<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { storeToRefs } from 'pinia'
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourse } from '@/api/course'
import { addRecord } from '@/api/record'
import { listTask } from '@/api/task'
import { useUserStore } from '@/store/modules/user'
import {
  getCourseCover,
  getCourseId,
  getCourseName,
  getFirstValidHtml,
  getTaskId,
  getTaskLocation,
  getTaskTeacher,
  getTaskTime,
  getTaskTitle,
} from '@/utils/portal'
import { parseLocalDateTime } from '@/utils/datetime'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const baseApi = import.meta.env.VITE_APP_BASE_API || ''
const loading = ref(false)
const courseInfo = ref<any>({})
const taskList = ref<any[]>([])
const signedTaskIds = ref<Array<string | number>>([])
const submittingTaskMap = reactive<Record<string, boolean>>({})

const getTaskStartDate = (task: any): Date | null => {
  const timeText = String(task?.trainingTime || task?.startTime || '').trim()
  if (!timeText) {
    return null
  }

  const [startText] = timeText.split(/\s*[至到]\s*/)
  return parseLocalDateTime(startText || timeText)
}

const isTaskExpired = (task: any) => {
  const startDate = getTaskStartDate(task)
  return Boolean(startDate && startDate.getTime() < Date.now())
}

const courseId = computed(() => String(route.params.id || route.query.id || ''))
const courseCoverUrl = computed(() => getCourseCover(baseApi, courseInfo.value))
const courseName = computed(() => getCourseName(courseInfo.value, '课程详情'))
// 获取并清理课程简介，避免重复显示"课程简介"标题
const courseDescription = computed(() => {
  const info = courseInfo.value || {}
  const nested = info.data || info.course || info.detail || {}

  const rawContent = getFirstValidHtml([
    info.courseContent,
    nested.courseContent,
    info.content,
    nested.content,
    info.courseDescription,
    nested.courseDescription,
    info.description,
    nested.description,
    info.courseIntro,
    nested.courseIntro,
    info.remark,
    nested.remark,
  ])

  // 清理HTML内容中可能存在的重复"课程简介"标题
  if (!rawContent) return rawContent

  // 移除HTML标签外的"课程简介"或"课程简介："前缀
  const patterns = [
    /^课程简介[:：]\s*/,  // 匹配"课程简介："或"课程简介："
    /^课程简介\s*/,        // 匹配"课程简介"（后面可能有空格）
    /^<[^>]*>\s*课程简介[:：]\s*<\/[^>]*>/,  // 匹配HTML标签包裹的"课程简介："
    /^<[^>]*>\s*课程简介\s*<\/[^>]*>/,        // 匹配HTML标签包裹的"课程简介"
  ]

  let cleanedContent = rawContent
  for (const pattern of patterns) {
    cleanedContent = cleanedContent.replace(pattern, '')
  }

  return cleanedContent.trim() || rawContent  // 如果清理后为空，返回原内容
})

const isTaskSigned = (task: any) => {
  const taskId = getTaskId(task)
  return Boolean(taskId) && signedTaskIds.value.includes(taskId)
}

const isTaskSubmitting = (task: any) => {
  const requestKey = String(getTaskId(task) || '')
  return Boolean(requestKey) && Boolean(submittingTaskMap[requestKey])
}

const ensureUserReady = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再报名')
    router.push({
      path: '/login',
      query: { redirect: route.fullPath },
    })
    return false
  }

  if (userStore.userId) {
    return true
  }

  try {
    await userStore.getInfo()
    return Boolean(userStore.userId)
  } catch (error) {
    ElMessage.warning('登录状态已失效，请重新登录')
    await userStore.logout()
    router.push({
      path: '/login',
      query: { redirect: route.fullPath },
    })
    return false
  }
}

const loadCourseDetailPage = async () => {
  if (!courseId.value) {
    courseInfo.value = {}
    taskList.value = []
    signedTaskIds.value = []
    return
  }

  loading.value = true

  try {
    const [courseResponse, taskResponse] = await Promise.all([
      getCourse(courseId.value, { skipErrorMessage: true }),
      listTask({ courseId: courseId.value }, { skipErrorMessage: true }),
    ])

    courseInfo.value = courseResponse?.data || courseResponse || {}
    taskList.value = taskResponse?.rows || []
    signedTaskIds.value = []
  } catch (error) {
    courseInfo.value = {}
    taskList.value = []
    ElMessage.error('课程详情加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleSignUp = async (task: any) => {
  const ready = await ensureUserReady()
  if (!ready) {
    return
  }

  const taskId = getTaskId(task)
  if (!taskId) {
    ElMessage.error('未找到培训任务标识，暂时无法报名')
    return
  }

  if (isTaskSigned(task) || isTaskSubmitting(task)) {
    return
  }

  const requestKey = String(taskId)
  submittingTaskMap[requestKey] = true

  try {
    await addRecord({
      taskId,
      courseId: courseId.value || getCourseId(courseInfo.value),
      userId: userStore.userId,
      userName: userStore.username || userStore.name || '',
    })
    signedTaskIds.value = [...signedTaskIds.value, taskId]
    ElMessage.success('报名成功，请等待审核')
  } finally {
    submittingTaskMap[requestKey] = false
  }
}

watch(
  () => courseId.value,
  () => {
    loadCourseDetailPage()
  },
  { immediate: true },
)
</script>

<template>
  <div v-loading="loading" class="course-detail-page">
    <el-card shadow="never" class="course-summary-card">
      <div class="summary-layout">
        <div class="cover-panel">
          <el-image v-if="courseCoverUrl" :src="courseCoverUrl" fit="cover" class="course-cover">
            <template #error>
              <div class="cover-placeholder">课程封面</div>
            </template>
          </el-image>
          <div v-else class="cover-placeholder">课程封面</div>
        </div>

        <div class="summary-content">
          <h1>{{ courseName }}</h1>
          <div v-if="courseDescription" class="summary-description" v-html="courseDescription"></div>
          <div v-else class="summary-empty">暂无内容</div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="task-card">
      <template #header>
        <div class="task-header">
          <h2>近期培训安排</h2>
          <span>查看本课程对应的培训时间、地点和讲师信息。</span>
        </div>
      </template>

      <el-table :data="taskList" stripe class="task-table">
        <el-table-column label="培训标题" min-width="220">
          <template #default="{ row }">
            <span class="task-title">{{ getTaskTitle(row) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="培训时间" min-width="200">
          <template #default="{ row }">
            {{ getTaskTime(row) }}
          </template>
        </el-table-column>

        <el-table-column label="培训地点" min-width="180">
          <template #default="{ row }">
            {{ getTaskLocation(row) }}
          </template>
        </el-table-column>

        <el-table-column label="讲师姓名" min-width="140">
          <template #default="{ row }">
            {{ getTaskTeacher(row) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              :disabled="isTaskSigned(row) || isTaskExpired(row)"
              :loading="isTaskSubmitting(row)"
              @click="handleSignUp(row)"
            >
              {{ isTaskSigned(row) ? '已报名' : isTaskExpired(row) ? '报名已截止' : '立即报名' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!taskList.length && !loading" description="暂无培训安排" />
    </el-card>
  </div>
</template>

<style scoped>
.course-detail-page {
  padding: 18px 80px 28px;
}

.course-summary-card,
.task-card {
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(246, 249, 253, 0.98));
}

.task-card {
  margin-top: 24px;
}

.summary-layout {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr);
  gap: 28px;
  align-items: start;
}

.course-cover,
.cover-placeholder {
  width: 100%;
  height: 280px;
  border-radius: 18px;
  display: block;
}

.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #123d82 0%, #2c72da 100%);
  color: #fff;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 2px;
}

.summary-content h1 {
  margin: 0 0 20px;
  font-size: 34px;
  line-height: 1.3;
  color: #17324d;
}

.summary-label {
  margin: 0 0 10px 0;
  color: #44627f;
  font-size: 16px;
  font-weight: 700;
}

.summary-description {
  color: #556f88;
  font-size: 15px;
  line-height: 1.9;
}

.summary-description :deep(p) {
  margin: 0 0 12px;
}

.summary-empty {
  color: #8a9aae;
  font-size: 15px;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 12px;
}

.task-header h2 {
  margin: 0;
  font-size: 26px;
  color: #17324d;
}

.task-header span {
  color: #7288a0;
  font-size: 14px;
}

.task-title {
  font-weight: 700;
  color: #17324d;
}

.task-table :deep(.el-button) {
  border-radius: 999px;
}

@media (max-width: 980px) {
  .course-detail-page {
    padding-left: 20px;
    padding-right: 20px;
  }

  .summary-layout {
    grid-template-columns: 1fr;
  }

  .task-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
