<template>
  <div class="page">
    <h1 class="section-title">购物车 <small>{{ items.length }} 件商品</small></h1>

    <div v-if="!user.isLogin" class="card login-hint">
      <p>登录后即可查看购物车</p>
      <el-button type="primary" round @click="$router.push({ path: '/login', query: { redirect: '/cart' } })">
        去登录
      </el-button>
    </div>

    <div v-else-if="!items.length" class="card empty-box">
      <el-empty description="购物车还是空的">
        <el-button type="primary" round @click="$router.push('/products')">去挑点洛阳好物</el-button>
      </el-empty>
    </div>

    <template v-else>
      <div v-for="group in groups" :key="group.shopId" class="card shop-group">
        <div class="group-head">
          <span class="shop-name" @click="$router.push(`/shops/${group.shopId}`)">{{ group.shopName }} →</span>
        </div>
        <div v-for="item in group.items" :key="item.id" class="cart-item">
          <el-checkbox
            :model-value="item.checked === 1"
            :disabled="item.productStatus !== 1"
            @change="(val) => toggle(item, val)"
          />
          <img :src="item.mainImage || '/images/placeholder.jpg'" class="thumb" @click="$router.push(`/products/${item.productId}`)" />
          <div class="item-info">
            <p class="name" @click="$router.push(`/products/${item.productId}`)">{{ item.productName }}</p>
            <p class="sub">{{ item.origin }} · {{ item.unit }}</p>
            <el-tag v-if="item.productStatus !== 1" size="small" type="info">已下架</el-tag>
            <el-tag v-else-if="item.stock < item.quantity" size="small" type="danger">库存不足</el-tag>
          </div>
          <span class="price">{{ item.price }}</span>
          <el-input-number
            :model-value="item.quantity"
            :min="1"
            :max="item.stock"
            size="small"
            @change="(val) => changeQty(item, val)"
          />
          <span class="subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          <el-button text type="danger" :icon="Delete" @click="remove(item)" />
        </div>
      </div>

      <div class="settle card">
        <el-checkbox :model-value="allChecked" @change="toggleAll">全选</el-checkbox>
        <span class="summary">
          已选 <strong>{{ checkedItems.length }}</strong> 件，合计
          <span class="total">¥{{ amount.toFixed(2) }}</span>
          <small>（{{ amount >= 99 ? '已满 99 元包邮' : '另需运费 6 元' }}）</small>
        </span>
        <el-button type="primary" size="large" round :disabled="!checkedItems.length" @click="checkout">
          去结算
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'

const cart = useCartStore()
const user = useUserStore()
const router = useRouter()

const items = computed(() => cart.items)
const checkedItems = computed(() => cart.checkedItems)
const amount = computed(() => checkedItems.value.reduce((s, i) => s + Number(i.price) * i.quantity, 0))
const allChecked = computed(() => items.value.length > 0 && items.value.every((i) => i.checked === 1 || i.productStatus !== 1))

const groups = computed(() => {
  const map = new Map()
  for (const item of items.value) {
    if (!map.has(item.shopId)) {
      map.set(item.shopId, { shopId: item.shopId, shopName: item.shopName, items: [] })
    }
    map.get(item.shopId).items.push(item)
  }
  return [...map.values()]
})

onMounted(() => {
  if (user.isLogin) cart.load()
})

async function toggle(item, val) {
  await cart.update(item.id, { checked: val ? 1 : 0 })
}

async function toggleAll(val) {
  for (const item of items.value) {
    if (item.productStatus !== 1) continue
    if ((item.checked === 1) !== val) {
      await cart.update(item.id, { checked: val ? 1 : 0 })
    }
  }
}

async function changeQty(item, val) {
  await cart.update(item.id, { quantity: val, checked: item.checked })
}

async function remove(item) {
  await ElMessageBox.confirm(`确认从购物车移除「${item.productName}」？`, '提示', { type: 'warning' })
  await cart.remove(item.id)
  ElMessage.success('已移除')
}

function checkout() {
  router.push('/checkout')
}
</script>

<style scoped>
.section-title small {
  font-size: 13px;
  color: var(--muted);
  font-weight: 400;
  margin-left: 8px;
}

.login-hint,
.empty-box {
  padding: 40px;
  text-align: center;
}

.login-hint p {
  color: var(--muted);
  margin-bottom: 16px;
}

.shop-group {
  margin-bottom: 16px;
  padding: 0 20px 8px;
}

.group-head {
  padding: 14px 0;
  border-bottom: 1px solid var(--line);
}

.shop-name {
  font-weight: 600;
  cursor: pointer;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px dashed var(--line);
}

.cart-item:last-child {
  border-bottom: none;
}

.thumb {
  width: 84px;
  height: 84px;
  border-radius: 10px;
  object-fit: cover;
  background: #f1ece2;
  cursor: pointer;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.name {
  margin: 0 0 6px;
  font-size: 15px;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.name:hover {
  color: var(--brand);
}

.sub {
  margin: 0 0 6px;
  color: var(--muted);
  font-size: 12px;
}

.price {
  color: #b3452a;
  font-weight: 600;
  width: 80px;
}

.subtotal {
  width: 100px;
  text-align: right;
  font-weight: 600;
}

.settle {
  position: sticky;
  bottom: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 14px 22px;
  box-shadow: 0 -6px 24px rgba(63, 51, 35, 0.1);
}

.summary {
  margin-left: auto;
  font-size: 14px;
}

.summary small {
  color: var(--muted);
  margin-left: 6px;
}

.total {
  color: #b3452a;
  font-size: 24px;
  font-weight: 700;
  margin-left: 4px;
}
</style>