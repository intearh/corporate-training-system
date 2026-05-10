import router from './router'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isHttp, isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register']

const isWhiteList = (path) => whiteList.some((pattern) => isPathMatch(pattern, path))

let permissionInitPromise = null

function ensureNotFoundRoute() {
  if (!router.hasRoute('NotFound')) {
    router.addRoute({
      name: 'NotFound',
      path: '/:pathMatch(.*)*',
      component: () => import('@/views/error/404'),
      hidden: true
    })
  }
}

function ensurePermissionRoutes() {
  if (permissionInitPromise) {
    return permissionInitPromise
  }

  const userStore = useUserStore()
  const permissionStore = usePermissionStore()

  isRelogin.show = true
  permissionInitPromise = userStore.getInfo()
    .then(() => permissionStore.generateRoutes())
    .then((accessRoutes) => {
      accessRoutes.forEach((route) => {
        if (!isHttp(route.path)) {
          router.addRoute(route)
        }
      })
      ensureNotFoundRoute()
      return accessRoutes
    })
    .catch((err) => {
      ensureNotFoundRoute()
      throw err
    })
    .finally(() => {
      isRelogin.show = false
      permissionInitPromise = null
    })

  return permissionInitPromise
}

router.beforeEach(async (to, from, next) => {
  if (to.path === '/record') {
    next({ path: '/system/record', query: to.query, hash: to.hash, replace: true })
    return
  }

  NProgress.start()

  if (getToken()) {
    if (to.meta.title) {
      useSettingsStore().setTitle(to.meta.title)
    }

    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
      return
    }

    if (isWhiteList(to.path)) {
      next()
      return
    }

    const userStore = useUserStore()
    if (userStore.roles.length > 0) {
      next()
      return
    }

    const hasStaticMatch = Array.isArray(to.matched) && to.matched.length > 0

    if (hasStaticMatch) {
      ensurePermissionRoutes().catch((err) => {
        ElMessage.error(err?.message || '获取菜单失败，请检查后端服务')
      })
      next()
      return
    }

    try {
      await ensurePermissionRoutes()
      next({ ...to, replace: true })
    } catch (err) {
      if (!router.hasRoute('NotFound')) {
        ensureNotFoundRoute()
      }
      ElMessage.error(err?.message || '获取菜单失败，请检查后端服务')
      next({ ...to, replace: true })
    }
    return
  }

  if (isWhiteList(to.path)) {
    next()
  } else {
    next(`/login?redirect=${to.fullPath}`)
    NProgress.done()
  }
})

router.afterEach(() => {
  NProgress.done()
})
