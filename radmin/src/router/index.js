import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'AdminLogin', component: () => import('../components/AdminLogin.vue') },
  { path: '/index', name: 'AdminIndex', component: () => import('../components/AdminIndex.vue') },
  { path: '/user', name: 'UserManage', component: () => import('../components/UserManage.vue') },
  { path: '/news', name: 'NewsManage', component: () => import('../components/NewsManage.vue') },
  { path: '/story', name: 'StoryManage', component: () => import('../components/StoryManage.vue') },
  { path: '/message', name: 'MessageManage', component: () => import('../components/MessageManage.vue') },
  { path: '/book', name: 'BookManage', component: () => import('../components/BookManage.vue') },
  { path: '/order', name: 'OrderManage', component: () => import('../components/OrderManage.vue') },
  { path: '/question', name: 'QuestionManage', component: () => import('../components/QuestionManage.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const admin = localStorage.getItem('admin')
  if (to.path !== '/login' && !admin) {
    next('/login')
  } else {
    next()
  }
})

export default router