<template>
  <div>
    <div class="toolbar card">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="1">待发货</el-radio-button>
        <el-radio-button label="2">待收货</el-radio-button>
        <el-radio-button label="3">已完成</el-radio-button>
        <el-radio-button label="5">退款中</el-radio-button>
      </el-radio-group>
      <el-input v-model="orderNo" placeholder="按订单号搜索" clearable style="width: 220px" @keyup.enter="reload" />
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="190" />
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="goods">
              <img :src="row.items?.[0]?.productImage || '/images/placeholder.jpg'" />
              <div>
                <p>{{ row.items?.[0]?.productName }}</p>
                <span v-if="row.items?.length > 1">等 {{ row.items.length }} 件商品</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="{ row }">¥{{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column label="收货人" width="150">
          <template #default="{ row }">
            <p class="receiver">{{ row.receiverName }}</p>
            <span class="muted">{{ row.receiverPhone }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="160">
          <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ').slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="detail(row)">详情</el-button>
            <el-button v-if="row.status === 1" size="small" type="primary" @click="ship(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNum"
          :page-size="8"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>

    <el-drawer v-model="drawer" title="订单详情" size="480px">
      <div v-if="current" class="drawer-body">
        <div class="d-row"><span>订单号</span><strong>{{ current.orderNo }}</strong></div>
        <div class="d-row"><span>状态</span><el-tag size="small">{{ current.statusText }}</el-tag></div>
        <div class="d-row"><span>收货人</span><span>{{ current.receiverName }} {{ current.receiverPhone }}</span></div>
        <div class="d-row"><span>地址</span><span>{{ current.receiverAddress }}</span></div>
        <div class="d-row"><span>备注</span><span>{{ current.remark || '无' }}</span></div>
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
        <div class="d-row total"><span>实收</span><strong>¥{{ current.payAmount }}</strong></div>
        <el-button v-if="current.status === 1" type="primary" style="width: 100%; margin-top: 18px" @click="ship(current)">
          确认发货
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
    const res = await api.sellerOrders({
      pageNum: pageNum.value,
      pageSize: 8,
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
  const res = await api.sellerOrder(row.id)
  current.value = res.data
  drawer.value = true
}

async function ship(row) {
  await ElMessageBox.confirm(`确认订单 ${row.orderNo} 已打包发出？`, '确认发货', { type: 'info' })
  await api.shipOrder(row.id)
  ElMessage.success('已发货，等待买家确认收货')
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
  gap: 14px;
  flex-wrap: wrap;
}

.table-card {
  padding: 6px 18px 16px;
}

.goods {
  display: flex;
  gap: 10px;
  align-items: center;
}

.goods img {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
}

.goods p {
  margin: 0;
  font-size: 14px;
}

.goods span {
  font-size: 12px;
  color: var(--muted);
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

.drawer-body {
  padding: 0 6px;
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