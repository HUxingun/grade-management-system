import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '数据看板' }
      },
      {
        path: 'majors',
        name: 'majors',
        component: () => import('../views/MajorView.vue'),
        meta: { title: '专业管理', roles: ['ADMIN'] }
      },
      {
        path: 'classes',
        name: 'classes',
        component: () => import('../views/ClassView.vue'),
        meta: { title: '班级管理', roles: ['ADMIN'] }
      },
      {
        path: 'students',
        name: 'students',
        component: () => import('../views/StudentView.vue'),
        meta: { title: '学生管理', roles: ['ADMIN'] }
      },
      {
        path: 'teachers',
        name: 'teachers',
        component: () => import('../views/TeacherView.vue'),
        meta: { title: '教师管理', roles: ['ADMIN'] }
      },
      {
        path: 'courses',
        name: 'courses',
        component: () => import('../views/CourseView.vue'),
        meta: { title: '课程管理', roles: ['ADMIN'] }
      },
      {
        path: 'offerings',
        name: 'offerings',
        component: () => import('../views/OfferingView.vue'),
        meta: { title: '开课管理', roles: ['ADMIN'] }
      },
      {
        path: 'grade-entry',
        name: 'grade-entry',
        component: () => import('../views/GradeEntry.vue'),
        meta: { title: '成绩录入', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'my-grades',
        name: 'my-grades',
        component: () => import('../views/MyGrades.vue'),
        meta: { title: '我的成绩', roles: ['STUDENT'] }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('gms_token')
  if (to.meta.public) {
    return token && to.path === '/login' ? '/dashboard' : true
  }
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const user = JSON.parse(localStorage.getItem('gms_user') || 'null')
  if (to.meta.roles && user && !to.meta.roles.includes(user.role)) {
    return '/dashboard'
  }
  return true
})

export default router
