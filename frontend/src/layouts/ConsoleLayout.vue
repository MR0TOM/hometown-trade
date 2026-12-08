<template>
  <div class="console">
    <aside class="sidebar">
      <div class="logo" @click="$router.push('/')">
        <span class="badge">洛</span>
        <div>
          <strong>洛邑风物</strong>
          <small>{{ isAdmin ? '平台管理后台' : '商家工作台' }}</small>
        </div>
      </div>
      <nav>
        <router-link v-for="item in menus" :key="item.path" :to="item.path" class="menu-item">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
      <div class="sidebar-foot">
        <router-link to="/" class="menu-item">
          <el-icon><HomeFilled /></el-icon><span>返回商城</span>
        </router-link>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">{{ currentTitle }}</div>
        <div class="right">
          <el-tag size="small" effect="plain">{{ isAdmin ? 'ADMIN' : 'SELLER' }}</el-tag>
          <el-dropdown @command="onCommand">
            <span class="user">
              <el-avatar :size="30" :src="user.user?.avatar">{{ user.nickname.slice(0, 1) }}</el-avatar>
              {{ user.nickname }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { HomeFilled, ArrowDown, DataLine, Goods, List, ChatDotRound, User, Shop, Tickets, Files } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

const isAdmin = computed(() => user.isAdmin)

const sellerMenus = [
  { path: '/seller/dashboard', label: '经营概览', icon: DataLine },
  { path: '/seller/products', label: '商品管理', icon: Goods },
  { path: '/seller/orders', label: '订单处理', icon: List },
  { path: '/seller/reviews', label: '评价回复', icon: ChatDotRound }
]

const adminMenus = [
  { path: '/admin/dashboard', label: '平台概览', icon: DataLine },
  { path: '/admin/users', label: '用户管理', icon: User },
  { path: '/admin/shops', label: '店铺审核', icon: Shop },
  { path: '/admin/products', label: '商品审核', icon: Goods },
  { path: '/admin/orders', label: '订单管理', icon: Tickets },
  { path: '/admin/categories', label: '分类维护', icon: Files }
]

const menus = computed(() => (isAdmin.value ? adminMenus : sellerMenus))

const currentTitle = computed(() => {
  const all = [...sellerMenus, ...adminMenus]
  return all.find((m) => m.path === route.path)?.label || '工作台'
})

function onCommand(cmd) {
  if (cmd === 'logout') {
    user.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.console {
  display: grid;
  grid-template-columns: 232px 1fr;
  min-height: 100vh;
  background: #f5f2ea;
}

.sidebar {
  background: #22301f;
  color: #e7e2d6;
  display: flex;
  flex-direction: column;
  padding: 22px 14px;
  position: sticky;
  top: 0;
  height: 100vh;
}

.logo {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 0 8px 22px;
  cursor: pointer;
}

.badge {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--brand);
  display: grid;
  place-items: center;
  font-weight: 700;
  color: #fff;
}

.logo div {
  display: flex;
  flex-direction: column;
}

.logo small {
  font-size: 11px;
  opacity: 0.6;
  letter-spacing: 1px;
}

nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 12px;
  border-radius: 10px;
  color: #cfd7c9;
  font-size: 14px;
  transition: all 0.2s ease;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.menu-item.router-link-active {
  background: var(--brand);
  color: #fff;
}

.sidebar-foot {
  margin-top: auto;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 12px;
}

.main {
  min-width: 0;
}

.topbar {
  height: 62px;
  background: #fff;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.crumb {
  font-weight: 600;
  letter-spacing: 1px;
}

.right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  outline: none;
}

.content {
  padding: 24px 28px 40px;
}

@media (max-width: 900px) {
  .console {
    grid-template-columns: 72px 1fr;
  }
  .logo div,
  .menu-item span {
    display: none;
  }
  .menu-item {
    justify-content: center;
  }
}
</style>