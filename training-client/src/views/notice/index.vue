<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getNotice } from '@/api/notice'
import { getNoticeDetailPath } from '@/utils/portal'

const router = useRouter()

const noticeTypeOptions = [
  { label: '综合', value: '' },
  { label: '通知', value: 1 },
  { label: '公告', value: 2 },
]

const noticeList = ref<any[]>([])
const activeNoticeType = ref<string | number>('')

const loadNoticeList = async () => {
  const response = await getNotice(
    {
      pageNum: 1,
      pageSize: 10,
      noticeType: activeNoticeType.value,
    },
    { skipErrorMessage: true },
  )

  noticeList.value = response?.rows || []
}

const goToNoticeDetail = (noticeId: string | number) => {
  router.push(getNoticeDetailPath(noticeId))
}

watch(activeNoticeType, () => {
  loadNoticeList()
})

onMounted(() => {
  loadNoticeList()
})
</script>

<template>
  <div class="container">
    <el-card class="list-card">
      <el-tabs v-model="activeNoticeType">
        <el-tab-pane v-for="type in noticeTypeOptions" :key="type.label" :name="type.value">
          <template #label>
            <h2>{{ type.label }}</h2>
          </template>

          <div class="notices">
            <div
              v-for="item in noticeList"
              :key="item.noticeId"
              class="notice"
              @click="goToNoticeDetail(item.noticeId)"
            >
              <div class="notice-main">
                <div class="notice-left">
                  <el-tag v-if="item.noticeType == 1" type="success">通知</el-tag>
                  <el-tag v-else type="warning">公告</el-tag>
                  <span>{{ item.noticeTitle }}</span>
                </div>
                <span class="notice-time">{{ item.createTime }}</span>
              </div>
              <el-divider />
            </div>
          </div>

          <el-empty v-if="!noticeList.length" description="暂无公告数据" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.container {
  padding: 10px 80px 24px;
}

.list-card {
  border: 1px solid rgba(15, 95, 173, 0.08);
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(246, 249, 253, 0.98));
}

.notices {
  margin-top: 20px;
}

.notice {
  cursor: pointer;
}

.notice-main {
  display: flex;
  justify-content: space-between;
  gap: 20px;
}

.notice-left {
  display: flex;
  gap: 10px;
  align-items: center;
}

.notice-left span {
  font-size: 16px;
  letter-spacing: 0.4px;
  color: #223b55;
}

.notice-time {
  font-size: 14px;
  color: #8b9bb0;
}

@media (max-width: 980px) {
  .container {
    padding-left: 20px;
    padding-right: 20px;
  }

  .notice-main {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
