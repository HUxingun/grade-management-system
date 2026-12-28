import { defineStore } from 'pinia'
import { authApi } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('gms_token') || '',
    user: JSON.parse(localStorage.getItem('gms_user') || 'null')
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    role: (state) => state.user?.role || '',
    displayName: (state) => state.user?.realName || state.user?.username || ''
  },
  actions: {
    async login(form) {
      const result = await authApi.login(form)
      const data = result.data
      this.token = data.token
      this.user = {
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role,
        refId: data.refId
      }
      localStorage.setItem('gms_token', this.token)
      localStorage.setItem('gms_user', JSON.stringify(this.user))
      return data
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('gms_token')
      localStorage.removeItem('gms_user')
    }
  }
})
