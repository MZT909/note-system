<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">个人便签系统</h2>
      <p class="subtitle">登录后管理你的便签</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="密码" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" class="full-btn" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>
      <div class="footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
      <p class="demo-tip">演示账号：mzt / 123456</p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/')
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
.demo-tip {
  margin: 10px 0 0;
  text-align: center;
  font-size: 12px;
  color: #b1b3b8;
}
</style>
