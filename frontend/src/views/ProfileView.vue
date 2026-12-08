<template>
  <div class="page profile-page">
    <aside class="side card">
      <el-avatar :size="72" :src="user.user?.avatar || avatarFallback">{{ user.nickname.slice(0, 1) }}</el-avatar>
      <h2>{{ user.nickname }}</h2>
      <p class="role">{{ roleText }}</p>
      <div class="side-links">
        <router-link to="/orders">我的订单</router-link>
        <router-link to="/favorites">我的收藏</router-link>
        <router-link to="/cart">购物车</router-link>
        <router-link v-if="user.isSeller" to="/seller/dashboard">商家中心</router-link>
        <router-link v-if="user.isAdmin" to="/admin/dashboard">后台管理</router-link>
      </div>
    </aside>

    <div class="content">
      <div class="card">
        <h3>基本资料</h3>
        <el-form :model="form" label-width="90px" style="max-width: 520px">
          <el-form-item label="用户名"><el-input v-model="form.username" disabled /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="form.nickname" maxlength="20" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          <el-form-item label="头像地址">
            <el-input v-model="form.avatar" placeholder="可选，填写图片 URL" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="save">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="card">
        <h3>修改密码</h3>
        <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-width="90px" style="max-width: 520px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwd.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwd.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirm">
            <el-input v-model="pwd.confirm" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button :loading="pwdSaving" @click="changePwd">确认修改</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api, USER } from '../api'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const saving = ref(false)
const pwdSaving = ref(false)
const pwdRef = ref()
const form = reactive({ username: '', nickname: '', phone: '', email: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const avatarFallback = '/images/avatar-user.png'
const roleText = computed(() => ({ USER: '普通买家', SELLER: '入驻商家', ADMIN: '平台管理员' }[user.role] || '普通买家'))

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码 6-20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (r, v, cb) => (v === pwd.newPassword ? cb() : cb(new Error('两次输入不一致'))),
      trigger: 'blur'
    }
  ]
}

onMounted(async () => {
  const res = await api.profile()
  Object.assign(form, res.data)
  localStorage.setItem(USER, JSON.stringify(res.data))
  user.user = res.data
})

async function save() {
  saving.value = true
  try {
    await api.updateProfile({ ...form })
    await user.refresh()
    ElMessage.success('资料已更新')
  } finally {
    saving.value = false
  }
}

async function changePwd() {
  await pwdRef.value.validate()
  pwdSaving.value = true
  try {
    await api.changePassword({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    ElMessage.success('密码已修改，请重新登录')
    user.logout()
    setTimeout(() => (location.hash = '#/login'), 600)
  } finally {
    pwdSaving.value = false
  }
}
</script>

<style scoped>
.profile-page {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 20px;
  align-items: start;
}

.side {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 28px 18px;
}

.side h2 {
  margin: 12px 0 4px;
  font-size: 18px;
}

.role {
  margin: 0 0 18px;
  font-size: 12px;
  color: var(--muted);
}

.side-links {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 2px;
  border-top: 1px solid var(--line);
  padding-top: 14px;
}

.side-links a {
  padding: 9px 12px;
  border-radius: 8px;
  color: #4c453c;
  font-size: 14px;
}

.side-links a:hover {
  background: var(--brand-soft);
  color: var(--brand);
}

.content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card {
  padding: 22px 26px;
}

.card h3 {
  margin: 0 0 18px;
  font-size: 16px;
}

@media (max-width: 800px) {
  .profile-page {
    grid-template-columns: 1fr;
  }
}
</style>