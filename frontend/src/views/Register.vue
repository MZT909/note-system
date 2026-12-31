<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">注册账号</h2>
      <p class="subtitle">注册后即可创建自己的便签</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" @keyup.enter="handleRegister">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名（3-20 个字符）" size="large" />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称（可不填）" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="密码（6-32 个字符）" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" class="full-btn" :loading="loading" @click="handleRegister">注 册</el-button>
      </el-form>
      <div class="footer">
        <span>已有账号？</span>
        <router-link to="/login">返回登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '' })
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在 3-20 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在 6-32 个字符之间', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0ecff 0%, #f5f7fa 60%);
}
.auth-card {
  width: 380px;
  padding: 12px 8px;
  border-radius: 12px;
}
.title {
  margin: 0 0 6px;
  text-align: center;
  color: #1f3864;
}
.subtitle {
  margin: 0 0 24px;
  text-align: center;
  color: #909399;
  font-size: 13px;
}
.full-btn {
  width: 100%;
}
.footer {
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: #606266;
}
.footer a {
  margin-left: 4px;
  color: #409eff;
  text-decoration: none;
}
</style>
