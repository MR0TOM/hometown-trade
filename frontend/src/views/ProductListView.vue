<template>
  <div class="page">
    <div class="filter-bar card">
      <div class="filter-row">
        <span class="label">分类</span>
        <div class="chips">
          <span :class="['chip', !query.categoryId ? 'active' : '']" @click="selectCategory(null)">全部</span>
          <span
            v-for="cat in categories"
            :key="cat.id"
            :class="['chip', query.categoryId === cat.id ? 'active' : '']"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </span>
        </div>
      </div>
      <div class="filter-row">
        <span class="label">价格</span>
        <el-input-number v-model="minPrice" :min="0" :controls="false" placeholder="最低价" size="small" />
        <span class="dash">—</span>
        <el-input-number v-model="maxPrice" :min="0" :controls="false" placeholder="最高价" size="small" />
        <el-button size="small" @click="applyPrice">确定</el-button>
        <span class="label" style="margin-left: 24px">排序</span>
        <el-select v-model="query.sort" size="small" style="width: 130px" @change="load">
          <el-option label="综合推荐" value="default" />
          <el-option label="销量优先" value="sales" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
          <el-option label="最新上架" value="newest" />
        </el-select>
        <el-tag v-if="query.keyword" closable @close="clearKeyword">关键词：{{ query.keyword }}</el-tag>
      </div>
    </div>

    <div v-loading="loading" class="list-wrap">
      <div v-if="products.length" class="grid-products">
        <ProductCard v-for="item in products" :key="item.id" :product="item" />
      </div>
      <el-empty v-else-if="!loading" description="换个关键词试试，或看看热销榜" />
    </div>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        :page-size="query.pageSize"
        :total="total"
        layout="prev, pager, next, total"
        background
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ProductCard from '../components/ProductCard.vue'
import { api } from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const categories = ref([])
const products = ref([])
const total = ref(0)
const minPrice = ref(undefined)
const maxPrice = ref(undefined)

const query = reactive({
  pageNum: 1,
  pageSize: 12,
  keyword: route.query.keyword || '',
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  sort: route.query.sort || 'default'
})

onMounted(async () => {
  const res = await api.categories()
  categories.value = res.data || []
  await load()
})

watch(
  () => route.query,
  (val) => {
    query.keyword = val.keyword || ''
    query.categoryId = val.categoryId ? Number(val.categoryId) : null
    query.sort = val.sort || 'default'
    query.pageNum = 1
    load()
  }
)

async function load() {
  loading.value = true
  try {
    const res = await api.products({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      sort: query.sort,
      minPrice: minPrice.value ?? undefined,
      maxPrice: maxPrice.value ?? undefined
    })
    products.value = res.data.list || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function selectCategory(id) {
  router.push({ path: '/products', query: { ...route.query, categoryId: id || undefined } })
}

function applyPrice() {
  query.pageNum = 1
  load()
}

function clearKeyword() {
  router.push({ path: '/products', query: { categoryId: route.query.categoryId } })
}
</script>

<style scoped>
.filter-bar {
  padding: 18px 20px;
  margin-bottom: 22px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.label {
  font-size: 13px;
  color: var(--muted);
  min-width: 34px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chip {
  padding: 5px 14px;
  border-radius: 999px;
  background: #f6f1e8;
  font-size: 13px;
  cursor: pointer;
  border: 1px solid transparent;
}

.chip:hover {
  color: var(--brand);
}

.chip.active {
  background: var(--brand);
  color: #fff;
}

.dash {
  color: #bbb2a5;
}

.list-wrap {
  min-height: 320px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>