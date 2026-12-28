<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">开课管理</h2>
        <p class="page-desc">为班级安排课程、授课教师与学期</p>
      </div>
      <el-button type="primary" @click="openCreate">新增开课</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="filterSemester" placeholder="按学期筛选" clearable style="width: 180px" @change="load">
        <el-option v-for="item in semesters" :key="item" :label="item" :value="item" />
      </el-select>
      <el-select v-model="filterClazz" placeholder="按班级筛选" clearable filterable style="width: 200px" @change="load">
        <el-option v-for="item in classes" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="semester" label="学期" width="120" />
        <el-table-column label="课程" min-width="160">
          <template #default="{ row }">{{ row.course?.name }}</template>
        </el-table-column>
        <el-table-column label="学分" width="80">
          <template #default="{ row }">{{ row.course?.credit }}</template>
        </el-table-column>
        <el-table-column label="授课教师" width="110">
          <template #default="{ row }">{{ row.teacher?.name }}</template>
        </el-table-column>
        <el-table-column label="上课班级" min-width="130">
          <template #default="{ row }">{{ row.clazz?.name }}</template>
        </el-table-column>
        <el-table-column prop="examType" label="考核方式" width="100" />
        <el-table-column prop="classroom" label="教室" width="100" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="entry(row)">录入成绩</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑开课' : '新增开课'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable style="width: 100%">
            <el-option v-for="item in courses" :key="item.id" :label="`${item.name}（${item.credit} 学分）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" filterable style="width: 100%">
            <el-option v-for="item in teachers" :key="item.id" :label="`${item.name}（${item.title}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课班级">
          <el-select v-model="form.clazzId" filterable style="width: 100%">
            <el-option v-for="item in classes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-input v-model="form.semester" placeholder="如 2025-2026-1" />
        </el-form-item>
        <el-form-item label="考核方式">
          <el-radio-group v-model="form.examType">
            <el-radio value="考试">考试</el-radio>
            <el-radio value="考查">考查</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="教室">
          <el-input v-model="form.classroom" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { classApi, courseApi, offeringApi, teacherApi } from '../api'

const router = useRouter()
const rows = ref([])
const semesters = ref([])
const classes = ref([])
const courses = ref([])
const teachers = ref([])
const filterSemester = ref(null)
const filterClazz = ref(null)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({
  id: null, courseId: null, teacherId: null, clazzId: null,
  semester: '2025-2026-1', examType: '考试', classroom: ''
})

async function load() {
  loading.value = true
  try {
    rows.value = (await offeringApi.list({
      semester: filterSemester.value || undefined,
      clazzId: filterClazz.value || undefined
    })).data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, {
    id: null,
    courseId: courses.value[0]?.id || null,
    teacherId: teachers.value[0]?.id || null,
    clazzId: classes.value[0]?.id || null,
    semester: semesters.value[0] || '2025-2026-1',
    examType: '考试',
    classroom: ''
  })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    courseId: row.course?.id,
    teacherId: row.teacher?.id,
    clazzId: row.clazz?.id,
    semester: row.semester,
    examType: row.examType,
    classroom: row.classroom
  })
  visible.value = true
}

async function submit() {
  if (!form.courseId || !form.teacherId || !form.clazzId || !form.semester) {
    ElMessage.warning('请完整填写开课信息')
    return
  }
  const payload = {
    ...form,
    course: { id: form.courseId },
    teacher: { id: form.teacherId },
    clazz: { id: form.clazzId }
  }
  saving.value = true
  try {
    if (form.id) {
      await offeringApi.update(form.id, payload)
    } else {
      await offeringApi.create(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    `确定删除「${row.course?.name} / ${row.clazz?.name}」吗？该教学班成绩会一并删除。`,
    '提示',
    { type: 'warning' }
  )
  await offeringApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

function entry(row) {
  router.push({ path: '/grade-entry', query: { offeringId: row.id } })
}

onMounted(async () => {
  const [semesterList, classList, courseList, teacherList] = await Promise.all([
    offeringApi.semesters(), classApi.list(), courseApi.list(), teacherApi.list()
  ])
  semesters.value = semesterList.data
  classes.value = classList.data
  courses.value = courseList.data
  teachers.value = teacherList.data
  load()
})
</script>
