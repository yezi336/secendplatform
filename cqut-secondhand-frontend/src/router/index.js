/**
 * 创建 Vue Router 实例，并注册全局前置守卫（登录校验、标题）。
 */
import { createRouter, createWebHistory } from 'vue-router'
import routes from './routes'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - ${import.meta.env.VITE_APP_TITLE}`
  }
  
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    if (!userStore.isLogin) {
      // 未登录，跳转到登录页
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    } else {
      if (to.meta.requiresAdmin && Number(userStore.userInfo?.userType) !== 9) {
        next({ path: '/403' })
      } else {
        next()
      }
    }
  } else if (to.path === '/login' && userStore.isLogin) {
    // 已登录，不允许访问登录页
    next({ path: '/' })
  } else {
    next()
  }
})

export default router
