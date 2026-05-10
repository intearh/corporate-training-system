<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { storeToRefs } from 'pinia'
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AiAssistant from '@/components/AiAssistant/index.vue'
import { useUserStore } from '@/store/modules/user'
import { fetchAndSyncPortalUserProfile } from '@/utils/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 搜索框的标题状态（不持久化）
const searchTitle = ref('')
const { token, name, realName } = storeToRefs(userStore)

const navItems = [
  { label: '首页', path: '/home' },
  { label: '公告', path: '/notice' },
  { label: '课程大厅', path: '/course' },
  { label: '我的培训', path: '/training' },
  { label: '我的成绩', path: '/score' },
]

const isLoggedIn = computed(() => Boolean(token.value))
// 显示用户姓名，优先使用真实姓名，如果没有则使用昵称
const displayName = computed(() => realName.value || name.value)

const isMenuActive = (path: string) => route.path === path

const navigateTo = (path: string) => {
  router.push(path)
}

// 如果有token但没有用户信息，则尝试获取用户信息
const loadUserProfileIfNeeded = async () => {
  // 如果没有token，说明用户未登录，不需要获取用户信息
  if (!token.value) {
    return
  }

  // 如果已经有用户姓名，说明已经获取过用户信息，不需要重复获取
  if (name.value) {
    return
  }

  try {
    // 调用接口获取用户信息
    await userStore.getInfo()
  } catch (error) {
    // 如果获取用户信息失败（如token过期、网络错误等），清除token并重置状态
    console.error('获取用户信息失败:', error)
    await userStore.logout()
    userStore.resetUser()
  }
}

const handleLogout = async () => {
  try {
    await userStore.logout()
    ElMessage.success('已退出登录')
    // 退出后强制跳转到首页，确保状态完全刷新
    window.location.href = '/home'
  } catch (error) {
    console.error('退出登录失败:', error)
    // 如果退出失败，也强制刷新页面
    window.location.reload()
  }
}

// 处理搜索功能
const handleSearch = () => {
  const courseName = searchTitle.value.trim()

  router.push({
    path: '/course',
    query: courseName ? { courseName } : {},
  })
}

onMounted(() => {
  loadUserProfileIfNeeded()
})
</script>

<template>
  <div class="portal-layout">
    <header class="portal-header">
      <div class="top-bar">
        <div class="brand" @click="navigateTo('/home')">
          <span class="brand-badge">企</span>
          <div class="brand-copy">
            <strong>企业培训与成长中心</strong>
            <span>Corporate Learning Portal</span>
          </div>
        </div>

        <div class="account-area">
          <span class="slogan">提升职业技能，成就更好未来</span>
          <template v-if="isLoggedIn">
            <span class="user-name">{{ displayName || '当前用户' }}</span>
            <el-button text class="auth-button" @click="handleLogout">退出登录</el-button>
          </template>
          <template v-else>
            <el-button class="login-button" @click="navigateTo('/login')">登录</el-button>
          </template>
        </div>
      </div>

      <div class="nav-bar">
        <div class="nav-list">
          <template v-for="(item, index) in navItems" :key="item.path">
            <el-button text :class="{ active: isMenuActive(item.path) }" @click="navigateTo(item.path)">
              {{ item.label }}
            </el-button>
            <el-divider v-if="index < navItems.length - 1" direction="vertical" />
          </template>
        </div>

        <div class="search-box">
          <el-input
            v-model="searchTitle"
            size="large"
            clearable
            placeholder="请输入课程名称"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </header>

    <main class="portal-main">
      <div class="header-space"></div>
      <router-view />
    </main>

    <AiAssistant />
  </div>
</template>

<style scoped>
.portal-layout {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f8fb;
  color: #17324d;
}

.portal-header {
  position: fixed;
  inset: 0 0 auto;
  z-index: 20;
  backdrop-filter: blur(10px);
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  padding: 14px 80px;
  background: linear-gradient(135deg, #123b6a 0%, #0f4f94 58%, #1a69bd 100%);
  color: #fff;
  box-shadow: 0 10px 24px rgba(15, 79, 148, 0.18);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}

.brand-badge {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.16);
  font-size: 20px;
  font-weight: 700;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-copy strong {
  font-size: 20px;
  line-height: 1.2;
}

.brand-copy span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.76);
  letter-spacing: 0.4px;
}

.account-area {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.slogan,
.user-name {
  color: rgba(255, 255, 255, 0.92);
}

.user-name {
  font-weight: 600;
}

.login-button,
.auth-button {
  border-radius: 999px;
}

.login-button {
  border: 1px solid rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

.login-button:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.auth-button {
  color: #fff;
}

.nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  padding: 18px 80px 14px;
  background: rgba(245, 248, 251, 0.92);
  border-bottom: 1px solid rgba(18, 59, 106, 0.08);
}

.nav-list {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.nav-list :deep(.el-button) {
  margin: 0 14px;
  padding: 0;
  font-size: 22px;
  font-weight: 600;
  color: #28455f;
}

.nav-list :deep(.el-button.active),
.nav-list :deep(.el-button:hover) {
  color: #0f5fad;
}

.search-box {
  width: min(360px, 36vw);
}

.portal-main {
  flex: 1;
}

.header-space {
  height: 142px;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px rgba(15, 95, 173, 0.2);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(15, 95, 173, 0.5);
}

@media (max-width: 980px) {
  .top-bar,
  .nav-bar {
    padding-left: 20px;
    padding-right: 20px;
  }

  .top-bar,
  .nav-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .account-area {
    justify-content: flex-start;
  }

  .nav-list :deep(.el-button) {
    font-size: 18px;
  }

  .search-box {
    width: 100%;
  }

  .header-space {
    height: 206px;
  }
}

@media (max-width: 640px) {
  .brand-copy strong {
    font-size: 17px;
  }

  .nav-list :deep(.el-button) {
    margin: 0 8px;
    font-size: 16px;
  }

  .slogan {
    font-size: 13px;
  }
}
</style>
