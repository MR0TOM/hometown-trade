<template>
  <div v-if="product" class="page">
    <el-breadcrumb separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/products', query: { categoryId: product.categoryId } }">
        {{ product.categoryName }}
      </el-breadcrumb-item>
      <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="detail card">
      <div class="gallery">
        <div class="main-image">
          <img :src="activeImage || product.mainImage" :alt="product.name" />
        </div>
        <div class="thumbs">
          <img
            v-for="(img, index) in gallery"
            :key="index"
            :src="img"
            :class="{ active: (activeImage || product.mainImage) === img }"
            @click="activeImage = img"
          />
        </div>
      </div>

      <div class="info">
        <h1>{{ product.name }}</h1>
        <p class="subtitle">{{ product.subtitle }}</p>
        <div class="price-box">
          <span class="price">{{ product.price }}</span>
          <span v-if="product.originalPrice" class="origin-price">¥{{ product.originalPrice }}</span>
          <span class="sales">已售 {{ product.sales }} {{ product.unit }}</span>
        </div>

        <div class="facts">
          <div><span>产地</span><strong>{{ product.origin }}</strong></div>
          <div><span>规格</span><strong>{{ product.unit }}</strong></div>
          <div><span>库存</span><strong>{{ product.stock }}</strong></div>
          <div>
            <span>店铺</span>
            <strong class="link" @click="$router.push(`/shops/${product.shopId}`)">{{ product.shopName }}</strong>
          </div>
        </div>

        <div class="buy-row">
          <span class="label">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="product.stock || 1" />
          <el-button type="primary" size="large" round :icon="ShoppingCart" @click="addCart">加入购物车</el-button>
          <el-button size="large" round @click="buyNow">立即购买</el-button>
          <el-button
            size="large"
            circle
            :type="product.favorite ? 'danger' : 'default'"
            :icon="Star"
            @click="toggleFavorite"
          />
        </div>
        <div class="service">
          <span>产地直发</span><span>48 小时发货</span><span>坏果包赔</span><span>平台担保交易</span>
        </div>
      </div>
    </div>

    <div class="tabs card">
      <el-tabs v-model="tab">
        <el-tab-pane label="商品详情" name="detail">
          <div class="description">
            <p>{{ product.description || '商家还没有填写详细介绍。' }}</p>
            <img v-for="(img, i) in product.images || []" :key="i" :src="img" alt="详情图" />
          </div>
        </el-tab-pane>
        <el-tab-pane :label="`用户评价 (${reviews.total})`" name="reviews">
          <div v-if="reviews.list.length" class="review-list">
            <div v-for="item in reviews.list" :key="item.id" class="review">
              <el-avatar :size="34" :src="item.avatar" />
              <div class="review-body">
                <div class="review-head">
                  <strong>{{ item.nickname }}</strong>
                  <el-rate :model-value="item.rating" disabled size="small" />
                  <span class="muted">{{ item.createTime }}</span>
                </div>
                <p>{{ item.content }}</p>
                <div v-if="item.reply" class="reply">商家回复：{{ item.reply }}</div>
              </div>
            </div>
          </div>
          <el-empty v-else description="还没有评价，买一件来抢沙发吧" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Star } from '@element-plus/icons-vue'
import { api } from '../api'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const cart = useCartStore()
const product = ref(null)
const activeImage = ref('')
const quantity = ref(1)
const tab = ref('detail')
const reviews = reactive({ total: 0, list: [] })

const gallery = computed(() => {
  const list = [product.value?.mainImage, ...(product.value?.images || [])].filter(Boolean)
  return [...new Set(list)]
})

async function load() {
  const res = await api.product(route.params.id)
  product.value = res.data
  activeImage.value = res.data.mainImage
  const rev = await api.productReviews(route.params.id, { pageNum: 1, pageSize: 5 })
  reviews.total = rev.data.total
  reviews.list = rev.data.list
}

onMounted(load)
watch(() => route.params.id, load)

async function addCart() {
  if (!user.isLogin) {
    return router.push({ path: '/login', query: { redirect: route.fullPath } })
  }
  await cart.add(product.value.id, quantity.value)
  ElMessage.success('已加入购物车')
}

async function buyNow() {
  if (!user.isLogin) {
    return router.push({ path: '/login', query: { redirect: route.fullPath } })
  }
  router.push({ path: '/checkout', query: { productId: product.value.id, quantity: quantity.value } })
}

async function toggleFavorite() {
  if (!user.isLogin) {
    return router.push({ path: '/login', query: { redirect: route.fullPath } })
  }
  if (product.value.favorite) {
    await api.removeFavorite(product.value.id)
    product.value.favorite = false
    ElMessage.info('已取消收藏')
  } else {
    await api.addFavorite(product.value.id)
    product.value.favorite = true
    ElMessage.success('已收藏')
  }
}
</script>

<style scoped>
.crumb {
  margin-bottom: 16px;
}

.detail {
  display: grid;
  grid-template-columns: 460px 1fr;
  gap: 34px;
  padding: 26px;
}

.gallery .main-image {
  aspect-ratio: 1 / 1;
  border-radius: 12px;
  overflow: hidden;
  background: #f4efe6;
}

.gallery .main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.thumbs img {
  width: 66px;
  height: 66px;
  border-radius: 8px;
  object-fit: cover;
  border: 2px solid transparent;
  cursor: pointer;
}

.thumbs img.active {
  border-color: var(--brand);
}

.info h1 {
  margin: 6px 0 10px;
  font-size: 28px;
  letter-spacing: 1px;
}

.subtitle {
  color: var(--muted);
  margin: 0 0 18px;
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 12px;
  background: #fdf6ef;
  border-radius: 12px;
  padding: 14px 18px;
}

.price {
  font-size: 34px;
  font-weight: 700;
  color: #b3452a;
}

.price::before {
  content: "¥";
  font-size: 16px;
  margin-right: 3px;
}

.origin-price {
  color: #b1a89c;
  text-decoration: line-through;
  font-size: 14px;
}

.sales {
  margin-left: auto;
  color: var(--muted);
  font-size: 13px;
}

.facts {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 20px;
  margin: 20px 0;
}

.facts div {
  display: flex;
  gap: 10px;
  font-size: 14px;
}

.facts span {
  color: var(--muted);
  min-width: 36px;
}

.link {
  color: var(--brand);
  cursor: pointer;
}

.buy-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
}

.label {
  color: var(--muted);
  font-size: 13px;
}

.service {
  display: flex;
  gap: 18px;
  margin-top: 16px;
  font-size: 12px;
  color: var(--brand);
}

.tabs {
  margin-top: 22px;
  padding: 12px 26px 26px;
}

.description p {
  line-height: 2;
  color: #4c453c;
  white-space: pre-wrap;
}

.description img {
  width: 100%;
  border-radius: 12px;
  margin-top: 12px;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.review {
  display: flex;
  gap: 12px;
}

.review-body {
  flex: 1;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  flex-wrap: wrap;
}

.review-body p {
  margin: 8px 0;
  line-height: 1.8;
}

.reply {
  background: #f7f2e9;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 13px;
  color: #6b6256;
}

@media (max-width: 900px) {
  .detail {
    grid-template-columns: 1fr;
  }
}
</style>