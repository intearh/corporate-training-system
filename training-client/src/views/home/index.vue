<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { listCourse } from '@/api/course'
import { getNotice } from '@/api/notice'
import {
  getCourseCover,
  getCourseDetailPath,
  getCourseName,
  getCourseSummary,
  getNoticeDetailPath,
} from '@/utils/portal'
import { useUserStore } from '@/store/modules/user'
import { storeToRefs } from 'pinia'

const router = useRouter()
const userStore = useUserStore()
const { token } = storeToRefs(userStore)
const isAuthenticated = computed(() => Boolean(token.value))
const baseApi = import.meta.env.VITE_APP_BASE_API || ''

const noticeList = ref<any[]>([])
const recommendedCourseList = ref<any[]>([])

const loadNoticeList = async () => {
  try {
    const response = await getNotice({ pageNum: 1, pageSize: 10 }, { skipErrorMessage: true })
    noticeList.value = response?.rows || []
  } catch (error) {
    noticeList.value = []
  }
}

const loadRecommendedCourseList = async () => {
  try {
    const response = await listCourse({ pageNum: 1, pageSize: 8 }, { skipErrorMessage: true })
    recommendedCourseList.value = response?.rows || []
  } catch (error) {
    recommendedCourseList.value = []
  }
}

const goToNoticeCenter = () => {
  router.push('/notice')
}

const goToCourseCenter = () => {
  router.push('/course')
}

const goToNoticeDetail = (noticeId: string | number) => {
  router.push(getNoticeDetailPath(noticeId))
}

const goToCourseDetail = (course: any) => {
  router.push(getCourseDetailPath(course))
}

onMounted(() => {
  loadNoticeList()
  loadRecommendedCourseList()
})
</script>

<template>
  <div class="hero-layout">
    <div class="notice-panel">
      <el-card class="notice-card">
        <template #header>
          <div class="notice-header">
            <span class="notice-title">通知公告</span>
            <el-button text @click="goToNoticeCenter">查看更多</el-button>
          </div>
        </template>

        <div class="notice-list">
          <div
            v-for="(notice, index) in noticeList"
            :key="notice.noticeId || index"
            class="notice-item"
            @click="goToNoticeDetail(notice.noticeId)"
          >
            <span class="notice-index">{{ index + 1 }}</span>
            <span class="notice-text">{{ notice.noticeTitle }}</span>
          </div>
          <el-empty v-if="!noticeList.length" description="暂无公告" />
        </div>
      </el-card>
    </div>

    <div class="banner-panel">
      <div class="hero-banner">
        <div class="hero-overlay">
          <span class="hero-tag">Enterprise Learning</span>
          <h1>欢迎来到企业培训与成长中心</h1>
          <p>提升职业技能，成就更好未来</p>
        </div>
      </div>
    </div>
  </div>

  <div class="course-section">
    <el-card class="course-wrapper">
      <template #header>
        <div class="course-header">
          <div>
            <h3>推荐课程</h3>
            <p>精选企业培训课程，帮助员工持续成长、快速融入岗位场景。</p>
          </div>
          <el-button text @click="goToCourseCenter">查看全部</el-button>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col
          v-for="course in recommendedCourseList"
          :key="course.courseId || course.id || getCourseName(course)"
          :xs="24"
          :sm="12"
          :md="12"
          :lg="6"
          class="course-col"
        >
          <el-card shadow="hover" class="course-card">
            <div class="cover-shell">
              <el-image
                v-if="getCourseCover(baseApi, course)"
                :src="getCourseCover(baseApi, course)"
                fit="cover"
                class="course-cover"
              >
                <template #error>
                  <div class="cover-placeholder">课程封面</div>
                </template>
              </el-image>
              <div v-else class="cover-placeholder">课程封面</div>
            </div>

            <div class="course-content">
              <h4>{{ getCourseName(course) }}</h4>
              <p class="course-desc">{{ getCourseSummary(course) }}</p>
            </div>

            <div class="course-footer">
              <el-button type="primary" plain @click="goToCourseDetail(course)">查看详情</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="!recommendedCourseList.length" :description="isAuthenticated ? '暂无推荐课程' : '请登录后查看'" />
    </el-card>
  </div>
</template>

<style scoped>
.hero-layout {
  padding: 15px 80px;
  display: flex;
  gap: 32px;
  min-height: auto;
  align-items: stretch;
}

.notice-panel {
  width: 480px;
  flex-shrink: 0;
}

.notice-card {
  height: 450px;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(246, 249, 253, 0.98));
  box-shadow: 0 8px 24px rgba(15, 95, 173, 0.12);
}

