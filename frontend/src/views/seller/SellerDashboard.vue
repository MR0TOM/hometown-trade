<template>
  <div v-loading="loading">
    <div class="hello card">
      <div>
        <h1>{{ greeting }}，{{ user.nickname }}</h1>
        <p>{{ shop?.name || '店铺' }} · {{ shop?.province }}{{ shop?.city }} · 店铺状态：{{ shopStatus }}</p>
      </div>
      <el-button round @click="$router.push('/seller/products')">发布新商品</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <span>累计成交额</span>
        <strong>¥{{ money(stats.totalAmount) }}</strong>
        <small>今日 ¥{{ money(stats.todayAmount) }}</small>
      </div>
      <div class="stat-card">
        <span>累计订单</span>
        <strong>{{ stats.orderCount || 0 }}</strong>
        <small>今日新增 {{ stats.todayOrderCount || 0 }} 单</small>
      </div>
      <div class="stat-card accent">
        <span>待发货</span>
        <strong>{{ stats.pendingShipCount || 0 }}</strong>
        <small>请及时打包发出</small>
      </div>
      <div class="stat-card">
        <span>待回复评价</span>
        <strong>{{ stats.pendingReviewCount || 0 }}</strong>
        <small>回复能提升转化</small>
      </div>
    </div>

    <div class="cols">
      <div class="card">
        <div class="card-head">
          <h3>商品概况</h3>
          <router-link to="/seller/products" class="more">管理商品 →</router-link>
        </div>
        <div class="mini-stats">
          <div><span>商品总数</span><strong>{{ stats.productCount || 0 }}</strong></div>
          <div><span>在售中</span><strong>{{ onlineCount }}</strong></div>
        </div>
        <div class="tips">
          <p>· 商品上架前需平台审核，一般 1 个工作日内完成</p>
          <p>· 订单满 99 元包邮，运费由买家承担，不足部分平台不补</p>
          <p>· 48 小时内未发货的订单买家可申请退款</p>
        </div>
      </div>

      <div class="card">
        <div class="card-head">
          <h3>店铺资料</h3>
        </div>
        <el-form :model="form" label-width="80px" size="default">
          <el-form-item label="店铺名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="省份"><el-input v-model="form.province" /></el-form-item>
          <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
          <el-form-item label="店铺简介">
            <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="120" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="saveShop">保存资料</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import { useUserStore } from '../../stores/user'

const user = useUserStore()
const loading = ref(false)
const saving = ref(false)
const stats = reactive({})
const shop = ref(null)
const products = ref([])
const form = reactive({ name: '', province: '', city: '', address: '', intro: '', logo: '' })

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const shopStatus = computed(() => ({ 0: '待审核', 1: '正常经营', 2: '已禁用' }[shop.value?.status] ?? '—'))
const onlineCount = computed(() => products.value.filter((p) => p.status === 1).length)

function money(v) {
  return Number(v || 0).toFixed(2)
}

onMounted(async () => {
  loading.value = true
  try {
    const [s, shopRes, prodRes] = await Promise.all([
      api.sellerStats(),
      api.sellerShop(),
      api.sellerProducts({ pageNum: 1, pageSize: 100 })
    ])
    Object.assign(stats, s.data)
    shop.value = shopRes.data
    Object.assign(form, shopRes.data)
    products.value = prodRes.data.list || []
  } finally {
    loading.value = false
  }
})

async function saveShop() {
  saving.value = true
  try {
    await api.saveSellerShop({ ...form })
    ElMessage.success('店铺资料已更新')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.hello {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 26px;
  background: linear-gradient(120deg, #eef4ec, #fdf7ee);
  margin-bottom: 18px;
}

.hello h1 {
  margin: 0 0 6px;
  font-size: 22px;
}

.hello p {
  margin: 0;
  color: var(--muted);
  font-size: 13px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-card span {
  font-size: 13px;
  color: var(--muted);
}

.stat-card strong {
  font-size: 28px;
  color: var(--ink);
}

.stat-card small {
  font-size: 12px;
  color: var(--muted);
}

.stat-card.accent strong {
  color: #b3452a;
}

.cols {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.card {
  padding: 20px 24px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.card-head h3 {
  margin: 0;
  font-size: 16px;
}

.more {
  font-size: 13px;
  color: var(--muted);
}

.more:hover {
  color: var(--brand);
}

.mini-stats {
  display: flex;
  gap: 40px;
  margin-bottom: 16px;
}

.mini-stats div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.mini-stats span {
  font-size: 13px;
  color: var(--muted);
}

.mini-stats strong {
  font-size: 24px;
}

.tips p {
  margin: 6px 0;
  font-size: 13px;
  color: #6b6256;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .cols {
    grid-template-columns: 1fr;
  }
}
</style>