<template>
  <div class="product-card" @click="$router.push(`/products/${product.id}`)">
    <div class="thumb">
      <img :src="product.mainImage || '/images/placeholder.jpg'" :alt="product.name" loading="lazy" />
      <span v-if="product.origin" class="origin-tag">{{ product.origin }}</span>
    </div>
    <div class="body">
      <h3>{{ product.name }}</h3>
      <p class="subtitle">{{ product.subtitle }}</p>
      <div class="meta">
        <div>
          <span class="price">{{ product.price }}</span>
          <span v-if="product.originalPrice" class="origin-price">¥{{ product.originalPrice }}</span>
        </div>
        <span class="sales">已售 {{ product.sales }}</span>
      </div>
      <div class="foot">
        <span class="unit">{{ product.unit }}</span>
        <el-button size="small" round type="primary" :icon="Plus" @click.stop="add">加购</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const props = defineProps({ product: { type: Object, required: true } })
const router = useRouter()
const user = useUserStore()
const cart = useCartStore()

async function add() {
  if (!user.isLogin) {
    ElMessage.warning('登录后才能加入购物车')
    router.push({ path: '/login', query: { redirect: `/products/${props.product.id}` } })
    return
  }
  await cart.add(props.product.id, 1)
  ElMessage.success('已加入购物车')
}
</script>

<style scoped>
.product-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 34px rgba(63, 51, 35, 0.12);
}

.thumb {
  position: relative;
  aspect-ratio: 1 / 1;
  background: #f1ece2;
  overflow: hidden;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.product-card:hover .thumb img {
  transform: scale(1.05);
}

.origin-tag {
  position: absolute;
  left: 10px;
  top: 10px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  font-size: 11px;
  color: #5b5348;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 6px rgba(63, 51, 35, 0.12);
}

.body {
  padding: 12px 14px 14px;
}

h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.subtitle {
  margin: 6px 0 10px;
  font-size: 12px;
  color: var(--muted);
  height: 17px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.price {
  font-size: 20px;
  color: #b3452a;
  font-weight: 700;
}

.price::before {
  content: "¥";
  font-size: 12px;
  margin-right: 2px;
}

.origin-price {
  margin-left: 6px;
  font-size: 12px;
  color: #b1a89c;
  text-decoration: line-through;
}

.sales {
  font-size: 12px;
  color: var(--muted);
}

.foot {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.unit {
  font-size: 12px;
  color: #9a9186;
}
</style>
