import { defineStore } from 'pinia'
import { api, TOKEN, USER } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN) || '',
    user: JSON.parse(localStorage.getItem(USER) || 'null')
  }),
  getters: {
    isLogin: (state) => !!state.token,
    role: (state) => state.user?.roleCode || '',
    nickname: (state) => state.user?.nickname || '游客',
    isSeller: (state) => state.user?.roleCode === 'SELLER',
    isAdmin: (state) => state.user?.roleCode === 'ADMIN'
  },
  actions: {
    setAuth(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem(TOKEN, data.token)
      localStorage.setItem(USER, JSON.stringify(data.user))
    },
    async login(form) {
      const res = await api.login(form)
      this.setAuth(res.data)
      return res
    },
    async register(form) {
      const res = await api.register(form)
      this.setAuth(res.data)
      return res
    },
    async refresh() {
      const res = await api.me()
      this.user = res.data
      localStorage.setItem(USER, JSON.stringify(res.data))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN)
      localStorage.removeItem(USER)
    }
  }
})
