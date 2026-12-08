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
      <h1>创建账号</h1>
      <p class="tip">想卖洛阳特产？注册时选择「商家」即可开店</p>

      <el-radio-group v-model="form.roleCode" class="role-switch">
        <el-radio-button label="USER">我是买家</el-radio-button>
        <el-radio-button label="SELLER">我是商家</el-radio-button>
      </el-radio-group>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" size="large" placeholder="字母开头，4-16 位字母数字下划线" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" size="large" placeholder="展示在评价与订单中" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" size="large" show-password placeholder="6-20 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" size="large" show-password placeholder="再输入一次密码" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" size="large" placeholder="选填，用于接收发货通知" />
        </el-form-item>

        <template v-if="form.roleCode === 'SELLER'">
          <el-form-item label="店铺名称" prop="shopName">
            <el-input v-model="form.shopName" size="large" placeholder="如：洛阳牡丹饼老城直营" />
          </el-form-item>
          <div class="two-col">
            <el-form-item label="省份" prop="province">
              <el-input v-model="form.province" size="large" placeholder="如：河南省" />
            </el-form-item>
            <el-form-item label="城市" prop="city">
              <el-input v-model="form.city" size="large" placeholder="如：洛阳市" />
            </el-form-item>
          </div>
        </template>

        <el-form-item v-if="captcha.enabled" label="验证码" prop="captchaCode">
          <div class="captcha-row">
            <el-input v-model="form.captchaCode" size="large" placeholder="请输入验证码" />
            <img v-if="captcha.image" :src="captcha.image" class="captcha-img" @click="loadCaptcha" />
          </div>
          <small v-if="captcha.showCode" class="dev-code">开发模式验证码：{{ captcha.showCode }}</small>
        </el-form-item>

        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          注册并登录
        </el-button>
      </el-form>

      <div class="foot">
        <span>已有账号？</span>
        <router-link to="/login">去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const user = useUserStore()
const formRef = ref()
const loading = ref(false)
const captcha = reactive({ enabled: false, image: '', showCode: '' })

const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirm: '',
  phone: '',
  roleCode: 'USER',
  shopName: '',
  province: '',
  city: '',
  captchaKey: '',
  captchaCode: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]{3,15}$/, message: '字母开头，4-16 位字母数字下划线', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => (value === form.password ? cb() : cb(new Error('两次输入的密码不一致'))),
      trigger: 'blur'
    }
  ],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  shopName: [{ required: true, message: '请填写店铺名称', trigger: 'blur' }],
  province: [{ required: true, message: '请填写省份', trigger: 'blur' }],
  city: [{ required: true, message: '请填写城市', trigger: 'blur' }]
}

onMounted(loadCaptcha)
watch(() => form.roleCode, () => formRef.value?.clearValidate())

async function loadCaptcha() {
  const res = await api.captcha()
  captcha.enabled = res.data.enabled
  captcha.image = res.data.image
  captcha.showCode = res.data.code || ''
  form.captchaKey = res.data.key
  form.captchaCode = ''
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const payload = { ...form }
    delete payload.confirm
    await user.register(payload)
    ElMessage.success('注册成功，已自动登录')
    router.replace(form.roleCode === 'SELLER' ? '/seller/dashboard' : '/')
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
  padding: 46px 20px;
  background: radial-gradient(circle at 80% 20%, #f5efe2, #faf6ee 60%);
}

.auth-card {
  width: 460px;
  max-width: 100%;
  background: #fff;
  border-radius: 20px;
  padding: 32px 36px 26px;
  box-shadow: 0 24px 60px rgba(63, 51, 35, 0.12);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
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
  margin: 0 0 18px;
  color: var(--muted);
  font-size: 13px;
}

.role-switch {
  margin-bottom: 18px;
  width: 100%;
}

.role-switch :deep(.el-radio-button) {
  width: 50%;
}

.role-switch :deep(.el-radio-button__inner) {
  width: 100%;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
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
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: var(--muted);
}

.foot a {
  color: var(--brand);
  margin-left: 4px;
}
</style>