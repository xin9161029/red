import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        redirect: '/index'
    },
    {
        path: '/index',
        name: 'Index',
        component: () => import('./components/Index.vue')
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('./components/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('./components/Register.vue')
    },
    {
        path: '/news',
        name: 'News',
        component: () => import('./components/News.vue')
    },
    {
        path: '/news/detail/:id',
        name: 'NewsDetail',
        component: () => import('./components/NewsDetail.vue')
    },
    {
        path: '/story',
        name: 'Story',
        component: () => import('./components/Story.vue')
    },
    {
        path: '/story/detail/:id',
        name: 'StoryDetail',
        component: () => import('./components/StoryDetail.vue')
    },
    {
        path: '/quiz',
        name: 'Quiz',
        component: () => import('./components/Quiz.vue')
    },
    {
        path: '/quiz/history',
        name: 'QuizHistory',
        component: () => import('./components/QuizHistory.vue')
    },
    {
        path: '/quiz/result',
        name: 'QuizResult',
        component: () => import('./components/QuizResult.vue')
    },
    {
        path: '/message',
        name: 'Message',
        component: () => import('./components/Message.vue')
    },
    {
        path: '/book',
        name: 'Book',
        component: () => import('./components/Book.vue')
    },
    {
        path: '/book/detail/:id',
        name: 'BookDetail',
        component: () => import('./components/BookDetail.vue')
    },
    {
        path: '/cart',
        name: 'Cart',
        component: () => import('./components/Cart.vue')
    },
    {
        path: '/order',
        name: 'Order',
        component: () => import('./components/Order.vue')
    },
    {
        path: '/profile',
        name: 'Profile',
        component: () => import('./components/Profile.vue')
    },
    {
        path: '/changepassword',
        name: 'ChangePassword',
        component: () => import('./components/ChangePassword.vue')
    }
]

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const user = localStorage.getItem('user')
    if (to.path !== '/login' && to.path !== '/register' && !user) {
        next('/login')
    } else {
        next()
    }
})

export default router