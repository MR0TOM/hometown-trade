<template>
  <div class="page">
    <h1 class="section-title">确认订单</h1>

    <div class="layout">
      <div class="main">
        <div class="card">
          <div class="card-head">
            <h2>收货地址</h2>
            <el-button text type="primary" :icon="Plus" @click="openAddress">新增地址</el-button>
          </div>
          <div v-if="addresses.length" class="address-list">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              :class="['address', form.addressId === addr.id ? 'active' : '']"
              @click="form.addressId = addr.id"
            >
              <div class="addr-head">
                <strong>{{ addr.receiver }}</strong>
                <span>{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault === 1" size="small" type="success">默认</el-tag>
              </div>
              <p>{{ addr.province }}{{ addr.city }}{{ addr.district }} {{ addr.detail }}</p>
            </div>
          </div>
          <el-empty v-else :image-size="70" description="还没有收货地址，请先添加" />
        </div>

        <div class="card">
          <div class="card-head"><h2>商品清单</h2></div>
          <div v-for="item in items" :key="item.key" class="line">
            <img :src="item.image || '/images/placeholder.jpg'" />
            <div class="line-info">
              <p>{{ item.name }}</p>
              <span>{{ item.shopName }}</span>
            </div>
            <span class="price">¥{{ item.price }}</span>
            <span class="qty">× {{ item.quantity }}</span>
            <span class="sub">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          </div>
        </div>

        <div class="card">
          <div class="card-head"><h2>订单备注</h2></div>
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="100" show-word-limit placeholder="选填，如：请在工作日送货" />
        </div>
      </div>

      <aside class="aside card">
        <h2>费用明细</h2>
        <div class="row"><span>商品金额</span><span>¥{{ amount.toFixed(2) }}</span></div>
        <div class="row"><span>运费</span><span>{{ freight === 0 ? '包邮' : `¥${freight.toFixed(2)}` }}</span></div>
        <div class="row muted"><span>满 99 元包邮</span></div>
        <div class="row total"><span>应付</span><strong>¥{{ payAmount.toFixed(2) }}</strong></div>
        <el-button type="primary" size="large" round style="width: 100%" :loading="loading" :disabled="!items.length" @click="submit">
          提交订单
        </el-button>
        <p class="note">提交后 24 小时内未支付将自动取消</p>
      </aside>
    </div>

    <el-dialog v-model="dialog" title="新增收货地址" width="480px">
      <el-form ref="addrRef" :model="addr" :rules="addrRules" label-width="80px">
        <el-form-item label="收货人" prop="receiver"><el-input v-model="addr.receiver" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="addr.phone" /></el-form-item>
        <el-form-item label="省份" prop="province"><el-input v-model="addr.province" /></el-form-item>
        <el-form-item label="城市" prop="city"><el-input v-model="addr.city" /></el-form-item>
        <el-form-item label="区县"><el-input v-model="addr.district" /></el-form-item>
        <el-form-item label="详细地址" prop="detail"><el-input v-model="addr.detail" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="设为默认"><el-switch v-model="addr.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { api } from '../api'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const addresses = ref([])
const items = ref([])
const loading = ref(false)
const dialog = ref(false)
const addrRef = ref()

const form = reactive({ addressId: null, remark: '' })
const addr = reactive({ receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
const addrRules = {
  receiver: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  province: [{ required: true, message: '请填写省份', trigger: 'blur' }],
  city: [{ required: true, message: '请填写城市', trigger: 'blur' }],
  detail: [{ required: true, message: '请填写详细地址', trigger: 'blur' }]
}

const amount = computed(() => items.value.reduce((s, i) => s + Number(i.price) * i.quantity, 0))
const freight = computed(() => (amount.value >= 99 || amount.value === 0 ? 0 : 6))
const payAmount = computed(() => amount.value + freight.value)

onMounted(async () => {
  await loadAddresses()
  if (route.query.productId) {
    const res = await api.product(route.query.productId)
    const p = res.data
    items.value = [
      {
        key: `p-${p.id}`,
        productId: p.id,
        name: p.name,
        image: p.mainImage,
        price: p.price,
        quantity: Number(route.query.quantity) || 1,
        shopName: p.shopName
      }
    ]
  } else {
    await cart.load()
    items.value = cart.checkedItems.map((c) => ({
      key: `c-${c.id}`,
      cartId: c.id,
      productId: c.productId,
      name: c.productName,
      image: c.mainImage,
      price: c.price,
      quantity: c.quantity,
      shopName: c.shopName
    }))
    if (!items.value.length) {
      ElMessage.warning('购物车没有选中的商品')
      router.replace('/cart')
    }
  }
})

async function loadAddresses() {
  const res = await api.addresses()
  addresses.value = res.data || []
  const def = addresses.value.find((a) => a.isDefault === 1) || addresses.value[0]
  if (def) form.addressId = def.id
}

function openAddress() {
  Object.assign(addr, { receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
  dialog.value = true
}

async function saveAddress() {
  await addrRef.value.validate()
  await api.addAddress({ ...addr })
  dialog.value = false
  ElMessage.success('地址已保存')
  await loadAddresses()
}

async function submit() {
  if (!form.addressId) return ElMessage.warning('请选择收货地址')
  loading.value = true
  try {
    const useCart = items.value.every((i) => i.cartId)
    const res = await api.createOrder({
      addressId: form.addressId,
      remark: form.remark,
      cartIds: useCart ? items.value.map((i) => i.cartId) : undefined,
      productId: useCart ? undefined : items.value[0].productId,
      quantity: useCart ? undefined : items.value[0].quantity
    })
    const ids = res.data || []
    await cart.load()
    ElMessage.success(`下单成功，共生成 ${ids.length} 个订单`)

    try {
      await ElMessageBox.confirm('订单已创建，是否立即支付？', '提示', {
        confirmButtonText: '立即支付',
        cancelButtonText: '稍后支付',
        type: 'success'
      })
      for (const id of ids) {
        await api.payOrder(id)
      }
      ElMessage.success('支付成功')
      router.replace(ids.length === 1 ? `/orders/${ids[0]}` : '/orders')
    } catch {
      router.replace('/orders')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.layout {
  display: grid;
  grid-template-columns: 1fr 330px;
  gap: 20px;
  align-items: start;
}

.main {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card {
  padding: 18px 22px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-head h2 {
  margin: 0;
  font-size: 16px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 12px;
}

.address {
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 12px 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.address:hover {
  border-color: var(--brand-light);
}

.address.active {
  border-color: var(--brand);
  background: var(--brand-soft);
}

.addr-head {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.address p {
  margin: 8px 0 0;
  color: #6b6256;
  font-size: 13px;
  line-height: 1.7;
}

.line {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px dashed var(--line);
}

.line:last-child {
  border-bottom: none;
}

.line img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  background: #f1ece2;
}

.line-info {
  flex: 1;
  min-width: 0;
}

.line-info p {
  margin: 0 0 4px;
  font-size: 14px;
}

.line-info span {
  font-size: 12px;
  color: var(--muted);
}

.price,
.qty {
  color: var(--muted);
  font-size: 13px;
}

.sub {
  width: 90px;
  text-align: right;
  font-weight: 600;
}

.aside {
  position: sticky;
  top: 90px;
  padding: 22px;
}

.aside h2 {
  margin: 0 0 16px;
  font-size: 16px;
}

.row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  padding: 7px 0;
}

.row.muted {
  color: var(--muted);
  font-size: 12px;
}

.row.total {
  border-top: 1px solid var(--line);
  margin-top: 8px;
  padding-top: 14px;
  align-items: baseline;
}

.row.total strong {
  font-size: 24px;
  color: #b3452a;
}

.note {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--muted);
  text-align: center;
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }
  .aside {
    position: static;
  }
}
</style>