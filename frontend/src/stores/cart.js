import { defineStore } from 'pinia'
import { api } from '../api'

export const useCartStore = defineStore('cart', {
  state: () => ({ items: [] }),
  getters: {
    count: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    checkedItems: (state) => state.items.filter((item) => item.checked === 1 && item.productStatus === 1),
    checkedAmount() {
      return this.checkedItems.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
    }
  },
  actions: {
    async load() {
      const res = await api.cart()
      this.items = res.data || []
    },
    async add(productId, quantity = 1) {
      await api.addCart({ productId, quantity })
      await this.load()
    },
    async update(id, payload) {
      await api.updateCart(id, payload)
      await this.load()
    },
    async remove(id) {
      await api.removeCart(id)
      await this.load()
    }
  }
})
