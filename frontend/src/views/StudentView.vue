<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">学生管理</h2>
        <p class="page-desc">新增学生时会自动创建登录账号，初始密码 123456</p>
      </div>
      <el-button type="primary" @click="openCreate">新增学生</el-button>
    </div>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按姓名或学号搜索" clearable style="width: 220px"
                @keyup.enter="search" @clear="search" />
      <el-select v-model="query.clazzId" placeholder="按班级筛选" clearable filterable style="width: 200px" @change="search">
        <el-option v-for="item in classes" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" />
        <el-table-column label="班级" min-width="130">
          <template #default="{ row }">{{ row.clazz?.name }}</template>
        </el-table-column>
        <el-table-column label="专业" min-width="170">
          <template #default="{ row }">{{ row.clazz?.major?.name }}</template>
        </el-table-column>
        <el-table-column prop="enrollYear" label="入学年份" width="100" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="openTranscript(row)">成绩</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, sizes, prev, pager, next"
                     :total="total" :page-size="query.size" :current-page="query.page"
                     :page-sizes="[10, 20, 50]"
                     @current-change="changePage" @size-change="changeSize" />
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑学生' : '新增学生'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号">
          <el-input v-model="form.studentNo" :disabled="Boolean(form.id)" placeholder="同时作为登录账号" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="所属班级">
          <el-select v-model="form.clazzId" filterable style="width: 100%">
            <el-option v-for="item in classes" :key="item.id" :label="`${item.name}（${item.major?.name}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份">
          <el-input-number v-model="form.enrollYear" :min="2000" :max="2100" />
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

    <el-dialog v-model="transcriptVisible" :title="`成绩单 - ${currentStudent?.name || ''}`" width="760px">
      <div v-if="transcript" class="transcript-head">
        <span>GPA：<b>{{ transcript.gpa }}</b></span>
        <span>已修学分：<b>{{ transcript.earnedCredit }}</b> / {{ transcript.totalCredit }}</span>
        <span>课程数：<b>{{ transcript.courseCount }}</b></span>
        <span>不及格：<b>{{ transcript.failedCount }}</b></span>
      </div>
      <el-table :data="transcript?.grades || []" size="small" stripe max-height="360">
        <el-table-column prop="semester" label="学期" width="120" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="credit" label="学分" width="70" />
        <el-table-column prop="totalScore" label="总评" width="80" />
        <el-table-column prop="gradePoint" label="绩点" width="80" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { classApi, gradeApi, studentApi } from '../api'

const rows = ref([])
const classes = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const transcriptVisible = ref(false)
const transcript = ref(null)
const currentStudent = ref(null)
const query = reactive({ keyword: '', clazzId: null, page: 1, size: 10 })
const form = reactive({
  id: null, studentNo: '', name: '', gender: '男', birthDate: null,
  clazzId: null, enrollYear: 2024, phone: '', email: ''
})

async function load() {
  loading.value = true
  try {
    const result = await studentApi.page({
      keyword: query.keyword,
      clazzId: query.clazzId || undefined,
      page: query.page,
      size: query.size
    })
    rows.value = result.data.records
    total.value = result.data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function changePage(page) {
  query.page = page
  load()
}

function changeSize(size) {
  query.size = size
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, {
    id: null, studentNo: '', name: '', gender: '男', birthDate: null,
    clazzId: classes.value[0]?.id || null, enrollYear: 2024, phone: '', email: ''
  })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, studentNo: row.studentNo, name: row.name, gender: row.gender,
    birthDate: row.birthDate, clazzId: row.clazz?.id, enrollYear: row.enrollYear,
    phone: row.phone, email: row.email
  })
  visible.value = true
}

async function submit() {
  if (!form.studentNo || !form.name || !form.clazzId) {
    ElMessage.warning('请填写学号、姓名和班级')
    return
  }
  const payload = { ...form, clazz: { id: form.clazzId } }
  saving.value = true
  try {
    if (form.id) {
      await studentApi.update(form.id, payload)
    } else {
      await studentApi.create(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除学生「${row.name}」吗？`, '提示', { type: 'warning' })
  await studentApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

async function openTranscript(row) {
  currentStudent.value = row
  transcript.value = (await gradeApi.student(row.id)).data
  transcriptVisible.value = true
}

onMounted(async () => {
  classes.value = (await classApi.list()).data
  load()
})
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.transcript-head {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #4a5568;
}
</style>
