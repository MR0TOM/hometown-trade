<template>
  <div>
    <div class="toolbar card">
      <div>
        <h3>商品分类维护</h3>
        <p class="muted">一级分类下可挂子分类；删除前请确认该分类下没有商品</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openEditor()">新增一级分类</el-button>
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="tree" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="分类名称" min-width="220" />
        <el-table-column label="层级" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.parentId ? 'info' : 'success'" effect="plain">
              {{ row.parentId ? '子分类' : '一级' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.parentId" size="small" text type="primary" @click="openEditor(null, row.id)">加子类</el-button>
            <el-button size="small" text @click="openEditor(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="上级分类">
          <el-select v-model="form.parentId" style="width: 100%">
            <el-option label="无（一级分类）" :value="0" />
            <el-option v-for="c in tree" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类名称"><el-input v-model="form.name" maxlength="20" /></el-form-item>
        <el-form-item label="图标文字"><el-input v-model="form.icon" maxlength="8" placeholder="如：茶 / 果" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" :max="999" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { api } from '../../api'
import request from '../../api'

const loading = ref(false)
const dialog = ref(false)
const tree = ref([])
const form = reactive({ id: null, parentId: 0, name: '', icon: '', sort: 0, status: 1 })

async function load() {
  loading.value = true
  try {
    const res = await api.adminCategories()
    const flat = res.data || []
    tree.value = buildTree(flat)
  } finally {
    loading.value = false
  }
}

function buildTree(flat) {
  const roots = flat.filter((c) => !c.parentId).map((c) => ({ ...c, children: [] }))
  for (const child of flat.filter((c) => c.parentId)) {
    const parent = roots.find((r) => r.id === child.parentId)
    if (parent) parent.children.push({ ...child })
  }
  for (const r of roots) if (!r.children.length) delete r.children
  return roots
}

onMounted(load)

function openEditor(row, parentId) {
  Object.assign(form, { id: null, parentId: parentId || 0, name: '', icon: '', sort: 0, status: 1 })
  if (row) Object.assign(form, row)
  dialog.value = true
}

async function submit() {
  if (!form.name.trim()) return ElMessage.warning('请填写分类名称')
  if (form.id) {
    await request.put(`/api/categories/${form.id}`, { ...form })
  } else {
    await api.saveCategory({ ...form })
  }
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除分类「${row.name}」？`, '提示', { type: 'warning' })
  await api.deleteCategory(row.id)
  ElMessage.success('已删除')
  load()
}
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 22px;
  margin-bottom: 16px;
}

.toolbar h3 {
  margin: 0 0 4px;
  font-size: 16px;
}

.muted {
  margin: 0;
  font-size: 12px;
  color: var(--muted);
}

.table-card {
  padding: 6px 18px 18px;
}
</style>