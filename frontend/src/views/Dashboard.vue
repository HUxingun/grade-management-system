<template>
  <div v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">数据看板</h2>
        <p class="page-desc">全校成绩概览与统计分析</p>
      </div>
      <el-button @click="load">刷新数据</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-label">学生总数</div>
        <div class="stat-value">{{ data.studentCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">教师总数</div>
        <div class="stat-value">{{ data.teacherCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">课程 / 教学班</div>
        <div class="stat-value">{{ data.courseCount }} / {{ data.offeringCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">全校平均分</div>
        <div class="stat-value">{{ data.averageScore }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">及格率</div>
        <div class="stat-value">{{ data.passRate }}%</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">成绩记录数</div>
        <div class="stat-value">{{ data.gradeCount }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="chart-card">
        <h3>各专业平均分</h3>
        <div ref="majorChart" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>各学期平均分</h3>
        <div ref="semesterChart" class="chart"></div>
      </div>
    </div>

    <div class="panel">
      <h3>班级平均分排名</h3>
      <el-table :data="data.classRanking" stripe>
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="name" label="班级" />
        <el-table-column prop="value" label="平均分" width="120" />
        <el-table-column prop="count" label="成绩条数" width="120" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, nextTick } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '../api'

const loading = ref(false)
const majorChart = ref(null)
const semesterChart = ref(null)
const data = reactive({
  studentCount: 0,
  teacherCount: 0,
  courseCount: 0,
  offeringCount: 0,
  majorCount: 0,
  classCount: 0,
  averageScore: 0,
  passRate: 0,
  gradeCount: 0,
  majorAverages: [],
  semesterAverages: [],
  classRanking: []
})

let majorInstance = null
let semesterInstance = null

function drawMajor() {
  if (!majorChart.value) return
  majorInstance = majorInstance || echarts.init(majorChart.value)
  majorInstance.setOption({
    grid: { left: 48, right: 20, top: 20, bottom: 60 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.majorAverages.map((item) => item.name),
      axisLabel: { interval: 0, rotate: 15, fontSize: 11 }
    },
    yAxis: { type: 'value', min: 60, max: 100 },
    series: [{
      type: 'bar',
      barWidth: 34,
      data: data.majorAverages.map((item) => item.value),
      itemStyle: { color: '#2f6fb3' },
      label: { show: true, position: 'top' }
    }]
  })
}

function drawSemester() {
  if (!semesterChart.value) return
  semesterInstance = semesterInstance || echarts.init(semesterChart.value)
  semesterInstance.setOption({
    grid: { left: 48, right: 20, top: 20, bottom: 40 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.semesterAverages.map((item) => item.name) },
    yAxis: { type: 'value', min: 60, max: 100 },
    series: [{
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: data.semesterAverages.map((item) => item.value),
      lineStyle: { color: '#2f6fb3', width: 2 },
      itemStyle: { color: '#2f6fb3' },
      label: { show: true }
    }]
  })
}

function handleResize() {
  majorInstance?.resize()
  semesterInstance?.resize()
}

async function load() {
  loading.value = true
  try {
    const result = await statsApi.dashboard()
    Object.assign(data, result.data)
    await nextTick()
    drawMajor()
    drawSemester()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  majorInstance?.dispose()
  semesterInstance?.dispose()
})
</script>

<style scoped>
.panel h3 {
  margin: 0 0 12px;
  font-size: 15px;
}
</style>
