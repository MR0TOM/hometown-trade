<template>
  <div class="card table-card">
    <div class="head">
      <h3>买家评价</h3>
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="8"
        :total="total"
        layout="prev, pager, next"
        small
        background
        @current-change="load"
      />
    </div>

    <div v-loading="loading" class="review-list">
      <div v-for="item in list" :key="item.id" class="review">
        <el-avatar :size="40" :src="item.avatar">{{ (item.nickname || '?').slice(0, 1) }}</el-avatar>
        <div class="body">
          <div class="row">
            <strong>{{ item.nickname }}</strong>
            <el-rate :model-value="item.rating" disabled size="small" />
            <span class="muted">{{ (item.createTime || '').replace('T', ' ').slice(0, 16) }}</span>
          </div>
          <p class="product" @click="$router.push(`/products/${item.productId}`)">商品：{{ item.productName }}</p>
          <p class="content">{{ item.content }}</p>
          <div v-if="item.reply" class="reply">
            <span>我的回复：</span>{{ item.reply }}
            <el-button size="small" text type="primary" @click="openReply(item)">修改</el-button>
          </div>
          <el-button v-else size="small" round @click="openReply(item)">回复买家</el-button>
        </div>
      </div>
      <el-empty v-if="!loading && !list.length" description="还没有买家评价" />
    </div>

    <el-dialog v-model="dialog" title="回复评价" width="460px">
      <p class="quote">买家：{{ target?.content }}</p>
      <el-input v-model="replyText" type="textarea" :rows="4" maxlength="150" show-word-limit placeholder="感谢您的支持，我们会继续把控品质……" />
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const dialog = ref(false)
const target = ref(null)
const replyText = ref('')

async function load() {
  loading.value = true
  try {
    const res = await api.sellerReviews({ pageNum: pageNum.value, pageSize: 8 })
    list.value = res.data.list || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

onMounted(load)

function openReply(item) {
  target.value = item
  replyText.value = item.reply || ''
  dialog.value = true
}

async function submit() {
  if (!replyText.value.trim()) return ElMessage.warning('请输入回复内容')
  saving.value = true
  try {
    await api.replyReview(target.value.id, replyText.value)
    ElMessage.success('回复成功')
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.table-card {
  padding: 20px 24px;
}

.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.head h3 {
  margin: 0;
  font-size: 16px;
}

.review-list {
  min-height: 200px;
}

.review {
  display: flex;
  gap: 14px;
  padding: 18px 0;
  border-bottom: 1px solid var(--line);
}

.review:last-child {
  border-bottom: none;
}

.body {
  flex: 1;
}

.row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.muted {
  color: var(--muted);
  font-size: 12px;
}

.product {
  margin: 8px 0 4px;
  font-size: 12px;
  color: var(--brand);
  cursor: pointer;
}

.content {
  margin: 0 0 10px;
  line-height: 1.8;
}

.reply {
  background: #f7f2e9;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 13px;
  color: #6b6256;
}

.reply span {
  color: var(--muted);
}

.quote {
  background: #f7f2e9;
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 13px;
  color: #6b6256;
  margin: 0 0 12px;
}
</style>