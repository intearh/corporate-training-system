<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listCourse } from '@/api/course'
import { getNotice, getNoticeById } from '@/api/notice'
import {
  getCourseCover,
  getCourseDetailPath,
  getCourseName,
  getNoticeDetailPath,
} from '@/utils/portal'

const route = useRoute()
const router = useRouter()
const baseApi = import.meta.env.VITE_APP_BASE_API || ''

const noticeDetail = ref<any>({})
const recentNoticeList = ref<any[]>([])
const recommendedCourseList = ref<any[]>([])

const courseQueryParams = reactive({
  pageNum: 1,
  pageSize: 4,
})

const loadNoticeDetail = async () => {
  if (!route.query.id) {
    noticeDetail.value = {}
    return
  }

  const response = await getNoticeById(route.query.id as string)
  noticeDetail.value = response?.data || {}
}

const loadSidebarData = async () => {
  const [noticeResponse, courseResponse] = await Promise.all([
    getNotice({ pageNum: 1, pageSize: 10 }, { skipErrorMessage: true }),
    listCourse(courseQueryParams, { skipErrorMessage: true }),
  ])

  recentNoticeList.value = noticeResponse?.rows || []
  recommendedCourseList.value = courseResponse?.rows || []
}

const goToNoticeDetail = (noticeId: string | number) => {
  router.push(getNoticeDetailPath(noticeId))
}

const goToCourseDetail = (course: any) => {
  router.push(getCourseDetailPath(course))
}

watch(
  () => route.query.id,
  () => {
    loadNoticeDetail()
  },
  { immediate: true },
)

onMounted(() => {
  loadSidebarData()
})
</script>

<template>
  <div class="container">
    <el-card class="detail-card">
      <div class="content">
        <div class="title">
          <h2>{{ noticeDetail.noticeTitle }}</h2>
          <div class="info">
            <span>时间：{{ noticeDetail.createTime }} | 发布人：{{ noticeDetail.createBy }}</span>
          </div>
          <el-divider />
        </div>
        <div class="body" v-html="noticeDetail.noticeContent"></div>
      </div>
    </el-card>

    <div class="side-panel">
      <el-card>
        <template #header>
          <h3>其他公告</h3>
        </template>

        <div class="notices">
          <div
            v-for="(item, index) in recentNoticeList"
            :key="item.noticeId"
            class="notice"
            @click="goToNoticeDetail(item.noticeId)"
          >
            {{ index + 1 }}. {{ item.noticeTitle }}
          </div>
        </div>
      </el-card>

      <el-card>
        <template #header>
          <h3>推荐课程</h3>
        </template>

        <div v-for="course in recommendedCourseList" :key="course.courseId || course.id" class="course-item">
          <div class="course-content" @click="goToCourseDetail(course)">
            <el-image
              v-if="getCourseCover(baseApi, course)"
              fit="cover"
              class="course-cover"
              :src="getCourseCover(baseApi, course)"
            />
            <div v-else class="course-cover course-placeholder">课程封面</div>
            <div class="course-title">
              <h3>{{ getCourseName(course, '推荐课程') }}</h3>
            </div>
          </div>
          <el-divider />
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.container {
  display: flex;
  gap: 24px;
  padding: 10px 80px 24px;
}

.detail-card {
  width: min(100%, 980px);
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
}

.side-panel {
  flex: 1;
}

.content .title {
  margin-top: 8px;
  text-align: center;
}

.content .title h2 {
  margin: 0;
  font-size: 28px;
  color: #17324d;
}

.content .info {
  margin-top: 15px;
}

.content .info span {
  font-size: 14px;
  color: #7f91a6;
}

.content .body {
  padding: 5px;
  line-height: 1.9;
  color: #36516a;
}

.side-panel .el-card + .el-card {
  margin-top: 24px;
}

h3 {
  margin: 0;
}

.notices {
  display: flex;
  gap: 10px;
  flex-direction: column;
}

.notice {
  font-size: 15px;
  cursor: pointer;
  color: #28455f;
}

.notice:hover {
  color: #0f5fad;
}

.course-item {
  cursor: pointer;
}

.course-cover {
  width: 100%;
  height: 160px;
  display: block;
  border-radius: 12px;
}

.course-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #123d82 0%, #2d73da 100%);
  color: #fff;
  font-weight: 700;
}

.course-title {
  margin-top: 12px;
}

.course-title h3 {
  font-size: 18px;
  color: #17324d;
}

@media (max-width: 980px) {
  .container {
    padding-left: 20px;
    padding-right: 20px;
    flex-direction: column;
  }

  .detail-card {
    width: 100%;
  }
}
</style>
