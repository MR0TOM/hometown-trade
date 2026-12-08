<template>
  <div>
    <div class="toolbar card">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="1">在售</el-radio-button>
        <el-radio-button label="0">待审核</el-radio-button>
        <el-radio-button label="2">已下架</el-radio-button>
        <el-radio-button label="3">已驳回</el-radio-button>
      </el-radio-group>
      <div class="right">
        <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width: 200px" @keyup.enter="reload" />
        <el-button type="primary" :icon="Plus" @click="openEditor()">发布商品</el-button>
      </div>
    </div>

    <div class="card table-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="商品" min-width="260">
          <template #default="{ row }">
            <div class="pcell">
              <img :src="row.mainImage || '/images/placeholder.jpg'" />
              <div>
                <p>{{ row.name }}</p>
                <span>{{ row.subtitle }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column label="价格" width="110">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="light">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openEditor(row)">编辑</el-button>
            <el-button v-if="row.status === 1" size="small" text @click="changeStatus(row, 2)">下架</el-button>
            <el-button v-else-if="row.status !== 0" size="small" text @click="changeStatus(row, 1)">上架</el-button>
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑商品' : '发布商品'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="商品名称" prop="name"><el-input v-model="form.name" maxlength="60" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" maxlength="80" placeholder="一句话卖点" /></el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in flatCategories" :key="c.id" :label="c.label" :value="c.id" />
          </el-select>
        </el-form-item>
        <div class="row3">
          <el-form-item label="售价" prop="price"><el-input-number v-model="form.price" :min="0.01" :precision="2" :controls="false" /></el-form-item>
          <el-form-item label="原价"><el-input-number v-model="form.originalPrice" :min="0" :precision="2" :controls="false" /></el-form-item>
          <el-form-item label="库存" prop="stock"><el-input-number v-model="form.stock" :min="0" :controls="false" /></el-form-item>
        </div>
        <div class="row3">
          <el-form-item label="规格单位" prop="unit"><el-input v-model="form.unit" placeholder="500g / 盒" /></el-form-item>
          <el-form-item label="产地" prop="origin"><el-input v-model="form.origin" placeholder="河南·洛阳" /></el-form-item>
        </div>
        <el-form-item label="主图地址">
          <el-input v-model="form.mainImage" placeholder="/images/xxx.jpg 或 http 图片地址" />
        </el-form-item>
        <el-form-item label="详情图片">
          <div class="img-urls">
            <div v-for="(img, i) in form.images" :key="i" class="img-url">
              <el-input v-model="form.images[i]" size="small" />
              <el-button text type="danger" :icon="Delete" @click="form.images.splice(i, 1)" />
            </div>
            <el-button size="small" :icon="Plus" @click="form.images.push('')">添加图片地址</el-button>
          </div>
        </el-form-item>
        <el-form-item label="商品详情">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存并提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { api } from '../../api'

const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const formRef = ref()
const list = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const status = ref('')
const keyword = ref('')

const emptyForm = () => ({
  id: null,
  categoryId: null,
  name: '',
  subtitle: '',
  mainImage: '',
  price: 9.9,
  originalPrice: 0,
  stock: 100,
  unit: '500g',
  origin: '',
  description: '',
  images: []
})

const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入规格单位', trigger: 'blur' }],
  origin: [{ required: true, message: '请输入产地', trigger: 'blur' }]
}

const flatCategories = computed(() => {
  const out = []
  for (const c of categories.value) {
    out.push({ id: c.id, label: c.name })
    for (const child of c.children || []) out.push({ id: child.id, label: `　${child.name}` })
  }
  return out
})

function statusText(s) {
  return { 0: '待审核', 1: '在售', 2: '已下架', 3: '已驳回' }[s] || '—'
}

function statusType(s) {
  return { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await api.sellerProducts({
      pageNum: pageNum.value,
      pageSize: 8,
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

onMounted(async () => {
  const res = await api.categories()
  categories.value = res.data || []
  load()
})

function openEditor(row) {
  Object.assign(form, emptyForm())
  if (row) {
    Object.assign(form, { ...row, images: row.images ? [...row.images] : [] })
  }
  dialog.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await api.saveProduct({ ...form, images: form.images.filter(Boolean) })
    ElMessage.success('已保存，等待平台审核')
    dialog.value = false
    reload()
  } finally {
    saving.value = false
  }
}

async function changeStatus(row, s) {
  await api.updateProductStatus(row.id, s)
  ElMessage.success(s === 1 ? '已提交上架' : '已下架')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除「${row.name}」？删除后不可恢复`, '提示', { type: 'warning' })
  await api.deleteProduct(row.id)
  ElMessage.success('已删除')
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
  gap: 16px;
  flex-wrap: wrap;
}

.toolbar .right {
  display: flex;
  gap: 10px;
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

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.row3 {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.img-urls {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.img-url {
  display: flex;
  gap: 8px;
  align-items: center;
}
</style>