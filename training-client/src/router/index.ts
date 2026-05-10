import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'layout',
      component: () => import('@/views/layout/index.vue'),
      redirect: '/home',
      children: [
        {
          path: '/home',
          name: 'home',
          component: () => import('@/views/home/index.vue'),
        },
        {
          path: '/notice',
          name: 'notice',
          component: () => import('@/views/notice/index.vue'),
        },
        {
          path: '/notice-details',
          name: 'noticeDetail',
          component: () => import('@/views/notice/details.vue'),
        },
        {
          path: '/course',
          name: 'courseHall',
          component: () => import('@/views/course/index.vue'),
        },
        {
          path: '/course/detail/:id',
          name: 'courseDetail',
          component: () => import('@/views/course/detail.vue'),
        },
        {
          path: '/training',
          name: 'training',
          component: () => import('@/views/training/index.vue'),
        },
        {
          path: '/score',
          name: 'score',
          component: () => import('@/views/score/index.vue'),
        },
      ],
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
    },
  ],
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const protectedPaths = ['/training', '/score']

  if (to.path === '/login' && userStore.token) {
    next({ path: '/' })
    return
  }

  if (!protectedPaths.includes(to.path)) {
    next()
    return
  }

  if (userStore.token) {
    next()
    return
  }

  ElMessage.error('您还未登录，请先登录后再继续操作')
  next({ path: '/login', query: { redirect: to.fullPath } })
})

export default router
