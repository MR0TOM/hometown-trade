<template>
  <div class="page">
    <h1 class="section-title">我的订单</h1>

    <el-tabs v-model="status" @tab-change="reload">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待付款" name="0" />
      <el-tab-pane label="待发货" name="1" />
      <el-tab-pane label="待收货" name="2" />
      <el-tab-pane label="已完成" name="3" />
      <el-tab-pane label="已取消" name="4" />
    </el-tabs>

    <div v-loading="loading">
      <div v-for="order in orders" :key="order.id" class="card order-card">
        <div class="order-head">
          <span class="shop">{{ order.shopName }}</span>
          <span class="no">订单号：{{ order.orderNo }}</span>
          <span class="time">{{ formatTime(order.createTime) }}</span>
          <el-tag :type="statusType(order.status)" size="small" effect="light">{{ order.statusText }}</el-tag>
        </div>

        <div class="order-body" @click="$router.push(`/orders/${order.id}`)">
          <div v-for="item in order.items" :key="item.id" class="item">
            <img :src="item.productImage || '/images/placeholder.jpg'" />
            <div class="item-info">
              <p>{{ item.productName }}</p>
              <span>¥{{ item.price }} × {{ item.quantity }}</span>
            </div>
            <el-tag v-if="order.status === 3 && !item.reviewed" size="small" type="warning" effect="plain" @click.stop="openReview(item, order)">
              去评价
            </el-tag>
          </div>
        </div>

        <div class="order-foot">
          <span class="amount">
            实付 <strong>¥{{ order.payAmount }}</strong>
            <small>（含运费 ¥{{ order.freight }}）</small>
          </span>
          <div class="actions">
            <el-button text @click="$router.push(`/orders/${order.id}`)">订单详情</el-button>
            <el-button v-if="order.status === 0" text type="primary" @click="pay(order)">立即支付</el-button>
            <el-button v-if="order.status === 0" text @click="cancel(order)">取消订单</el-button>
            <el-button v-if="order.status === 1" text @click="refund(order)">申请退款</el-button>
            <el-button v-if="order.status === 2" type="primary" size="small" round @click="confirm(order)">确认收货</el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && !orders.length" description="这里还没有订单" />
    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="6"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="load"
      />
    </div>

    <el-dialog v-model="reviewDialog" title="发表评价" width="460px">
      <div class="review-product">
        <img :src="reviewTarget?.productImage" />
        <span>{{ reviewTarget?.productName }}</span>
      </div>
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="review.rating" show-text :texts="['很差', '较差', '一般', '满意', '超赞']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="review.content" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="说说口感、包装、物流感受吧" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'

const loading = ref(false)
const orders = ref([])
const status = ref('all')
const pageNum = ref(1)
const total = ref(0)
const reviewDialog = ref(false)
const reviewTarget = ref(null)
const review = reactive({ rating: 5, content: '' })
let currentOrderId = null

function statusType(s) {
  return { 0: 'warning', 1: 'primary', 2: 'primary', 3: 'success', 4: 'info', 5: 'danger', 6: 'info' }[s] || 'info'
}

function formatTime(t) {
  return (t || '').replace('T', ' ').slice(0, 16)
}

async function load() {
  loading.value = true
  try {
    const res = await api.orders({
      pageNum: pageNum.value,
      pageSize: 6,
      status: status.value === 'all' ? undefined : Number(status.value)
    })
    orders.value = res.data.list || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  pageNum.value = 1
  load()
}

onMounted(load)

async function pay(order) {
  await api.payOrder(order.id)
  ElMessage.success('支付成功')
  load()
}

async function cancel(order) {
  await ElMessageBox.confirm('确认取消该订单？', '提示', { type: 'warning' })
  await api.cancelOrder(order.id)
  ElMessage.success('订单已取消')
  load()
}

async function confirm(order) {
  await ElMessageBox.confirm('确认已收到商品？', '提示', { type: 'info' })
  await api.confirmOrder(order.id)
  ElMessage.success('已确认收货，欢迎评价')
  load()
}

async function refund(order) {
  await ElMessageBox.confirm('确认申请退款？商家或平台审核通过后退款到账', '申请退款', { type: 'warning' })
  await api.refundOrder(order.id)
  ElMessage.success('退款申请已提交')
  load()
}

function openReview(item, order) {
  reviewTarget.value = item
  currentOrderId = order.id
  review.rating = 5
  review.content = ''
  reviewDialog.value = true
}

async function submitReview() {
  if (!review.content.trim()) return ElMessage.warning('写点评语吧')
  await api.addReview({
    orderId: currentOrderId,
    productId: reviewTarget.value.productId,
    rating: review.rating,
    content: review.content
  })
  ElMessage.success('评价已发布')
  reviewDialog.value = false
  load()
}
</script>

<style scoped>
.order-card {
  margin-bottom: 16px;
  padding: 0 20px 4px;
}

.order-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px 18px;
  padding: 14px 0;
  border-bottom: 1px solid var(--line);
  font-size: 13px;
  color: var(--muted);
}

.order-head .shop {
  color: var(--ink);
  font-weight: 600;
}

.order-head .el-tag {
  margin-left: auto;
}

.order-body {
  cursor: pointer;
}

.item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px dashed var(--line);
}

.item:last-child {
  border-bottom: none;
}

.item img {
  width: 68px;
  height: 68px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
}

.item-info {
  flex: 1;
}

.item-info p {
  margin: 0 0 6px;
  font-size: 14px;
}

.item-info span {
  color: var(--muted);
  font-size: 12px;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-top: 1px solid var(--line);
}

.amount {
  font-size: 13px;
  color: var(--muted);
}

.amount strong {
  font-size: 20px;
  color: #b3452a;
  margin-left: 4px;
}

.amount small {
  margin-left: 4px;
  font-size: 11px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.review-product img {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
}
</style>