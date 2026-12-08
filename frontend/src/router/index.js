import { createRouter, createWebHashHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/HomeView.vue') },
      { path: 'products', name: 'products', component: () => import('../views/ProductListView.vue') },
      { path: 'products/:id', name: 'product-detail', component: () => import('../views/ProductDetailView.vue') },
      { path: 'shops/:id', name: 'shop-detail', component: () => import('../views/ShopDetailView.vue') },
      { path: 'cart', name: 'cart', component: () => import('../views/CartView.vue'), meta: { auth: true } },
      { path: 'checkout', name: 'checkout', component: () => import('../views/CheckoutView.vue'), meta: { auth: true } },
      { path: 'orders', name: 'orders', component: () => import('../views/OrderListView.vue'), meta: { auth: true } },
      { path: 'orders/:id', name: 'order-detail', component: () => import('../views/OrderDetailView.vue'), meta: { auth: true } },
      { path: 'favorites', name: 'favorites', component: () => import('../views/FavoriteView.vue'), meta: { auth: true } },
      { path: 'profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { auth: true } }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue') },
  {
    path: '/seller',
    component: () => import('../layouts/ConsoleLayout.vue'),
    meta: { auth: true, role: 'SELLER' },
    children: [
      { path: '', redirect: '/seller/dashboard' },
      { path: 'dashboard', name: 'seller-dashboard', component: () => import('../views/seller/SellerDashboard.vue') },
      { path: 'products', name: 'seller-products', component: () => import('../views/seller/SellerProducts.vue') },
      { path: 'orders', name: 'seller-orders', component: () => import('../views/seller/SellerOrders.vue') },
      { path: 'reviews', name: 'seller-reviews', component: () => import('../views/seller/SellerReviews.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/ConsoleLayout.vue'),
    meta: { auth: true, role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('../views/admin/AdminDashboard.vue') },
      { path: 'users', name: 'admin-users', component: () => import('../views/admin/AdminUsers.vue') },
      { path: 'shops', name: 'admin-shops', component: () => import('../views/admin/AdminShops.vue') },
      { path: 'products', name: 'admin-products', component: () => import('../views/admin/AdminProducts.vue') },
      { path: 'orders', name: 'admin-orders', component: () => import('../views/admin/AdminOrders.vue') },
      { path: 'categories', name: 'admin-categories', component: () => import('../views/admin/AdminCategories.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue') }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const user = useUserStore()
  const needAuth = to.matched.some((record) => record.meta.auth)
  if (needAuth && !user.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const requiredRole = to.matched.map((record) => record.meta.role).find(Boolean)
  if (requiredRole && user.role !== requiredRole) {
    ElMessage.warning('当前账号没有访问该工作台的权限')
    return { path: '/' }
  }
  return true
})

export default router
