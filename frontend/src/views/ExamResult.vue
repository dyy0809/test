<template>
  <div class="exam-result" v-if="result">
    <!-- 成绩概览 -->
    <el-card class="score-card">
      <div class="score-header">
        <h2>{{ result.examTitle }}</h2>
        <p>考生：{{ result.userName }} | 提交时间：{{ formatTime(result.submitTime) }}</p>
      </div>
      <div class="score-display">
        <span class="score-number" :class="scoreClass">{{ result.totalScore }}</span>
        <span class="score-full"> / {{ result.fullScore }} 分</span>
      </div>
    </el-card>

    <!-- 每题详情 -->
    <el-card class="detail-card" v-for="(item, index) in result.details" :key="item.questionId">
      <div class="detail-header">
        <span class="detail-index">第 {{ index + 1 }} 题</span>
        <el-tag :type="item.isCorrect ? 'success' : 'danger'" size="small">
          {{ item.isCorrect ? '正确' : '错误' }} ({{ item.earnedScore }}/{{ item.fullScore }}分)
        </el-tag>
      </div>
      <p class="detail-content">{{ item.questionContent }}</p>
      <div class="detail-answers">
        <p><strong>你的答案：</strong><span :class="item.isCorrect ? 'correct' : 'wrong'">{{ item.userAnswer || '未作答' }}</span></p>
        <p><strong>正确答案：</strong><span class="correct">{{ item.correctAnswer }}</span></p>
      </div>
    </el-card>

    <!-- 底部操作 -->
    <div class="result-actions">
      <el-button type="primary" @click="$router.push('/')">返回考试列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getResult } from '../api/submission'

const route = useRoute()
const router = useRouter()
const result = ref(null)

const scoreClass = computed(() => {
  if (!result.value) return ''
  const ratio = result.value.totalScore / result.value.fullScore
  if (ratio >= 0.8) return 'high'
  if (ratio >= 0.6) return 'medium'
  return 'low'
})

onMounted(async () => {
  try {
    result.value = await getResult(route.params.submissionId)
  } catch {
    router.push('/')
  }
})

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}
</script>

<style scoped>
.score-card {
  margin-bottom: 24px;
  text-align: center;
}
.score-header h2 {
  margin-bottom: 8px;
}
.score-header p {
  color: #909399;
  font-size: 14px;
}
.score-display {
  margin-top: 16px;
}
.score-number {
  font-size: 48px;
  font-weight: bold;
}
.score-number.high { color: #67c23a; }
.score-number.medium { color: #e6a23c; }
.score-number.low { color: #f56c6c; }
.score-full {
  font-size: 20px;
  color: #909399;
}
.detail-card {
  margin-bottom: 12px;
}
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.detail-index {
  font-weight: bold;
  color: #303133;
}
.detail-content {
  margin-bottom: 12px;
  color: #606266;
}
.detail-answers p {
  margin-bottom: 4px;
  font-size: 14px;
}
.correct { color: #67c23a; font-weight: bold; }
.wrong { color: #f56c6c; font-weight: bold; }
.result-actions {
  text-align: center;
  margin-top: 24px;
}
</style>
