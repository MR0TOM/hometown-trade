<template>
  <div v-loading="loading">
    <div class="stat-grid">
      <div class="stat-card">
        <span>累计成交额</span>
        <strong>¥{{ money(stats.totalAmount) }}</strong>
        <small>今日 ¥{{ money(stats.todayAmount) }}</small>
      </div>
      <div class="stat-card">
        <span>注册买家</span>
        <strong>{{ stats.userCount || 0 }}</strong>
        <small>不含商家与管理员</small>
      </div>
      <div class="stat-card">
        <span>入驻店铺</span>
        <strong>{{ stats.shopCount || 0 }}</strong>
        <small>待审核 {{ stats.pendingShopCount || 0 }} 家</small>
      </div>
      <div class="stat-card">
        <span>商品总数</span>
        <strong>{{ stats.productCount || 0 }}</strong>
        <small>待审核 {{ stats.pendingProductCount || 0 }} 件</small>
      </div>
      <div class="stat-card accent">
        <span>订单总数</span>
        <strong>{{ stats.orderCount || 0 }}</strong>
        <small>今日 {{ stats.todayOrderCount || 0 }} 单</small>
      </div>
      <div class="stat-card accent">
        <span>待发货订单</span>
        <strong>{{ stats.pendingShipCount || 0 }}</strong>
        <small>超时未发货需关注</small>
      </div>
    </div>

    <div class="cols">
      <div class="card">
        <h3>待办事项</h3>
        <div class="todo" @click="$router.push('/admin/shops')">
          <div>
            <strong>店铺审核</strong>
            <span>新入驻商家需人工核验资质</span>
          </div>
          <el-badge :value="stats.pendingShopCount || 0" :hidden="!stats.pendingShopCount" type="warning" />
        </div>
        <div class="todo" @click="$router.push('/admin/products')">
          <div>
            <strong>商品审核</strong>
            <span>上架前审核产地、规格与图片</span>
          </div>
          <el-badge :value="stats.pendingProductCount || 0" :hidden="!stats.pendingProductCount" type="warning" />
        </div>
        <div class="todo" @click="$router.push('/admin/orders')">
          <div>
            <strong>待处理订单</strong>
            <span>发货提醒与退款处理</span>
          </div>
          <el-badge :value="stats.pendingShipCount || 0" :hidden="!stats.pendingShipCount" type="danger" />
        </div>
      </div>

      <div class="card">
        <h3>平台运营提示</h3>
        <ul class="notes">
          <li>订单状态机：待付款 → 待发货 → 待收货 → 已完成，退款走 5→6。</li>
          <li>运费规则：订单商品金额满 99 元包邮，否则运费 6 元，由买家承担。</li>
          <li>商品驳回需填写原因，商家可在「商品管理」中看到驳回说明。</li>
          <li>禁用用户会立即失效其登录态（拦截器按 token 校验用户状态）。</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { api } from '../../api'

const loading = ref(false)
const stats = reactive({})

function money(v) {
  return Number(v || 0).toFixed(2)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await api.adminStats()
    Object.assign(stats, res.data)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(158px, 1fr));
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
  font-size: 26px;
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
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
}

.card {
  padding: 20px 24px;
}

.card h3 {
  margin: 0 0 14px;
  font-size: 16px;
}

.todo {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 12px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.todo:hover {
  border-color: var(--brand);
  background: var(--brand-soft);
}

.todo div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.todo strong {
  font-size: 14px;
}

.todo span {
  font-size: 12px;
  color: var(--muted);
}

.notes {
  margin: 0;
  padding-left: 18px;
  color: #5b5348;
  font-size: 13px;
  line-height: 2;
}

@media (max-width: 900px) {
  .cols {
    grid-template-columns: 1fr;
  }
}
</style>