<template>
  <div v-if="order" class="page">
    <el-breadcrumb separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/orders' }">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>{{ order.orderNo }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="card status-card">
      <div>
        <h1>{{ order.statusText }}</h1>
        <p class="muted">订单号 {{ order.orderNo }} · 下单时间 {{ formatTime(order.createTime) }}</p>
      </div>
      <div class="status-actions">
        <el-button v-if="order.status === 0" type="primary" round @click="pay">立即支付</el-button>
        <el-button v-if="order.status === 0" round @click="cancel">取消订单</el-button>
        <el-button v-if="order.status === 1" round @click="refund">申请退款</el-button>
        <el-button v-if="order.status === 2" type="primary" round @click="confirm">确认收货</el-button>
      </div>
    </div>

    <div class="grid">
      <div class="card">
        <h2>收货信息</h2>
        <p class="line"><span>收货人</span>{{ order.receiverName }} {{ order.receiverPhone }}</p>
        <p class="line"><span>地址</span>{{ order.receiverAddress }}</p>
        <p class="line"><span>备注</span>{{ order.remark || '无' }}</p>
      </div>
      <div class="card">
        <h2>商家与物流</h2>
        <p class="line"><span>店铺</span>{{ order.shopName }}</p>
        <p class="line"><span>发货时间</span>{{ formatTime(order.shipTime) || '待发货' }}</p>
        <p class="line"><span>完成时间</span>{{ formatTime(order.finishTime) || '—' }}</p>
      </div>
    </div>

    <div class="card">
      <h2>商品明细</h2>
      <div v-for="item in order.items" :key="item.id" class="line-row">
        <img :src="item.productImage || '/images/placeholder.jpg'" @click="$router.push(`/products/${item.productId}`)" />
        <div class="info">
          <p @click="$router.push(`/products/${item.productId}`)">{{ item.productName }}</p>
          <span>¥{{ item.price }} × {{ item.quantity }}</span>
        </div>
        <span class="sub">¥{{ item.subtotal }}</span>
        <el-tag v-if="order.status === 3 && !item.reviewed" size="small" type="warning" effect="plain" @click="openReview(item)">
          评价
        </el-tag>
      </div>
      <div class="amount-box">
        <p><span>商品总额</span><span>¥{{ order.totalAmount }}</span></p>
        <p><span>运费</span><span>¥{{ order.freight }}</span></p>
        <p class="final"><span>实付款</span><strong>¥{{ order.payAmount }}</strong></p>
      </div>
    </div>

    <el-dialog v-model="reviewDialog" title="发表评价" width="460px">
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="review.rating" show-text :texts="['很差', '较差', '一般', '满意', '超赞']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="review.content" type="textarea" :rows="4" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'

const route = useRoute()
const order = ref(null)
const reviewDialog = ref(false)
const reviewTarget = ref(null)
const review = reactive({ rating: 5, content: '' })

function formatTime(t) {
  return t ? t.replace('T', ' ').slice(0, 19) : ''
}

async function load() {
  const res = await api.order(route.params.id)
  order.value = res.data
}

onMounted(load)

async function pay() {
  await api.payOrder(order.value.id)
  ElMessage.success('支付成功')
  load()
}

async function cancel() {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await api.cancelOrder(order.value.id)
  ElMessage.success('订单已取消')
  load()
}

async function confirm() {
  await ElMessageBox.confirm('确认已收到商品？', '提示', { type: 'info' })
  await api.confirmOrder(order.value.id)
  ElMessage.success('已确认收货')
  load()
}

async function refund() {
  await ElMessageBox.confirm('确认申请退款？', '申请退款', { type: 'warning' })
  await api.refundOrder(order.value.id)
  ElMessage.success('退款申请已提交')
  load()
}

function openReview(item) {
  reviewTarget.value = item
  review.rating = 5
  review.content = ''
  reviewDialog.value = true
}

async function submitReview() {
  if (!review.content.trim()) return ElMessage.warning('写点评语吧')
  await api.addReview({
    orderId: order.value.id,
    productId: reviewTarget.value.productId,
    rating: review.rating,
    content: review.content
  })
  ElMessage.success('评价成功')
  reviewDialog.value = false
  load()
}
</script>

<style scoped>
.crumb {
  margin-bottom: 14px;
}

.status-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 22px 26px;
  background: linear-gradient(120deg, #eef4ec, #fdf7ee);
}

.status-card h1 {
  margin: 0 0 6px;
  font-size: 22px;
  color: var(--brand-dark);
}

.muted {
  margin: 0;
  color: var(--muted);
  font-size: 13px;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin: 16px 0;
}

.card {
  padding: 18px 22px;
}

.card h2 {
  margin: 0 0 14px;
  font-size: 16px;
}

.line {
  margin: 6px 0;
  font-size: 14px;
  color: #4c453c;
}

.line span {
  display: inline-block;
  width: 80px;
  color: var(--muted);
}

.line-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px dashed var(--line);
}

.line-row img {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
  cursor: pointer;
}

.info {
  flex: 1;
}

.info p {
  margin: 0 0 6px;
  cursor: pointer;
}

.info p:hover {
  color: var(--brand);
}

.info span {
  font-size: 12px;
  color: var(--muted);
}

.sub {
  font-weight: 600;
}

.amount-box {
  margin-top: 14px;
  margin-left: auto;
  width: 260px;
}

.amount-box p {
  display: flex;
  justify-content: space-between;
  margin: 6px 0;
  font-size: 13px;
  color: var(--muted);
}

.amount-box .final {
  border-top: 1px solid var(--line);
  padding-top: 10px;
  align-items: baseline;
  color: var(--ink);
}

.amount-box .final strong {
  font-size: 22px;
  color: #b3452a;
}

@media (max-width: 800px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>