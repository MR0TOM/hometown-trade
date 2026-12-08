<template>
  <div>
    <div class="toolbar card">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="0">待付款</el-radio-button>
        <el-radio-button label="1">待发货</el-radio-button>
        <el-radio-button label="2">待收货</el-radio-button>
        <el-radio-button label="3">已完成</el-radio-button>
        <el-radio-button label="5">退款中</el-radio-button>
      </el-radio-group>
      <el-input v-model="orderNo" placeholder="订单号" clearable style="width: 220px" @keyup.enter="reload" />
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="190" />
        <el-table-column prop="shopName" label="店铺" width="150" show-overflow-tooltip />
        <el-table-column label="买家" width="140">
          <template #default="{ row }">
            <p class="receiver">{{ row.receiverName }}</p>
            <span class="muted">{{ row.receiverPhone }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="110">
          <template #default="{ row }">¥{{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="160">
          <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ').slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="detail(row)">详情</el-button>
            <el-button v-if="row.status === 5" size="small" type="danger" @click="refund(row)">同意退款</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNum"
          :page-size="10"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>

    <el-drawer v-model="drawer" title="订单详情" size="480px">
      <div v-if="current">
        <div class="d-row"><span>订单号</span><strong>{{ current.orderNo }}</strong></div>
        <div class="d-row"><span>店铺</span><span>{{ current.shopName }}</span></div>
        <div class="d-row"><span>状态</span><el-tag size="small">{{ current.statusText }}</el-tag></div>
        <div class="d-row"><span>收货人</span><span>{{ current.receiverName }} {{ current.receiverPhone }}</span></div>
        <div class="d-row"><span>地址</span><span>{{ current.receiverAddress }}</span></div>
        <el-divider />
        <div v-for="item in current.items" :key="item.id" class="d-item">
          <img :src="item.productImage || '/images/placeholder.jpg'" />
          <div>
            <p>{{ item.productName }}</p>
            <span>¥{{ item.price }} × {{ item.quantity }}</span>
          </div>
          <strong>¥{{ item.subtotal }}</strong>
        </div>
        <el-divider />
        <div class="d-row"><span>商品总额</span><span>¥{{ current.totalAmount }}</span></div>
        <div class="d-row"><span>运费</span><span>¥{{ current.freight }}</span></div>
        <div class="d-row total"><span>实付</span><strong>¥{{ current.payAmount }}</strong></div>
        <el-button v-if="current.status === 5" type="danger" style="width: 100%; margin-top: 18px" @click="refund(current)">
          同意退款并关闭订单
        </el-button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const status = ref('')
const orderNo = ref('')
const drawer = ref(false)
const current = ref(null)

function statusType(s) {
  return { 0: 'warning', 1: 'primary', 2: 'primary', 3: 'success', 4: 'info', 5: 'danger', 6: 'info' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await api.adminOrders({
      pageNum: pageNum.value,
      pageSize: 10,
      status: status.value === '' ? undefined : Number(status.value),
      orderNo: orderNo.value || undefined
    })
    list.value = res.data.list || []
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

async function detail(row) {
  const found = list.value.find((o) => o.id === row.id)
  if (found && found.items) {
    current.value = found
  } else {
    current.value = row
  }
  drawer.value = true
}

async function refund(row) {
  await ElMessageBox.confirm(`确认同意订单 ${row.orderNo} 的退款？金额 ¥${row.payAmount}`, '退款确认', { type: 'warning' })
  await api.adminRefund(row.id)
  ElMessage.success('退款完成')
  drawer.value = false
  load()
}
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  margin-bottom: 16px;
  gap: 12px;
  flex-wrap: wrap;
}

.table-card {
  padding: 6px 18px 16px;
}

.receiver {
  margin: 0;
  font-size: 13px;
}

.muted {
  font-size: 12px;
  color: var(--muted);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.d-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 8px 0;
  font-size: 13px;
}

.d-row span:first-child {
  color: var(--muted);
  flex-shrink: 0;
}

.d-row.total strong {
  font-size: 20px;
  color: #b3452a;
}

.d-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.d-item img {
  width: 54px;
  height: 54px;
  border-radius: 8px;
  object-fit: cover;
}

.d-item div {
  flex: 1;
}

.d-item p {
  margin: 0 0 4px;
  font-size: 14px;
}

.d-item span {
  font-size: 12px;
  color: var(--muted);
}
</style>