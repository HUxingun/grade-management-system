<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">课程管理</h2>
        <p class="page-desc">维护课程库、学分与学时</p>
      </div>
      <el-button type="primary" @click="openCreate">新增课程</el-button>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="code" label="课程代码" width="120" />
        <el-table-column prop="name" label="课程名称" min-width="180" />
        <el-table-column prop="credit" label="学分" width="90" />
        <el-table-column prop="hours" label="学时" width="90" />
        <el-table-column prop="type" label="课程性质" width="110" />
        <el-table-column prop="college" label="开课学院" min-width="140" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑课程' : '新增课程'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程代码">
          <el-input v-model="form.code" placeholder="如 CS201" />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" />
        </el-form-item>
        <el-form-item label="学时">
          <el-input-number v-model="form.hours" :min="8" :max="160" :step="8" />
        </el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="必修" value="必修" />
            <el-option label="限选" value="限选" />
            <el-option label="选修" value="选修" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课学院">
          <el-input v-model="form.college" />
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
import { courseApi } from '../api'

const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({ id: null, code: '', name: '', credit: 3, hours: 48, type: '必修', college: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await courseApi.list()).data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, code: '', name: '', credit: 3, hours: 48, type: '必修', college: '' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  visible.value = true
}

async function submit() {
  if (!form.code || !form.name) {
    ElMessage.warning('请填写课程代码和名称')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await courseApi.update(form.id, form)
    } else {
      await courseApi.create(form)
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除课程「${row.name}」吗？`, '提示', { type: 'warning' })
  await courseApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
