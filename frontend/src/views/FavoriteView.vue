<template>
  <div class="page">
    <h1 class="section-title">我的收藏 <small>{{ list.length }} 件</small></h1>

    <div v-loading="loading" class="grid">
      <div v-for="item in list" :key="item.id" class="fav card">
        <img :src="item.mainImage || '/images/placeholder.jpg'" @click="$router.push(`/products/${item.productId}`)" />
        <div class="info">
          <h3 @click="$router.push(`/products/${item.productId}`)">{{ item.productName }}</h3>
          <p class="sub">{{ item.origin }} · {{ item.unit }}</p>
          <p class="shop">{{ item.shopName }}</p>
          <div class="foot">
            <span class="price">¥{{ item.price }}</span>
            <div>
              <el-button size="small" round @click="addCart(item)">加购</el-button>
              <el-button size="small" text type="danger" @click="remove(item)">取消</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && !list.length" description="还没有收藏的商品">
      <el-button type="primary" round @click="$router.push('/products')">去逛逛</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useCartStore } from '../stores/cart'

const cart = useCartStore()
const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await api.favorites()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(load)

async function remove(item) {
  await api.removeFavorite(item.productId)
  ElMessage.success('已取消收藏')
  load()
}

async function addCart(item) {
  await cart.add(item.productId, 1)
  ElMessage.success('已加入购物车')
}
</script>

<style scoped>
.section-title small {
  font-size: 13px;
  color: var(--muted);
  font-weight: 400;
  margin-left: 8px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(420px, 1fr));
  gap: 16px;
  min-height: 200px;
}

.fav {
  display: flex;
  gap: 16px;
  padding: 14px;
}

.fav img {
  width: 110px;
  height: 110px;
  border-radius: 12px;
  object-fit: cover;
  background: #f1ece2;
  cursor: pointer;
}

.info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.info h3 {
  margin: 2px 0 6px;
  font-size: 15px;
  cursor: pointer;
}

.info h3:hover {
  color: var(--brand);
}

.sub,
.shop {
  margin: 0 0 4px;
  font-size: 12px;
  color: var(--muted);
}

.foot {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price {
  color: #b3452a;
  font-weight: 700;
  font-size: 18px;
}

.price::before {
  content: "¥";
  font-size: 12px;
  margin-right: 2px;
}

@media (max-width: 640px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>