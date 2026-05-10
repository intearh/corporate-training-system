<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { storeToRefs } from 'pinia'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listMyEnroll } from '@/api/record'
import { useUserStore } from '@/store/modules/user'
import {
  getRecordCourseName,
  getRecordScoreLevel,
  getRecordScoreText,
} from '@/utils/portal'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const scoreRecordList = ref<any[]>([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userId: '',
})

const currentUserId = computed(() => String(userStore.userId || ''))

const ensureUserReady = async () => {
  if (!userStore.token) {
    router.push('/login')
    return false
  }

  if (currentUserId.value) {
    return true
  }

  try {
    await userStore.getInfo()
    return Boolean(userStore.userId)
  } catch (error) {
    ElMessage.error('用户信息加载失败，请重新登录')
    await userStore.logout()
    router.push('/login')
    return false
  }
}

const loadScoreRecordList = async () => {
  const ready = await ensureUserReady()
  if (!ready) {
    return
  }

  loading.value = true
  queryParams.userId = currentUserId.value

  try {
    const response = await listMyEnroll({ ...queryParams }, { skipErrorMessage: true })
    scoreRecordList.value = response?.rows || []
    total.value = response?.total || 0
  } catch (error: any) {
    scoreRecordList.value = []
    total.value = 0
    ElMessage.error(error?.msg || error?.message || '成绩记录加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleCurrentChange = (pageNum: number) => {
  queryParams.pageNum = pageNum
  loadScoreRecordList()
}

const handleSizeChange = (pageSize: number) => {
  queryParams.pageSize = pageSize
  queryParams.pageNum = 1
  loadScoreRecordList()
}

onMounted(() => {
  loadScoreRecordList()
})
</script>

<template>
  <div class="score-page">
    <el-card class="score-card" shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>我的成绩</h2>
            <p>查看自己参与培训后的考核分数与成绩评定。</p>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="scoreRecordList" stripe class="score-table">
        <el-table-column label="培训课程名称" min-width="260">
          <template #default="{ row }">
            <span class="course-name">{{ getRecordCourseName(row) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="培训时间" prop="trainTime" min-width="240">
          <template #default="{ row }">
            {{ row.trainTime }}
          </template>
        </el-table-column>

        <el-table-column label="培训地点" prop="trainLocation" min-width="220">
          <template #default="{ row }">
            {{ row.trainLocation }}
          </template>
        </el-table-column>

        <el-table-column label="考核分数" width="120" align="center">
          <template #default="{ row }">
            <span class="score-value">{{ getRecordScoreText(row) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="成绩评定" width="140" align="center">
          <template #default="{ row }">
            <el-tag :type="getRecordScoreLevel(row).type" effect="light">
              {{ getRecordScoreLevel(row).text }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!scoreRecordList.length && !loading" description="暂无成绩记录" />

      <div class="pagination-wrap">
        <el-pagination
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.score-page {
  padding: 18px 80px 28px;
}

.score-card {
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(246, 249, 253, 0.98));
}

.page-header h2 {
  margin: 0;
  font-size: 30px;
  color: #17324d;
}

.page-header p {
  margin: 10px 0 0;
  font-size: 14px;
  color: #71869e;
}

.score-table {
  margin-top: 4px;
}

.course-name {
  font-weight: 700;
  color: #17324d;
}

.score-value {
  font-weight: 600;
  color: #17324d;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 980px) {
  .score-page {
    padding-left: 20px;
    padding-right: 20px;
  }
}
</style>
