<template>
  <div>
    <div class="toolbar card">
      <div class="left">
        <el-input v-model="keyword" placeholder="用户名 / 昵称" clearable style="width: 200px" @keyup.enter="reload" />
        <el-select v-model="roleCode" placeholder="全部角色" clearable style="width: 140px" @change="reload">
          <el-option label="买家 USER" value="USER" />
          <el-option label="商家 SELLER" value="SELLER" />
          <el-option label="管理员 ADMIN" value="ADMIN" />
        </el-select>
        <el-button :icon="Search" @click="reload">查询</el-button>
      </div>
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="ucell">
              <el-avatar :size="32" :src="row.avatar">{{ (row.nickname || '?').slice(0, 1) }}</el-avatar>
              <div>
                <p>{{ row.nickname }}</p>
                <span>{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="roleType(row.roleCode)" effect="light">{{ roleText(row.roleCode) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '已禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ').slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.roleCode !== 'ADMIN'"
              size="small"
              :type="row.status === 1 ? 'danger' : 'primary'"
              text
              @click="toggle(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <span v-else class="muted">—</span>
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
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const keyword = ref('')
const roleCode = ref('')

function roleText(code) {
  return { USER: '买家', SELLER: '商家', ADMIN: '管理员' }[code] || code
}

function roleType(code) {
  return { USER: '', SELLER: 'success', ADMIN: 'danger' }[code] || ''
}

async function load() {
  loading.value = true
  try {
    const res = await api.adminUsers({
      pageNum: pageNum.value,
      pageSize: 10,
      keyword: keyword.value || undefined,
      roleCode: roleCode.value || undefined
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

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    `确认${next === 1 ? '启用' : '禁用'}用户「${row.nickname}」？`,
    '提示',
    { type: 'warning' }
  )
  await api.adminUserStatus(row.id, next)
  ElMessage.success('操作成功')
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
}

.left {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.table-card {
  padding: 6px 18px 16px;
}

.ucell {
  display: flex;
  gap: 10px;
  align-items: center;
}

.ucell p {
  margin: 0;
  font-size: 14px;
}

.ucell span {
  font-size: 12px;
  color: var(--muted);
}

.muted {
  color: var(--muted);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}
</style>