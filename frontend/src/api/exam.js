import request from './index'

/** 获取考试列表 */
export function getExams() {
  return request.get('/api/exams')
}

/** 获取考试详情 */
export function getExamDetail(examId) {
  return request.get(`/api/exams/${examId}`)
}

/** 获取考试题目（旧接口，用于预览全部题库） */
export function getQuestions(examId) {
  return request.get(`/api/exams/${examId}/questions`)
}

/** 开始考试会话（触发随机抽题） */
export function startAttempt(examId, data) {
  return request.post(`/api/exams/${examId}/attempts`, data)
}

/** 获取会话中的题目（用户抽到的随机题目） */
export function getAttemptQuestions(attemptId) {
  return request.get(`/api/attempts/${attemptId}/questions`)
}

/** 提交会话答案 */
export function submitAttempt(attemptId, data) {
  return request.post(`/api/attempts/${attemptId}/submit`, data)
}
