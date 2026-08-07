import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'AdminLogin', component: () => import('../components/AdminLogin.vue') },
  {
    path: '/',
    component: () => import('../components/AdminLayout.vue'),
    redirect: '/index',
    children: [
      { path: 'index', name: 'AdminIndex', component: () => import('../components/AdminIndex.vue') },
      { path: 'users', name: 'UserManage', component: () => import('../components/UserManage.vue') },
      { path: 'news', name: 'NewsManage', component: () => import('../components/NewsManage.vue') },
      { path: 'story', name: 'StoryManage', component: () => import('../components/StoryManage.vue') },
      { path: 'message', name: 'MessageManage', component: () => import('../components/MessageManage.vue') },
      { path: 'book', name: 'BookManage', component: () => import('../components/BookManage.vue') },
      { path: 'orders', name: 'OrderManage', component: () => import('../components/OrderManage.vue') },
      { path: 'question', name: 'QuestionManage', component: () => import('../components/QuestionManage.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  console.log('router guard: from.path=', from.path, 'to.path=', to.path)
  if (to.path !== '/login') {
    const admin = localStorage.getItem('admin')
    if (!admin) {
      next('/login')
      return
    }
  }
  next()
})

export default router
