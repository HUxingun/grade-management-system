<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">班级管理</h2>
        <p class="page-desc">按专业维护行政班级</p>
      </div>
      <el-button type="primary" @click="openCreate">新增班级</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="filterMajor" placeholder="按专业筛选" clearable style="width: 220px" @change="load">
        <el-option v-for="item in majors" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="code" label="班级编号" width="140" />
        <el-table-column prop="name" label="班级名称" min-width="150" />
        <el-table-column label="所属专业" min-width="180">
          <template #default="{ row }">{{ row.major?.name }}</template>
        </el-table-column>
        <el-table-column prop="gradeYear" label="年级" width="90" />
        <el-table-column prop="counselor" label="辅导员" width="110" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑班级' : '新增班级'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="班级编号">
          <el-input v-model="form.code" placeholder="如 CS202201" />
        </el-form-item>
        <el-form-item label="班级名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="form.majorId" style="width: 100%">
            <el-option v-for="item in majors" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级">
          <el-input-number v-model="form.gradeYear" :min="2000" :max="2100" />
        </el-form-item>
        <el-form-item label="辅导员">
          <el-input v-model="form.counselor" />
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
import { classApi, majorApi } from '../api'

const rows = ref([])
const majors = ref([])
const filterMajor = ref(null)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({ id: null, code: '', name: '', majorId: null, gradeYear: 2024, counselor: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await classApi.list(filterMajor.value || undefined)).data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, code: '', name: '', majorId: majors.value[0]?.id || null, gradeYear: 2024, counselor: '' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, code: row.code, name: row.name,
    majorId: row.major?.id, gradeYear: row.gradeYear, counselor: row.counselor
  })
  visible.value = true
}

async function submit() {
  if (!form.code || !form.name || !form.majorId) {
    ElMessage.warning('请完整填写班级信息')
    return
  }
  const payload = { ...form, major: { id: form.majorId } }
  saving.value = true
  try {
    if (form.id) {
      await classApi.update(form.id, payload)
    } else {
      await classApi.create(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除班级「${row.name}」吗？`, '提示', { type: 'warning' })
  await classApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  majors.value = (await majorApi.list()).data
  load()
})
</script>
