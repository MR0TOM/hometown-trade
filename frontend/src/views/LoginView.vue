<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand">
        <span class="logo">洛</span>
        <div>
          <strong>洛邑风物</strong>
          <small>洛阳特色产品交易平台</small>
        </div>
      </div>
      <h1>欢迎回来</h1>
      <p class="tip">登录后可以下单、收藏与查看订单进度</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            size="large"
            show-password
            placeholder="请输入密码"
            :prefix-icon="Lock"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-form-item v-if="captcha.enabled" label="验证码" prop="code">
          <div class="captcha-row">
            <el-input v-model="form.captchaCode" size="large" placeholder="请输入验证码" />
            <img v-if="captcha.image" :src="captcha.image" class="captcha-img" @click="loadCaptcha" />
          </div>
          <small v-if="captcha.showCode" class="dev-code">开发模式验证码：{{ captcha.showCode }}</small>
        </el-form-item>

        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          登录
        </el-button>
      </el-form>

      <div class="foot">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>

      <el-divider>演示账号</el-divider>
      <div class="demo">
        <el-tag size="small" effect="plain" @click="fill('buyer01', '123456')">买家 buyer01 / 123456</el-tag>
        <el-tag size="small" effect="plain" @click="fill('seller01', '123456')">商家 seller01 / 123456</el-tag>
        <el-tag size="small" effect="plain" @click="fill('admin', 'admin123')">管理员 admin / admin123</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { api } from '../api'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const cart = useCartStore()
const formRef = ref()
const loading = ref(false)
const captcha = reactive({ enabled: false, image: '', key: '', showCode: '' })

const form = reactive({ username: '', password: '', captchaCode: '', captchaKey: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(loadCaptcha)

async function loadCaptcha() {
  const res = await api.captcha()
  captcha.enabled = res.data.enabled
  captcha.image = res.data.image
  captcha.key = res.data.key
  captcha.showCode = res.data.code || ''
  form.captchaKey = res.data.key
  form.captchaCode = ''
}

function fill(username, password) {
  form.username = username
  form.password = password
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await user.login({ ...form })
    await cart.load()
    ElMessage.success(`欢迎回来，${user.nickname}`)
    const redirect = route.query.redirect
    if (redirect) {
      router.replace(redirect)
    } else if (user.isAdmin) {
      router.replace('/admin/dashboard')
    } else if (user.isSeller) {
      router.replace('/seller/dashboard')
    } else {
      router.replace('/')
    }
  } catch (e) {
    if (captcha.enabled) loadCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 200px);
  display: grid;
  place-items: center;
  padding: 50px 20px;
  background: radial-gradient(circle at 20% 20%, #eef4ec, #faf6ee 60%);
}

.auth-card {
  width: 420px;
  max-width: 100%;
  background: #fff;
  border-radius: 20px;
  padding: 34px 36px 28px;
  box-shadow: 0 24px 60px rgba(63, 51, 35, 0.12);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 22px;
}

.brand .logo {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: var(--brand);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.brand div {
  display: flex;
  flex-direction: column;
}

.brand small {
  color: var(--muted);
  font-size: 11px;
  letter-spacing: 1px;
}

h1 {
  margin: 0 0 6px;
  font-size: 24px;
}

.tip {
  margin: 0 0 22px;
  color: var(--muted);
  font-size: 13px;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid var(--line);
}

.dev-code {
  color: var(--accent);
}

.foot {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--muted);
}

.foot a {
  color: var(--brand);
  margin-left: 4px;
}

.demo {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.demo .el-tag {
  cursor: pointer;
}
</style>