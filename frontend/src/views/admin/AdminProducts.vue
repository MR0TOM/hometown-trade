<template>
  <div>
    <div class="toolbar card">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="0">待审核</el-radio-button>
        <el-radio-button label="1">已上架</el-radio-button>
        <el-radio-button label="2">已下架</el-radio-button>
        <el-radio-button label="3">已驳回</el-radio-button>
      </el-radio-group>
      <el-input v-model="keyword" placeholder="商品名称" clearable style="width: 200px" @keyup.enter="reload" />
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="商品" min-width="260">
          <template #default="{ row }">
            <div class="pcell">
              <img :src="row.mainImage || '/images/placeholder.jpg'" />
              <div>
                <p>{{ row.name }}</p>
                <span>{{ row.shopName }} · {{ row.origin }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核意见" min-width="140">
          <template #default="{ row }">
            <span class="muted">{{ row.auditRemark || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="preview(row)">查看</el-button>
            <el-button v-if="row.status === 0" size="small" type="primary" @click="audit(row, 1)">通过</el-button>
            <el-button v-if="row.status === 0" size="small" text type="danger" @click="reject(row)">驳回</el-button>
            <el-button v-if="row.status === 1" size="small" text type="danger" @click="reject(row)">下架</el-button>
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

    <el-drawer v-model="drawer" title="商品详情" size="460px">
      <div v-if="current">
        <img :src="current.mainImage || '/images/placeholder.jpg'" class="big" />
        <h3>{{ current.name }}</h3>
        <p class="sub">{{ current.subtitle }}</p>
        <div class="rows">
          <p><span>所属店铺</span>{{ current.shopName }}</p>
          <p><span>分类</span>{{ current.categoryName }}</p>
          <p><span>价格</span>¥{{ current.price }}</p>
          <p><span>规格</span>{{ current.unit }}</p>
          <p><span>产地</span>{{ current.origin }}</p>
          <p><span>库存</span>{{ current.stock }}</p>
          <p><span>当前状态</span>{{ statusText(current.status) }}</p>
        </div>
        <p class="desc">{{ current.description }}</p>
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
const status = ref('0')
const keyword = ref('')
const drawer = ref(false)
const current = ref(null)

function statusText(s) {
  return { 0: '待审核', 1: '已上架', 2: '已下架', 3: '已驳回' }[s] || '—'
}

function statusType(s) {
  return { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await api.adminProducts({
      pageNum: pageNum.value,
      pageSize: 10,
      status: status.value === '' ? undefined : Number(status.value),
      keyword: keyword.value || undefined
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

function preview(row) {
  current.value = row
  drawer.value = true
}

async function audit(row, next) {
  await ElMessageBox.confirm(`确认通过商品「${row.name}」并上架？`, '审核通过', { type: 'success' })
  await api.auditProduct(row.id, { status: next })
  ElMessage.success('已上架')
  load()
}

async function reject(row) {
  const { value } = await ElMessageBox.prompt(`请填写「${row.name}」的驳回/下架原因`, '审核意见', {
    inputPlaceholder: '如：产地描述与商品图片不符',
    inputValidator: (v) => (v && v.trim().length >= 2) || '请至少填写 2 个字'
  })
  await api.auditProduct(row.id, { status: 3, remark: value })
  ElMessage.success('已驳回')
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

.pcell {
  display: flex;
  gap: 10px;
  align-items: center;
}

.pcell img {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
}

.pcell p {
  margin: 0;
  font-size: 14px;
}

.pcell span {
  font-size: 12px;
  color: var(--muted);
}

.muted {
  color: var(--muted);
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.big {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  border-radius: 12px;
  background: #f1ece2;
}

h3 {
  margin: 14px 0 6px;
}

.sub {
  color: var(--muted);
  font-size: 13px;
  margin: 0 0 14px;
}

.rows p {
  display: flex;
  gap: 14px;
  margin: 6px 0;
  font-size: 13px;
}

.rows span {
  color: var(--muted);
  width: 70px;
}

.desc {
  margin-top: 14px;
  line-height: 1.9;
  font-size: 13px;
  color: #5b5348;
}
</style>