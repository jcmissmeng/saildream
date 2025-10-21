import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

/**
 * 认证状态管理
 * 管理用户登录状态、token和用户信息
 */
export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref(localStorage.getItem('token'))
  const userInfo = ref(null)
  const loading = ref(false)

  // 计算属性
  const isAuthenticated = computed(() => !!token.value)
  const userRoles = computed(() => userInfo.value?.authorities || [])

  // Actions
  const login = async (loginData) => {
    loading.value = true
    try {
      const response = await authApi.login(loginData)
      
      // 保存token和用户信息
      token.value = response.token
      userInfo.value = response.user
      
      // 持久化存储
      localStorage.setItem('token', response.token)
      localStorage.setItem('userInfo', JSON.stringify(response.user))
      
      return response
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const register = async (registerData) => {
    loading.value = true
    try {
      const response = await authApi.register(registerData)
      return response
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    token.value = null
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const refreshToken = async () => {
    try {
      const response = await authApi.refreshToken(token.value)
      token.value = response.token
      localStorage.setItem('token', response.token)
      return response
    } catch (error) {
      logout()
      throw error
    }
  }

  const initializeAuth = () => {
    const storedToken = localStorage.getItem('token')
    const storedUserInfo = localStorage.getItem('userInfo')
    
    if (storedToken && storedUserInfo) {
      token.value = storedToken
      userInfo.value = JSON.parse(storedUserInfo)
    }
  }

  const hasRole = (role) => {
    return userRoles.value.includes(role)
  }

  return {
    // 状态
    token,
    userInfo,
    loading,
    
    // 计算属性
    isAuthenticated,
    userRoles,
    
    // Actions
    login,
    register,
    logout,
    refreshToken,
    initializeAuth,
    hasRole
  }
})