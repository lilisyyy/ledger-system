import { defineStore } from 'pinia'
import { authApi, userApi } from '../api'
export const useUserStore = defineStore('user', {
  state: () => ({ token: localStorage.getItem('token') || '', info: null }),
  actions: {
    async login(data) {
      const res = await authApi.login(data)
      this.token = res.token
      this.info = res.userInfo
      localStorage.setItem('token', res.token)
    },
    logout() {
      this.token = ''; this.info = null
      localStorage.removeItem('token')
    },
    async loadProfile() {
      if (this.token && !this.info) this.info = await userApi.profile()
      return this.info
    }
  }
})
