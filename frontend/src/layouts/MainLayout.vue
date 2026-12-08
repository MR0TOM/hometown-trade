<template>
  <div class="shell">
    <header class="topbar">
      <div class="topbar-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">洛</span>
          <span class="brand-text">
            <strong>洛邑风物</strong>
            <small>洛阳特色产品交易平台</small>
          </span>
        </router-link>

        <nav class="nav">
          <router-link to="/" exact-active-class="active">首页</router-link>
          <router-link to="/products" active-class="active">全站好物</router-link>
          <router-link to="/products?sort=sales" active-class="active">热销榜</router-link>
        </nav>

        <div class="search">
          <el-input
            v-model="keyword"
            placeholder="搜索洛阳特产，如 牡丹饼"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch" />
            </template>
          </el-input>
        </div>

        <div class="actions">
          <router-link to="/cart" class="cart-link">
            <el-badge :value="cart.count" :hidden="cart.count === 0" :max="99">
              <el-button text :icon="ShoppingCart">购物车</el-button>
            </el-badge>
          </router-link>

          <template v-if="user.isLogin">
            <el-dropdown @command="onCommand">
              <span class="user-chip">
                <el-avatar :size="28" :src="user.user?.avatar" />
                <span>{{ user.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="user.isSeller" command="seller" divided>商家中心</el-dropdown-item>
                  <el-dropdown-item v-if="user.isAdmin" command="admin" divided>平台后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text @click="router.push('/login')">登录</el-button>
            <el-button type="primary" round @click="router.push('/register')">免费注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="footer-inner">
        <div>
          <strong>洛邑风物</strong>
          <p>把洛阳的好东西，卖到更远的地方。</p>
        </div>
        <div class="footer-links">
          <span>课程设计 · 洛阳特色产品交易平台</span>
          <span>Spring Boot 3 + Vue 3 + MySQL 8</span>
          <span>新乡工程学院 信息工程学院</span>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, ShoppingCart, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'
import { api } from '../api'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const cart = useCartStore()
const keyword = ref(route.query.keyword || '')

onMounted(async () => {
  if (user.isLogin) {
    try {
      await user.refresh()
      await cart.load()
    } catch (e) {
      /* 忽略刷新失败 */
    }
  }
})

function doSearch() {
  router.push({ path: '/products', query: { keyword: keyword.value || undefined } })
}

async function onCommand(command) {
  if (command === 'logout') {
    await api.logout().catch(() => {})
    user.logout()
    router.push('/')
    return
  }
  if (command === 'seller') return router.push('/seller')
  if (command === 'admin') return router.push('/admin')
  router.push(`/${command}`)
}
</script>

<style scoped>
.topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(250, 246, 238, 0.94);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--line);
}

.topbar-inner {
  width: min(1200px, calc(100% - 48px));
  margin: 0 auto;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: linear-gradient(140deg, var(--brand), #4f8b68);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 2px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text strong {
  font-size: 19px;
  letter-spacing: 3px;
}

.brand-text small {
  font-size: 11px;
  color: var(--muted);
  letter-spacing: 0.5px;
}

.nav {
  display: flex;
  gap: 18px;
  font-size: 15px;
}

.nav a {
  padding: 6px 2px;
  border-bottom: 2px solid transparent;
  color: #4a4239;
}

.nav a.active,
.nav a:hover {
  color: var(--brand);
  border-color: var(--brand);
}

.search {
  flex: 1;
  max-width: 320px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #fff;
  font-size: 14px;
}

.main {
  min-height: calc(100vh - 260px);
}

.footer {
  background: #234f3b;
  color: #e8f0ea;
  margin-top: 40px;
}

.footer-inner {
  width: min(1200px, calc(100% - 48px));
  margin: 0 auto;
  padding: 34px 0 40px;
  display: flex;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
}

.footer-inner strong {
  letter-spacing: 3px;
  font-size: 18px;
}

.footer-inner p {
  margin: 8px 0 0;
  color: #bcd2c3;
  font-size: 13px;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
  color: #bcd2c3;
  text-align: right;
}

@media (max-width: 1080px) {
  .nav {
    display: none;
  }
  .topbar-inner {
    gap: 14px;
  }
  .brand-text small {
    display: none;
  }
  .brand-mark {
    flex-shrink: 0;
  }
  .brand-text strong {
    white-space: nowrap;
    font-size: 17px;
  }
  .search {
    min-width: 0;
  }
  .actions :deep(.el-button span) {
    display: none;
  }
}

@media (max-width: 720px) {
  .topbar-inner {
    width: calc(100% - 24px);
    height: 60px;
  }
  .brand-text {
    display: none;
  }
  .footer-inner {
    width: calc(100% - 32px);
    flex-direction: column;
  }
  .footer-links {
    text-align: left;
  }
}
</style>
