import { defineStore } from 'pinia'
import { adminApi } from '../api'

export const useAdminStore = defineStore('admin', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    info: JSON.parse(localStorage.getItem('admin_info') || 'null')
  }),
  actions: {
    async login(data) {
      const res = await adminApi.login(data)
      this.token = res.token
      this.info = res.userInfo
      localStorage.setItem('admin_token', res.token)
      localStorage.setItem('admin_info', JSON.stringify(res.userInfo))
    },
    logout() {
      this.token = ''
      this.info = null
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_info')
    }
  }
})
