<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">教师管理</h2>
        <p class="page-desc">新增教师时会自动创建登录账号，初始密码 123456</p>
      </div>
      <el-button type="primary" @click="openCreate">新增教师</el-button>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="teacherNo" label="工号" width="130" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="title" label="职称" width="110" />
        <el-table-column prop="college" label="所属学院" min-width="150" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑教师' : '新增教师'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号">
          <el-input v-model="form.teacherNo" :disabled="Boolean(form.id)" placeholder="同时作为登录账号" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width: 100%">
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
            <el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属学院">
          <el-input v-model="form.college" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { teacherApi } from '../api'

const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({ id: null, teacherNo: '', name: '', title: '讲师', college: '', phone: '', email: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await teacherApi.list()).data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, teacherNo: '', name: '', title: '讲师', college: '计算机学院', phone: '', email: '' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  visible.value = true
}

async function submit() {
  if (!form.teacherNo || !form.name) {
    ElMessage.warning('请填写工号和姓名')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await teacherApi.update(form.id, form)
    } else {
      await teacherApi.create(form)
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除教师「${row.name}」吗？`, '提示', { type: 'warning' })
  await teacherApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
