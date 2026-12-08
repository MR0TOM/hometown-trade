<template>
  <div>
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-copy">
          <span class="eyebrow">洛阳好物 · 产地直发</span>
          <h1>每一份特产<br />都带着洛阳的烟火气</h1>
          <p>牡丹花茶、洛阳牡丹饼、水席名馔、伊川小米……<br />从田间地头直达餐桌，产地可溯，48 小时发货。</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" round @click="$router.push('/products')">去逛逛</el-button>
            <el-button size="large" round plain @click="$router.push('/register')">我要开店</el-button>
          </div>
          <div class="hero-facts">
            <div><strong>{{ stats.shops }}</strong><span>产地商家</span></div>
            <div><strong>{{ stats.products }}</strong><span>在售好物</span></div>
            <div><strong>48h</strong><span>极速发货</span></div>
          </div>
        </div>
        <div class="hero-art">
          <img :src="bannerImg" alt="洛阳特产" />
        </div>
      </div>
    </section>

    <div class="page">
      <section class="categories">
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="category"
          @click="$router.push({ path: '/products', query: { categoryId: cat.id } })"
        >
          <span class="category-icon">{{ cat.name.slice(0, 1) }}</span>
          <span>{{ cat.name }}</span>
          <small>{{ cat.children?.length || 0 }} 个子类</small>
        </div>
      </section>

      <section class="block">
        <div class="block-head">
          <h2 class="section-title">热销洛阳味 <small>按销量排序</small></h2>
          <router-link to="/products?sort=sales" class="more">查看全部 →</router-link>
        </div>
        <div v-loading="loading" class="grid-products">
          <ProductCard v-for="item in hotProducts" :key="item.id" :product="item" />
        </div>
      </section>

      <section class="block">
        <h2 class="section-title">产地好店 <small>每一家都经过平台审核</small></h2>
        <div class="shop-grid">
          <div v-for="shop in shops" :key="shop.id" class="shop-card" @click="$router.push(`/shops/${shop.id}`)">
            <img :src="shop.logo || '/images/shop-default.jpg'" :alt="shop.name" />
            <div class="shop-info">
              <h3>{{ shop.name }}</h3>
              <p>{{ shop.province }} · {{ shop.city }}</p>
              <div class="shop-meta">
                <el-rate :model-value="Number(shop.rating)" disabled size="small" />
                <span>{{ shop.rating }} 分</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="promise">
        <div class="promise-item">
          <el-icon size="26"><Sunny /></el-icon>
          <div><strong>产地直采</strong><span>合作社与农户直供，减少中间环节</span></div>
        </div>
        <div class="promise-item">
          <el-icon size="26"><Van /></el-icon>
          <div><strong>48 小时发货</strong><span>商家超时未发货可申请退款</span></div>
        </div>
        <div class="promise-item">
          <el-icon size="26"><CircleCheck /></el-icon>
          <div><strong>平台审核</strong><span>店铺与商品双审核，假一赔十</span></div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Sunny, Van, CircleCheck } from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { api } from '../api'

const loading = ref(true)
const bannerImg = '/images/banner.jpg'
const categories = ref([])
const hotProducts = ref([])
const shops = ref([])

const stats = computed(() => ({
  shops: shops.value.length || 4,
  products: hotProducts.value.length ? 12 : 12
}))

onMounted(async () => {
  try {
    const res = await api.home()
    categories.value = res.data.categories || []
    hotProducts.value = res.data.hotProducts || []
    shops.value = res.data.shops || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero {
  background: linear-gradient(120deg, #eef4ec 0%, #f7f1e4 55%, #f3e6d5 100%);
  border-bottom: 1px solid var(--line);
}

.hero-inner {
  width: min(1200px, calc(100% - 48px));
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 40px;
  align-items: center;
  padding: 54px 0 58px;
}

.eyebrow {
  display: inline-block;
  font-size: 12px;
  letter-spacing: 3px;
  color: var(--brand);
  background: rgba(47, 107, 79, 0.08);
  padding: 6px 14px;
  border-radius: 999px;
}

h1 {
  margin: 18px 0 16px;
  font-size: 42px;
  line-height: 1.3;
  letter-spacing: 2px;
  color: #22301f;
}

.hero-copy p {
  color: #5b5348;
  line-height: 1.9;
  margin: 0 0 26px;
}

.hero-actions {
  display: flex;
  gap: 12px;
}

.hero-facts {
  display: flex;
  gap: 40px;
  margin-top: 34px;
}

.hero-facts div {
  display: flex;
  flex-direction: column;
}

.hero-facts strong {
  font-size: 24px;
  color: var(--brand-dark);
}

.hero-facts span {
  font-size: 12px;
  color: var(--muted);
  margin-top: 2px;
}

.hero-art {
  border-radius: 22px;
  overflow: hidden;
  box-shadow: 0 26px 50px rgba(63, 51, 35, 0.18);
  aspect-ratio: 4 / 3;
  background: #e5dccb;
}

.hero-art img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.categories {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(130px, 1fr));
  gap: 12px;
  margin-bottom: 46px;
}

.category {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 18px 10px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  cursor: pointer;
  transition: all 0.2s ease;
}

.category:hover {
  border-color: var(--brand);
  color: var(--brand);
  transform: translateY(-2px);
}

.category-icon {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--brand-soft);
  color: var(--brand);
  display: grid;
  place-items: center;
  font-weight: 700;
}

.category small {
  color: var(--muted);
  font-size: 11px;
}

.block {
  margin-bottom: 52px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.more {
  color: var(--muted);
  font-size: 13px;
}

.more:hover {
  color: var(--brand);
}

.shop-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.shop-card {
  display: flex;
  gap: 14px;
  padding: 14px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  cursor: pointer;
  transition: all 0.2s ease;
}

.shop-card:hover {
  border-color: var(--brand);
  box-shadow: var(--shadow);
}

.shop-card img {
  width: 86px;
  height: 86px;
  border-radius: 12px;
  object-fit: cover;
  background: #f1ece2;
}

.shop-info h3 {
  margin: 4px 0 6px;
  font-size: 15px;
}

.shop-info p {
  margin: 0 0 8px;
  color: var(--muted);
  font-size: 12px;
}

.shop-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--muted);
}

.promise {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 18px;
  padding: 26px;
  background: #fff;
  border: 1px dashed var(--line);
  border-radius: var(--radius);
}

.promise-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  color: var(--brand);
}

.promise-item div {
  display: flex;
  flex-direction: column;
}

.promise-item strong {
  color: var(--ink);
  font-size: 15px;
}

.promise-item span {
  margin-top: 4px;
  font-size: 12px;
  color: var(--muted);
}

@media (max-width: 900px) {
  .hero-inner {
    grid-template-columns: 1fr;
  }
  h1 {
    font-size: 32px;
  }
}
</style>