import request from './index'

/** 提交考试答案 */
export function submitExam(examId, data) {
  return request.post(`/api/exams/${examId}/submit`, data)
}

/** 查询成绩详情 */
export function getResult(submissionId) {
  return request.get(`/api/submissions/${submissionId}`)
}

/** 查询用户历史记录 */
export function getHistory(userName) {
  return request.get('/api/submissions', { params: { userName } })
}
