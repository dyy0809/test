<template>
  <div class="exam-taking" v-if="started">
    <div class="exam-layout">
      <!-- 左侧题号导航 -->
      <QuestionNav
        :total="questions.length"
        :current="currentIndex"
        :answers="answers"
        @select="currentIndex = $event"
      />

      <!-- 右侧答题区 -->
      <div class="question-area">
        <div class="question-header">
          <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
          <el-tag>{{ currentQuestion.score }} 分</el-tag>
        </div>

        <QuestionCard
          :question="currentQuestion"
          :modelValue="answers[currentQuestion.id] || ''"
          @update:modelValue="updateAnswer($event)"
        />

        <div class="question-actions">
          <el-button @click="prevQuestion" :disabled="currentIndex === 0">上一题</el-button>
          <el-button @click="nextQuestion" :disabled="currentIndex === questions.length - 1">下一题</el-button>
          <el-button type="danger" @click="confirmSubmit">提交试卷</el-button>
        </div>
      </div>
    </div>
  </div>

  <!-- 输入姓名对话框 -->
  <el-dialog v-model="showNameDialog" title="请输入您的姓名" :close-on-click-modal="false" width="400px">
    <el-input v-model="userName" placeholder="请输入姓名" @keyup.enter="startExam" />
    <template #footer>
      <el-button @click="$router.push('/')">取消</el-button>
      <el-button type="primary" @click="startExam" :loading="starting">开始答题</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { startAttempt, getAttemptQuestions, submitAttempt } from '../api/exam'
import QuestionCard from '../components/QuestionCard.vue'
import QuestionNav from '../components/QuestionNav.vue'

const route = useRoute()
const router = useRouter()
const examId = route.params.examId

const showNameDialog = ref(true)
const started = ref(false)
const starting = ref(false)
const userName = ref('')
const questions = ref([])
const currentIndex = ref(0)
const answers = ref({}) // { questionId: answer }
const attemptId = ref(null)

const currentQuestion = computed(() => questions.value[currentIndex.value] || {})

/**
 * 开始考试：创建会话（触发随机抽题）→ 加载题目
 */
async function startExam() {
  if (!userName.value.trim()) {
    ElMessage.warning('请输入姓名')
    return
  }

  starting.value = true
  try {
    // 1. 创建考试会话（后端随机抽题）
    const attemptResult = await startAttempt(examId, {
      userName: userName.value.trim()
    })
    attemptId.value = attemptResult.attemptId

    // 2. 获取本次会话的随机题目
    questions.value = await getAttemptQuestions(attemptResult.attemptId)

    // 3. 进入答题界面
    showNameDialog.value = false
    started.value = true
  } catch (e) {
    // 错误已由拦截器处理
  } finally {
    starting.value = false
  }
}

function updateAnswer(value) {
  answers.value[currentQuestion.value.id] = value
}

function prevQuestion() {
  if (currentIndex.value > 0) currentIndex.value--
}

function nextQuestion() {
  if (currentIndex.value < questions.value.length - 1) currentIndex.value++
}

async function confirmSubmit() {
  const unanswered = questions.value.filter(q => !answers.value[q.id]).length

  let message = '确定提交试卷吗？'
  if (unanswered > 0) {
    message = `还有 ${unanswered} 道题未作答，确定提交吗？`
  }

  try {
    await ElMessageBox.confirm(message, '提交确认', {
      confirmButtonText: '确定提交',
      cancelButtonText: '继续答题',
      type: 'warning'
    })
    await doSubmit()
  } catch {
    // 用户取消
  }
}

async function doSubmit() {
  const answerList = questions.value.map(q => ({
    questionId: q.id,
    answer: answers.value[q.id] || ''
  }))

  try {
    const result = await submitAttempt(attemptId.value, {
      userName: userName.value.trim(),
      answers: answerList
    })
    router.push(`/result/${result.submissionId}`)
  } catch (e) {
    // 错误已由拦截器处理
  }
}
</script>

<style scoped>
.exam-layout {
  display: flex;
  gap: 24px;
}
.question-area {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}
.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  font-size: 14px;
  color: #909399;
}
.question-actions {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>
