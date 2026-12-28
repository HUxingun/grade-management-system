<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span v-if="!collapsed">大学成绩管理系统</span>
        <span v-else>GMS</span>
      </div>
      <el-menu :default-active="route.path" router :collapse="collapsed" class="menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <template #title>{{ item.label }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-button text class="collapse-btn" @click="toggleCollapse">
          {{ collapsed ? '展开' : '收起' }}
        </el-button>
        <div class="header-right">
          <el-tag type="info" effect="plain">{{ roleText }}</el-tag>
          <span class="user-name">{{ store.displayName }}</span>
          <el-button text @click="openPassword">修改密码</el-button>
          <el-button text type="danger" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form :model="passwordForm" label-width="90px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPassword">保存</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const collapsed = ref(window.innerWidth < 900)
const passwordVisible = ref(false)
const saving = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

const allMenus = [
  { path: '/dashboard', label: '数据看板', roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/majors', label: '专业管理', roles: ['ADMIN'] },
  { path: '/classes', label: '班级管理', roles: ['ADMIN'] },
  { path: '/students', label: '学生管理', roles: ['ADMIN'] },
  { path: '/teachers', label: '教师管理', roles: ['ADMIN'] },
  { path: '/courses', label: '课程管理', roles: ['ADMIN'] },
  { path: '/offerings', label: '开课管理', roles: ['ADMIN'] },
  { path: '/grade-entry', label: '成绩录入', roles: ['ADMIN', 'TEACHER'] },
  { path: '/my-grades', label: '我的成绩', roles: ['STUDENT'] },
  { path: '/profile', label: '个人中心', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
]

const menus = computed(() => allMenus.filter((item) => item.roles.includes(store.role)))
const roleText = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[store.role] || '未知'))

function toggleCollapse() {
  collapsed.value = !collapsed.value
}

function handleResize() {
  collapsed.value = window.innerWidth < 900
}

onMounted(() => window.addEventListener('resize', handleResize))
onUnmounted(() => window.removeEventListener('resize', handleResize))

function logout() {
  store.logout()
  router.push('/login')
}

function openPassword() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordVisible.value = true
}

async function submitPassword() {
  if (!passwordForm.oldPassword || passwordForm.newPassword.length < 6) {
    ElMessage.warning('请填写原密码，新密码至少 6 位')
    return
  }
  saving.value = true
  try {
    await authApi.changePassword(passwordForm)
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    store.logout()
    router.push('/login')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #1f2d3d;
  transition: width 0.2s;
  overflow: hidden;
}

.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  white-space: nowrap;
}

.menu {
  border-right: none;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #c7d0da;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.08);
  --el-menu-active-color: #ffffff;
}

.menu :deep(.el-menu-item.is-active) {
  background: #2f6fb3;
}

.header {
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-size: 14px;
}

.main {
  padding: 18px;
  overflow: auto;
}

@media (max-width: 640px) {
  .header-right .el-tag,
  .user-name {
    display: none;
  }
  .main {
    padding: 12px;
  }
}
</style>
