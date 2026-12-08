<template>
  <div>
    <div class="toolbar card">
      <div class="left">
        <el-radio-group v-model="status" @change="reload">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="0">待审核</el-radio-button>
          <el-radio-button label="1">正常</el-radio-button>
          <el-radio-button label="2">已禁用</el-radio-button>
        </el-radio-group>
      </div>
      <el-input v-model="keyword" placeholder="店铺名称" clearable style="width: 200px" @keyup.enter="reload" />
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="店铺" min-width="220">
          <template #default="{ row }">
            <div class="scell">
              <img :src="row.logo || '/images/shop-default.jpg'" />
              <div>
                <p>{{ row.name }}</p>
                <span>{{ row.province }}{{ row.city }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column label="评分" width="90">
          <template #default="{ row }">{{ row.rating }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="shopType(row.status)">{{ shopText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开店时间" width="150">
          <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ').slice(0, 10) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="audit(row, 1)">通过</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" text @click="audit(row, 2)">驳回</el-button>
            <el-button v-if="row.status === 1" size="small" text type="danger" @click="audit(row, 2)">禁用</el-button>
            <el-button v-if="row.status === 2" size="small" text type="primary" @click="audit(row, 1)">恢复</el-button>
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

function shopText(s) {
  return { 0: '待审核', 1: '正常经营', 2: '已禁用' }[s] || '—'
}

function shopType(s) {
  return { 0: 'warning', 1: 'success', 2: 'info' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await api.adminShops({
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

async function audit(row, next) {
  let remark = ''
  const label = next === 1 ? '通过' : '驳回/禁用'
  if (next !== 1) {
    const { value } = await ElMessageBox.prompt(`请填写${label}店铺「${row.name}」的原因`, '审核意见', {
      inputPlaceholder: '如：营业执照信息不清晰',
      inputValidator: (v) => (v && v.trim().length >= 2) || '请至少填写 2 个字'
    })
    remark = value
  } else {
    await ElMessageBox.confirm(`确认通过店铺「${row.name}」的入驻审核？`, '提示', { type: 'success' })
  }
  await api.auditShop(row.id, { status: next, remark })
  ElMessage.success('审核完成')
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

.scell {
  display: flex;
  gap: 10px;
  align-items: center;
}

.scell img {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
}

.scell p {
  margin: 0;
  font-size: 14px;
}

.scell span {
  font-size: 12px;
  color: var(--muted);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}
</style>