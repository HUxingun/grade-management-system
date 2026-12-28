<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">大学成绩管理系统</h1>
      <p class="subtitle">University Grade Management System</p>

      <el-form :model="form" @submit.prevent="submit">
        <el-form-item>
          <el-input v-model="form.username" size="large" placeholder="用户名 / 学号 / 工号" autocomplete="username" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" size="large" show-password
                    placeholder="密码" autocomplete="current-password" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">
          登 录
        </el-button>
      </el-form>

      <div class="demo">
        <p class="demo-title">演示账号（密码均为 123456）</p>
        <p>管理员：admin</p>
        <p>教师：T2015001</p>
        <p>学生：2022010101</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username.trim() || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await store.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: #eef2f7;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 10px;
  padding: 36px 32px 28px;
}

.title {
  margin: 0;
  font-size: 22px;
  text-align: center;
}

.subtitle {
  margin: 6px 0 26px;
  text-align: center;
  color: var(--text-muted);
  font-size: 12px;
  letter-spacing: 0.5px;
}

.submit {
  width: 100%;
}

.demo {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px dashed var(--border);
  font-size: 12px;
  color: var(--text-muted);
  line-height: 1.8;
}

.demo p {
  margin: 0;
}

.demo-title {
  font-weight: 600;
  color: #4a5568;
}
</style>
