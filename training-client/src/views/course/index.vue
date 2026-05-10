<script setup lang="ts">
import { Search } from '@element-plus/icons-vue'
import { onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listCourse } from '@/api/course'
import { getCourseCover, getCourseDetailPath, getCourseName, getCourseSummary } from '@/utils/portal'
import { parseLocalDateTime } from '@/utils/datetime'

const route = useRoute()
const router = useRouter()
const baseApi = import.meta.env.VITE_APP_BASE_API || ''

const queryParams = reactive({
  pageNum: 1,
  pageSize: 8,
  courseName: '',
})

const courseList = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

// 获取系统当前时间：使用定时刷新，避免用户长时间停留页面后时间判断不准确
const nowTimestamp = ref(Date.now())
let nowTimer: number | undefined

/**
 * 获取课程对应的“开课时间”
 * 优先级：课程字段 start_time/startTime/trainTime -> 课程下的任务列表字段（若存在）
 * @param course 课程对象
 */
const getCourseStartTimeInfo = (course: any) => {
  const directValue =
    course?.start_time ||
    course?.startTime ||
    course?.start_time_str ||
    course?.trainTime ||
    course?.trainingTime ||
    course?.taskTime ||
    ''

  if (directValue) {
    return { hasValue: true, date: parseLocalDateTime(directValue) }
  }

  const taskList: any[] =
    course?.taskList || course?.tasks || course?.taskVoList || course?.trainingTaskList || []

  const taskStartDates = taskList
    .map((task) => parseLocalDateTime(task?.start_time || task?.startTime || task?.trainingTime || task?.taskTime))
    .filter((date): date is Date => Boolean(date))
    .sort((a, b) => a.getTime() - b.getTime())

  if (taskList.length) {
    return { hasValue: true, date: taskStartDates[0] || null }
  }

  return { hasValue: false, date: null }
}

/**
 * 校验课程是否已截止报名
 * 逻辑：课程开课时间早于当前时间 => 截止；时间存在但无法解析 => 按严格规则视为截止
 * @param course 课程对象
 */
const isCourseExpired = (course: any) => {
  const startTimeInfo = getCourseStartTimeInfo(course)
  if (!startTimeInfo.hasValue) {
    return false
  }

  if (!startTimeInfo.date) {
    return true
  }

  return startTimeInfo.date.getTime() < nowTimestamp.value
}

const syncCourseNameFromRoute = () => {
  queryParams.courseName = typeof route.query.courseName === 'string' ? route.query.courseName.trim() : ''
}

const loadCourseList = async () => {
  loading.value = true

  try {
    const response = await listCourse({ ...queryParams }, { skipErrorMessage: true })
    courseList.value = response?.rows || []
    total.value = response?.total || 0
  } catch (error) {
    courseList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  const courseName = queryParams.courseName.trim()

  router.push({
    path: '/course',
    query: courseName ? { courseName } : {},
  })
}

const handleSizeChange = (pageSize: number) => {
  queryParams.pageSize = pageSize
  queryParams.pageNum = 1
  loadCourseList()
}

const handleCurrentChange = (pageNum: number) => {
  queryParams.pageNum = pageNum
  loadCourseList()
}

const handleViewDetail = (course: any) => {
  router.push(getCourseDetailPath(course))
}

watch(
  () => route.query.courseName,
  () => {
    syncCourseNameFromRoute()
    queryParams.pageNum = 1
    loadCourseList()
  },
  { immediate: true },
)

onMounted(() => {
  nowTimer = window.setInterval(() => {
    nowTimestamp.value = Date.now()
  }, 30_000)
})

onUnmounted(() => {
  if (nowTimer) {
    window.clearInterval(nowTimer)
  }
})
</script>

<template>
  <div class="course-hall">
    <el-card class="search-card" shadow="never">
      <div class="search-bar">
        <el-input
          v-model="queryParams.courseName"
          size="large"
          clearable
          placeholder="请输入课程名称"
          :prefix-icon="Search"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
      </div>
    </el-card>

    <div v-loading="loading" class="course-content">
      <el-row :gutter="24">
        <el-col
          v-for="course in courseList"
          :key="course.courseId || course.id || getCourseName(course)"
          :xs="24"
          :sm="12"
          :md="12"
          :lg="6"
          class="course-col"
        >
          <el-card shadow="hover" class="course-card">
            <div class="cover-wrapper">
              <el-image
                v-if="getCourseCover(baseApi, course)"
                :src="getCourseCover(baseApi, course)"
                fit="cover"
                class="course-cover"
              >
                <template #error>
                  <div class="image-error">课程封面</div>
                </template>
              </el-image>
              <div v-else class="image-error">课程封面</div>
            </div>

            <div class="course-info">
              <h3>{{ getCourseName(course) }}</h3>
              <p>{{ getCourseSummary(course, '围绕岗位能力与业务成长打造的高质量课程内容。') }}</p>
            </div>

            <div class="course-actions">
              <el-button
                type="primary"
                :disabled="isCourseExpired(course)"
                @click="handleViewDetail(course)"
              >
                {{ isCourseExpired(course) ? '报名已截止' : '查看详情' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div v-if="!courseList.length && !loading" class="empty-state">
        <el-empty description="暂无课程数据" />
      </div>
    </div>

    <div class="pagination-wrap">
      <el-pagination
        :current-page="queryParams.pageNum"
        :page-size="queryParams.pageSize"
        :page-sizes="[8, 12, 16, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<style scoped>
.course-hall {
  padding: 18px 80px 28px;
}

.search-card {
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 18px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(247, 250, 253, 0.98));
}

.search-bar {
  display: flex;
  gap: 16px;
  align-items: center;
}

.search-bar :deep(.el-input) {
  flex: 1;
}

.search-bar :deep(.el-input__wrapper) {
  min-height: 44px;
  border-radius: 12px;
}

.search-bar :deep(.el-button) {
  min-width: 120px;
  border-radius: 12px;
}

.course-content {
  margin-top: 22px;
  min-height: 320px;
}

.course-col {
  margin-bottom: 24px;
}

.course-card {
  border: none;
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 14px 32px rgba(18, 50, 77, 0.08);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.course-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 22px 42px rgba(18, 50, 77, 0.14);
}

.cover-wrapper {
  margin: -20px -20px 0;
}

.course-cover,
.image-error {
  width: 100%;
  height: 200px;
  display: block;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #123d82 0%, #2d73da 100%);
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
}

.course-info {
  padding-top: 18px;
}

.course-info h3 {
  margin: 0;
  font-size: 20px;
  line-height: 1.4;
  font-weight: 700;
  color: #17324d;
}

.course-info p {
  margin: 12px 0 0;
  min-height: 68px;
  color: #627a92;
  font-size: 14px;
  line-height: 1.8;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.course-actions :deep(.el-button) {
  border-radius: 999px;
  padding: 10px 18px;
}

.empty-state {
  padding: 40px 0 10px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 8px;
  padding-bottom: 8px;
}

@media (max-width: 980px) {
  .course-hall {
    padding-left: 20px;
    padding-right: 20px;
  }

  .search-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-bar :deep(.el-button) {
    width: 100%;
  }
}
</style>
