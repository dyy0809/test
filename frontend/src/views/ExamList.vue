<template>
  <div class="exam-list">
    <h2>考试列表</h2>
    <el-row :gutter="20">
      <el-col :span="8" v-for="exam in exams" :key="exam.id">
        <el-card class="exam-card" shadow="hover">
          <template #header>
            <span class="exam-title">{{ exam.title }}</span>
          </template>
          <p class="exam-desc">{{ exam.description }}</p>
          <div class="exam-info">
            <el-tag type="info">时长：{{ exam.durationMinutes }} 分钟</el-tag>
            <el-tag type="success">满分：{{ exam.totalScore }} 分</el-tag>
          </div>
          <el-button type="primary" class="start-btn" @click="startExam(exam.id)">
            开始考试
          </el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="exams.length === 0 && !loading" description="暂无考试" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getExams } from '../api/exam'

const router = useRouter()
const exams = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    exams.value = await getExams()
  } finally {
    loading.value = false
  }
})

function startExam(examId) {
  router.push(`/exam/${examId}`)
}
</script>

<style scoped>
.exam-list h2 {
  margin-bottom: 20px;
  color: #303133;
}
.exam-card {
  margin-bottom: 20px;
}
.exam-title {
  font-size: 16px;
  font-weight: bold;
}
.exam-desc {
  color: #606266;
  margin-bottom: 12px;
  min-height: 40px;
}
.exam-info {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
.start-btn {
  width: 100%;
}
</style>