.notice-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-shrink: 0;
}

.notice-title {
  font-size: 24px;
  font-weight: 700;
  color: #17324d;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow-y: auto;
  flex: 1;
  padding-right: 8px;
}

/* 自定义滚动条样式 */
.notice-list::-webkit-scrollbar {
  width: 6px;
}

.notice-list::-webkit-scrollbar-track {
  background: rgba(15, 95, 173, 0.05);
  border-radius: 3px;
}

.notice-list::-webkit-scrollbar-thumb {
  background: rgba(15, 95, 173, 0.3);
  border-radius: 3px;
}

.notice-list::-webkit-scrollbar-thumb:hover {
  background: rgba(15, 95, 173, 0.5);
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f7faff;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.notice-item:hover {
  transform: translateX(4px);
  box-shadow: 0 12px 24px rgba(19, 61, 130, 0.08);
  background: #eef5ff;
}

.notice-index {
  width: 26px;
  height: 26px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #123d82 0%, #2b70d7 100%);
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
}

.notice-text {
  line-height: 1.6;
  color: #314d67;
  font-size: 15px;
  flex: 1;
}

.banner-panel {
  flex: 1;
  min-width: 0;
}

.hero-banner {
  height: 450px;
  border-radius: 24px;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0b2a5b 0%, #144e9f 52%, #5fa8ff 100%);
  box-shadow: 0 20px 45px rgba(11, 42, 91, 0.25);
}

.hero-banner::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 18% 24%, rgba(255, 255, 255, 0.22), transparent 26%),
    radial-gradient(circle at 80% 28%, rgba(255, 255, 255, 0.14), transparent 22%),
    linear-gradient(120deg, rgba(255, 255, 255, 0.08), transparent 58%);
}

.hero-overlay {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
  padding: 0 40px;
}

.hero-tag {
  display: inline-flex;
  padding: 8px 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-size: 14px;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.hero-overlay h1 {
  margin: 18px 0 0;
  font-size: 32px;
  line-height: 1.4;
  letter-spacing: 2px;
  text-shadow: 0 8px 20px rgba(0, 0, 0, 0.18);
}

.hero-overlay p {
  margin: 16px 0 0;
  font-size: 16px;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.92);
}

.course-section {
  padding: 20px 80px 30px;
}

.course-wrapper {
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(246, 249, 253, 0.98));
  box-shadow: 0 8px 24px rgba(15, 95, 173, 0.12);
}

.course-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
}

.course-header h3 {
  margin: 0;
  font-size: 26px;
  color: #17324d;
}

.course-header p {
  margin: 8px 0 0;
  color: #6b8198;
  font-size: 15px;
}

.course-col {
  margin-bottom: 24px;
}

.course-card {
  border: none;
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 14px 32px rgba(20, 53, 94, 0.08);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.course-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 22px 42px rgba(20, 53, 94, 0.14);
}

.cover-shell {
  margin: -20px -20px 0;
}

.course-cover,
.cover-placeholder {
  width: 100%;
  height: 210px;
  display: block;
}

.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #123d82 0%, #2b70d7 100%);
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 1px;
}

.course-content {
  padding-top: 18px;
}

.course-content h4 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #17324d;
  line-height: 1.4;
}

.course-desc {
  margin: 12px 0 0;
  color: #60758c;
  font-size: 14px;
  line-height: 1.8;
  min-height: 76px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-footer {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

.course-footer :deep(.el-button) {
  border-radius: 999px;
  padding: 10px 18px;
}

@media (max-width: 980px) {
  .hero-layout,
  .course-section {
    padding-left: 20px;
    padding-right: 20px;
  }

  .hero-layout {
    flex-direction: column;
    min-height: auto;
  }

  .notice-panel {
    width: 100%;
    order: 1;
  }

  .notice-card {
    height: 400px;
  }

  .banner-panel {
    order: 2;
  }

  .hero-banner {
    height: 320px;
  }

  .hero-overlay {
    padding: 0 30px;
  }

  .hero-overlay h1 {
    font-size: 28px;
  }

  .hero-overlay p {
    font-size: 15px;
  }

  .course-header {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 640px) {
  .hero-layout {
    gap: 20px;
  }

  .notice-panel {
    width: 100%;
  }

  .notice-card {
    height: 380px;
  }

  .notice-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-overlay {
    padding: 0 20px;
  }

  .hero-overlay h1 {
    font-size: 24px;
  }

  .hero-overlay p {
    font-size: 14px;
  }

  .hero-banner {
    height: 280px;
  }

  .course-header h3 {
    font-size: 24px;
  }

  .course-header p {
    font-size: 13px;
  }
}
</style>
