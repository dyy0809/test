import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'ExamList',
    component: () => import('../views/ExamList.vue')
  },
  {
    path: '/exam/:examId',
    name: 'ExamTaking',
    component: () => import('../views/ExamTaking.vue')
  },
  {
    path: '/result/:submissionId',
    name: 'ExamResult',
    component: () => import('../views/ExamResult.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
