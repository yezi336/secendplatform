/**
 * 前端登录态：token / userInfo（与 localStorage 同步）及登录/登出/拉取资料。
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authApi from '@/api/auth'
import userApi from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const isLogin = computed(() => !!token.value)
  
  // 登录
  const login = async (loginData) => {
    try {
      const response = await authApi.login(loginData)
      
      // 保存token和用户信息
      token.value = response.token
      userInfo.value = response
      
      // 持久化存储
      localStorage.setItem('token', response.token)
      localStorage.setItem('userInfo', JSON.stringify(response))
      
      return Promise.resolve(response)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  // 注销
  const logout = async () => {
    try {
      await authApi.logout()
    } finally {
      clearUser()
    }
  }
  
  // 清除用户信息
  const clearUser = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 更新用户信息
  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }
  
  // 从服务端拉取当前用户信息
  const fetchUserInfo = async () => {
    if (!token.value) return
    try {
      const info = await userApi.getCurrentUserInfo()
      if (info) {
        userInfo.value = { ...userInfo.value, ...info }
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
  
  return {
    token,
    userInfo,
    isLogin,
    login,
    logout,
    clearUser,
    updateUserInfo,
    fetchUserInfo
  }
})