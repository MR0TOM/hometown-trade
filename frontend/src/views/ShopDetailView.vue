<template>
  <div v-if="shop" class="page">
    <div class="shop-header card">
      <img class="logo" :src="shop.logo || '/images/shop-default.jpg'" :alt="shop.name" />
      <div class="shop-main">
        <h1>{{ shop.name }}</h1>
        <p class="desc">{{ shop.intro }}</p>
        <div class="meta">
          <span>{{ shop.province }} · {{ shop.city }}</span>
          <span>开店时间：{{ (shop.createTime || '').slice(0, 10) }}</span>
          <span>在售商品：{{ total }}</span>
        </div>
      </div>
      <div class="rating">
        <el-rate :model-value="Number(shop.rating)" disabled />
        <strong>{{ shop.rating }}</strong>
        <span>综合评分</span>
      </div>
    </div>

    <h2 class="section-title">店铺商品</h2>
    <div v-loading="loading" class="grid-products">
      <ProductCard v-for="item in products" :key="item.id" :product="item" />
    </div>
    <el-empty v-if="!loading && !products.length" description="这家店还没有上架商品" />
    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="12"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="loadProducts"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import ProductCard from '../components/ProductCard.vue'
import { api } from '../api'

const route = useRoute()
const shop = ref(null)
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)

async function loadShop() {
  const res = await api.shop(route.params.id)
  shop.value = res.data
}

async function loadProducts() {
  loading.value = true
  try {
    const res = await api.shopProducts(route.params.id, { pageNum: pageNum.value, pageSize: 12 })
    products.value = res.data.list || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadShop()
  await loadProducts()
})

watch(() => route.params.id, async () => {
  pageNum.value = 1
  await loadShop()
  await loadProducts()
})
</script>

<style scoped>
.shop-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 26px;
  margin-bottom: 30px;
}

.logo {
  width: 108px;
  height: 108px;
  border-radius: 18px;
  object-fit: cover;
  background: #f1ece2;
}

.shop-main {
  flex: 1;
}

.shop-main h1 {
  margin: 0 0 10px;
  font-size: 24px;
}

.desc {
  color: #5b5348;
  margin: 0 0 12px;
  line-height: 1.8;
}

.meta {
  display: flex;
  gap: 20px;
  color: var(--muted);
  font-size: 13px;
  flex-wrap: wrap;
}

.rating {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding-left: 26px;
  border-left: 1px solid var(--line);
}

.rating strong {
  font-size: 26px;
  color: #b3452a;
}

.rating span {
  font-size: 12px;
  color: var(--muted);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

@media (max-width: 800px) {
  .shop-header {
    flex-direction: column;
    text-align: center;
  }
  .rating {
    border-left: none;
    padding-left: 0;
  }
}
</style>