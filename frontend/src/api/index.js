import axios from 'axios'
import { ElMessage } from 'element-plus'

const TOKEN_KEY = 'ht_token'
const USER_KEY = 'ht_user'

const request = axios.create({ baseURL: '', timeout: 20000 })

request.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body
    }
    if (body && body.code === 401) {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      ElMessage.warning('登录已过期，请重新登录')
      if (!location.hash.includes('/login')) {
        location.hash = `#/login?redirect=${encodeURIComponent(location.hash.replace('#', ''))}`
      }
    } else {
      ElMessage.error(body?.message || '请求失败')
    }
    return Promise.reject(body)
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请检查后端是否已启动')
    return Promise.reject(error)
  }
)

export const api = {
  captcha: () => request.get('/api/auth/captcha'),
  login: (data) => request.post('/api/auth/login', data),
  register: (data) => request.post('/api/auth/register', data),
  me: () => request.get('/api/auth/me'),
  logout: () => request.post('/api/auth/logout'),

  home: () => request.get('/api/home'),
  products: (params) => request.get('/api/products', { params }),
  product: (id) => request.get(`/api/products/${id}`),
  hotProducts: (limit = 8) => request.get('/api/products/hot', { params: { limit } }),
  productReviews: (id, params) => request.get(`/api/products/${id}/reviews`, { params }),

  shops: (params) => request.get('/api/shops', { params }),
  shop: (id) => request.get(`/api/shops/${id}`),
  shopProducts: (id, params) => request.get(`/api/shops/${id}/products`, { params }),
  categories: () => request.get('/api/categories'),

  cart: () => request.get('/api/cart'),
  addCart: (data) => request.post('/api/cart', data),
  updateCart: (id, params) => request.put(`/api/cart/${id}`, null, { params }),
  removeCart: (id) => request.delete(`/api/cart/${id}`),
  clearCart: () => request.delete('/api/cart'),

  addresses: () => request.get('/api/addresses'),
  addAddress: (data) => request.post('/api/addresses', data),
  updateAddress: (id, data) => request.put(`/api/addresses/${id}`, data),
  removeAddress: (id) => request.delete(`/api/addresses/${id}`),
  setDefaultAddress: (id) => request.put(`/api/addresses/${id}/default`),

  createOrder: (data) => request.post('/api/orders', data),
  orders: (params) => request.get('/api/orders', { params }),
  order: (id) => request.get(`/api/orders/${id}`),
  payOrder: (id) => request.post(`/api/orders/${id}/pay`),
  cancelOrder: (id) => request.post(`/api/orders/${id}/cancel`),
  confirmOrder: (id) => request.post(`/api/orders/${id}/confirm`),
  refundOrder: (id) => request.post(`/api/orders/${id}/refund`),

  addReview: (data) => request.post('/api/reviews', data),

  favorites: () => request.get('/api/favorites'),
  addFavorite: (productId) => request.post(`/api/favorites/${productId}`),
  removeFavorite: (productId) => request.delete(`/api/favorites/${productId}`),

  profile: () => request.get('/api/user/profile'),
  updateProfile: (data) => request.put('/api/user/profile', data),
  changePassword: (data) => request.put('/api/user/password', data),

  sellerShop: () => request.get('/api/seller/shop'),
  saveSellerShop: (data) => request.put('/api/seller/shop', data),
  sellerStats: () => request.get('/api/seller/stats'),
  sellerProducts: (params) => request.get('/api/seller/products', { params }),
  saveProduct: (data) => request.post('/api/seller/products', data),
  updateProductStatus: (id, status) => request.put(`/api/seller/products/${id}/status`, null, { params: { status } }),
  deleteProduct: (id) => request.delete(`/api/seller/products/${id}`),
  sellerOrders: (params) => request.get('/api/seller/orders', { params }),
  sellerOrder: (id) => request.get(`/api/seller/orders/${id}`),
  shipOrder: (id) => request.post(`/api/seller/orders/${id}/ship`),
  sellerReviews: (params) => request.get('/api/seller/reviews', { params }),
  replyReview: (id, reply) => request.put(`/api/seller/reviews/${id}/reply`, { reply }),

  adminStats: () => request.get('/api/admin/stats'),
  adminUsers: (params) => request.get('/api/admin/users', { params }),
  adminUserStatus: (id, status) => request.put(`/api/admin/users/${id}/status`, null, { params: { status } }),
  adminShops: (params) => request.get('/api/admin/shops', { params }),
  auditShop: (id, data) => request.put(`/api/admin/shops/${id}/audit`, data),
  adminProducts: (params) => request.get('/api/admin/products', { params }),
  auditProduct: (id, data) => request.put(`/api/admin/products/${id}/audit`, data),
  adminOrders: (params) => request.get('/api/admin/orders', { params }),
  adminRefund: (id) => request.put(`/api/admin/orders/${id}/refund`),
  adminCategories: () => request.get('/api/categories/all'),
  saveCategory: (data) => request.post('/api/categories', data),
  deleteCategory: (id) => request.delete(`/api/categories/${id}`)
}

export const TOKEN = TOKEN_KEY
export const USER = USER_KEY
export default request