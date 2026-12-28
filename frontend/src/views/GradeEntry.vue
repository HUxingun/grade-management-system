<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">成绩录入</h2>
        <p class="page-desc">总评 = 平时成绩 × 30% + 考试成绩 × 70%，保存后自动计算绩点</p>
      </div>
    </div>

    <div class="toolbar">
      <el-select v-model="offeringId" placeholder="选择教学班" filterable style="width: 360px" @change="loadRoster">
        <el-option v-for="item in offerings" :key="item.id"
                   :label="`${item.semester} | ${item.course?.name} | ${item.clazz?.name}`" :value="item.id" />
      </el-select>
      <el-button type="primary" :disabled="!offeringId" @click="loadRoster">刷新名单</el-button>
      <el-button type="success" :disabled="!rows.length" :loading="saving" @click="save">保存成绩</el-button>
    </div>

    <div v-if="stats" class="stat-grid">
      <div class="stat-card">
        <div class="stat-label">班级人数</div>
        <div class="stat-value">{{ stats.studentCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">已录入</div>
        <div class="stat-value">{{ stats.scoredCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">平均分</div>
        <div class="stat-value">{{ stats.average }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">最高 / 最低</div>
        <div class="stat-value">{{ stats.max }} / {{ stats.min }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">及格率</div>
        <div class="stat-value">{{ stats.passRate }}%</div>
      </div>
    </div>

    <div class="panel">
      <el-table :data="rows" v-loading="loading" stripe height="520">
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column label="平时成绩（30%）" width="180">
          <template #default="{ row }">
            <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" :step="1"
                             controls-position="right" style="width: 130px" />
          </template>
        </el-table-column>
        <el-table-column label="考试成绩（70%）" width="180">
          <template #default="{ row }">
            <el-input-number v-model="row.examScore" :min="0" :max="100" :precision="1" :step="1"
                             controls-position="right" style="width: 130px" />
          </template>
        </el-table-column>
        <el-table-column label="总评" width="90">
          <template #default="{ row }">{{ row.totalScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="绩点" width="90">
          <template #default="{ row }">{{ row.gradePoint ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-select v-model="row.status" size="small">
              <el-option label="正常" value="正常" />
              <el-option label="重修" value="重修" />
              <el-option label="缓考" value="缓考" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.remark" size="small" placeholder="选填" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { gradeApi, offeringApi, statsApi } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const store = useUserStore()
const offerings = ref([])
const offeringId = ref(null)
const rows = ref([])
const stats = ref(null)
const loading = ref(false)
const saving = ref(false)

async function loadOfferings() {
  const result = store.role === 'TEACHER' ? await offeringApi.mine() : await offeringApi.list({})
  offerings.value = result.data
  const fromQuery = Number(route.query.offeringId)
  if (fromQuery && offerings.value.some((item) => item.id === fromQuery)) {
    offeringId.value = fromQuery
  } else if (!offeringId.value && offerings.value.length) {
    offeringId.value = offerings.value[0].id
  }
}

async function loadRoster() {
  if (!offeringId.value) return
  loading.value = true
  try {
    rows.value = (await gradeApi.roster(offeringId.value)).data
    stats.value = (await statsApi.offering(offeringId.value)).data
  } finally {
    loading.value = false
  }
}

async function save() {
  const payload = rows.value
    .filter((row) => row.usualScore !== null || row.examScore !== null)
    .map((row) => ({
      studentId: row.studentId,
      usualScore: row.usualScore,
      examScore: row.examScore,
      status: row.status || '正常',
      remark: row.remark
    }))
  if (!payload.length) {
    ElMessage.warning('请先录入至少一条成绩')
    return
  }
  saving.value = true
  try {
    const result = await gradeApi.save(offeringId.value, payload)
    ElMessage.success(result.message)
    await loadRoster()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadOfferings()
  await loadRoster()
})
</script>
