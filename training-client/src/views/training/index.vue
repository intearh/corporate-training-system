<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listMyEnroll, cancelEnroll } from '@/api/record'
import { useUserStore } from '@/store/modules/user'
import { getRecordCourseName, getRecordTrainingLocation, getRecordTrainingTime } from '@/utils/portal'
import { parseLocalDateTime, parseTimeRange } from '@/utils/datetime'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const trainingRecordList = ref<any[]>([])
const total = ref(0)
const nowDate = ref(new Date())
const nowTimestamp = computed(() => nowDate.value.getTime())
let nowTimer: number | undefined

const getRowStatusValue = (row: any): string => String(row?.regStatus ?? row?.auditStatus ?? row?.status ?? '')
const isApproved = (row: any) => getRowStatusValue(row) === '1'
const isPending = (row: any) => getRowStatusValue(row) === '0'
const isRejected = (row: any) => getRowStatusValue(row) === '2'

const getRowTimeRange = (row: any) => {
  const range = parseTimeRange(row?.trainTime || row?.trainingTime || row?.taskTime || '')

  return {
    start: parseLocalDateTime(row?.startTime || row?.start_time || '') || range.start,
    end: parseLocalDateTime(row?.endTime || row?.end_time || '') || range.end,
  }
}

const isFinished = (row: any) => {
  const { start, end } = getRowTimeRange(row)
  const compareDate = end || start
  return Boolean(compareDate && compareDate.getTime() < nowTimestamp.value)
}

const hasStarted = (row: any) => {
  const { start } = getRowTimeRange(row)
  return Boolean(start && nowTimestamp.value >= start.getTime())
}

const getStatusTag = (row: any): { type: 'success' | 'warning' | 'danger' | 'info'; text: string } => {
  if (isFinished(row)) {
    return { type: 'info', text: '已完成' }
  }

  if (isPending(row)) {
    return { type: 'warning', text: '待审核' }
  }

  if (isApproved(row)) {
    return { type: 'success', text: hasStarted(row) ? '培训中' : '报名成功' }
  }

  if (isRejected(row)) {
    return { type: 'danger', text: '已拒绝' }
  }

  if (getRowStatusValue(row) === '3') {
    return { type: 'info', text: '已取消' }
  }

  return { type: 'info', text: '状态未知' }
}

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

const loadTrainingRecordList = async () => {
  const ready = await ensureUserReady()
  if (!ready) {
    return
  }

  loading.value = true

  try {
    queryParams.userId = currentUserId.value
    const response = await listMyEnroll({ ...queryParams }, { skipErrorMessage: true })

    trainingRecordList.value = response?.rows || response?.data?.rows || response?.data || []
    total.value = response?.total || response?.data?.total || 0
  } catch (error: any) {
    trainingRecordList.value = []
    total.value = 0
    ElMessage.error(error?.msg || error?.message || '培训报名记录加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleCheckIn = (row: any) => {
  if (!isApproved(row) || isFinished(row) || !hasStarted(row)) {
    return
  }

  ElMessage.success('签到功能已预留，可继续对接真实签到接口')
}

const handleCancelEnroll = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要取消本次报名吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
    })

    // 调用后端API取消报名
    const response = await cancelEnroll(row.recordId)

    if (response.code === 200) {
      ElMessage.success('取消报名成功')
      loadTrainingRecordList()
    } else {
      ElMessage.error(response.msg || '取消报名失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消报名过程中发生错误')
    }
  }
}

const handleCurrentChange = (pageNum: number) => {
  queryParams.pageNum = pageNum
  loadTrainingRecordList()
}

const handleSizeChange = (pageSize: number) => {
  queryParams.pageSize = pageSize
  queryParams.pageNum = 1
  loadTrainingRecordList()
}

onMounted(() => {
  loadTrainingRecordList()
  nowTimer = window.setInterval(() => {
    nowDate.value = new Date()
  }, 30_000)
})

onUnmounted(() => {
  if (nowTimer) {
    window.clearInterval(nowTimer)
  }
})
</script>

<template>
  <div class="training-page">
    <el-card class="training-card" shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h2>我的培训</h2>
            <p>查看自己已报名的培训安排、审核进度与后续签到入口。</p>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="trainingRecordList" stripe class="training-table">
        <el-table-column label="培训课程名称" prop="courseName" min-width="260">
          <template #default="{ row }">
            <span class="course-name">{{ getRecordCourseName(row) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="培训时间" prop="trainTime" min-width="240">
          <template #default="{ row }">
            {{ getRecordTrainingTime(row) }}
          </template>
        </el-table-column>

        <el-table-column label="培训地点" prop="trainLocation" min-width="220">
          <template #default="{ row }">
            {{ getRecordTrainingLocation(row) }}
          </template>
        </el-table-column>

        <el-table-column label="审核状态" prop="regStatus" width="140" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row).type" effect="light">
              {{ getStatusTag(scope.row).text }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="scope">
            <span v-if="isFinished(scope.row)" class="op-finished">已完成</span>

            <!-- 状态 0（待审核）：只显示 【取消报名】 按钮 -->
            <el-button
              v-else-if="isPending(scope.row)"
              type="danger"
              text
              @click="handleCancelEnroll(scope.row)"
            >
              取消报名
            </el-button>

            <!-- 状态 1（报名成功/已通过）：显示 【签到】 按钮 -->
            <el-button
              v-else-if="isApproved(scope.row)"
              type="primary"
              :disabled="!hasStarted(scope.row)"
              @click="handleCheckIn(scope.row)"
            >
              签到
            </el-button>

            <!-- 状态 2（已拒绝）和状态 3（已取消）：不显示任何可操作的按钮 -->
            <span v-else class="op-muted">-</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!trainingRecordList.length && !loading" description="暂无培训报名记录" />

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
.training-page {
  padding: 18px 80px 28px;
}

.training-card {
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

.training-table {
  margin-top: 4px;
}

.course-name {
  font-weight: 700;
  color: #17324d;
}

.op-finished {
  color: #9aa9bb;
  font-size: 14px;
}

.op-muted {
  color: #9aa9bb;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 980px) {
  .training-page {
    padding-left: 20px;
    padding-right: 20px;
  }
}
</style>