<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">我的成绩</h2>
        <p class="page-desc">{{ store.displayName }} 的成绩单与学分绩点</p>
      </div>
      <el-button @click="load">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-label">平均学分绩点 GPA</div>
        <div class="stat-value">{{ transcript.gpa }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">已获得学分</div>
        <div class="stat-value">{{ transcript.earnedCredit }} / {{ transcript.totalCredit }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">修读课程数</div>
        <div class="stat-value">{{ transcript.courseCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">不及格课程</div>
        <div class="stat-value">{{ transcript.failedCount }}</div>
      </div>
    </div>

    <div class="toolbar">
      <el-select v-model="semester" placeholder="按学期筛选" clearable style="width: 180px">
        <el-option v-for="item in semesters" :key="item" :label="item" :value="item" />
      </el-select>
    </div>

    <div class="panel">
      <el-table :data="filteredGrades" v-loading="loading" stripe>
        <el-table-column prop="semester" label="学期" width="130" />
        <el-table-column prop="courseCode" label="课程代码" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="170" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="usualScore" label="平时" width="80" />
        <el-table-column prop="examScore" label="考试" width="80" />
        <el-table-column label="总评" width="90">
          <template #default="{ row }">
            <span :class="{ fail: row.totalScore !== null && Number(row.totalScore) < 60 }">
              {{ row.totalScore ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="80" />
        <el-table-column prop="status" label="状态" width="90" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { gradeApi } from '../api'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const loading = ref(false)
const semester = ref('')
const grades = ref([])
const transcript = reactive({
  gpa: 0, earnedCredit: 0, totalCredit: 0, courseCount: 0, failedCount: 0
})

const semesters = computed(() => [...new Set(grades.value.map((item) => item.semester))].sort().reverse())
const filteredGrades = computed(() =>
  semester.value ? grades.value.filter((item) => item.semester === semester.value) : grades.value
)

async function load() {
  loading.value = true
  try {
    const result = await gradeApi.mine()
    grades.value = result.data.grades
    Object.assign(transcript, result.data)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.fail {
  color: #d93025;
  font-weight: 600;
}
</style>
