import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
    {
        path: '/login',
        name: '登录',
        component: () => import('./components/AdminLogin.vue')
    },
    {
        path: '/',
        name: '首页',
        component: () => import('./components/AdminLayout.vue'),
        redirect: '/index',
        children: [
            {
                path: 'index',
                name: '数据统计',
                component: () => import('./components/AdminIndex.vue')
            },
            {
                path: 'news',
                name: '新闻管理',
                component: () => import('./components/NewsManage.vue')
            },
            {
                path: 'story',
                name: '故事管理',
                component: () => import('./components/StoryManage.vue')
            },
            {
                path: 'question',
                name: '题库管理',
                component: () => import('./components/QuestionManage.vue')
            },
            {
                path: 'message',
                name: '留言管理',
                component: () => import('./components/MessageManage.vue')
            },
            {
                path: 'book',
                name: '书籍管理',
                component: () => import('./components/BookManage.vue')
            },
            {
                path: 'orders',
                name: '订单管理',
                component: () => import('./components/OrderManage.vue')
            },
            {
                path: 'users',
                name: '用户管理',
                component: () => import('./components/UserManage.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

router.beforeEach((to) => {
    if (to.path !== '/login') {
        const token = localStorage.getItem('adminToken')
        if (!token) {
            return '/login'
        }
    }
})

export default router