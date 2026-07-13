<template>
  <div class="admin-layout">
    <div class="sidebar">
      <div class="logo">红色平台管理后台</div>
      <div class="menu">
        <router-link to="/" class="menu-item" @click="activeMenu = 'index'">
          <span class="icon">📊</span>
          <span>数据统计</span>
        </router-link>
        <router-link to="/news" class="menu-item" @click="activeMenu = 'news'">
          <span class="icon">📰</span>
          <span>新闻管理</span>
        </router-link>
        <router-link to="/story" class="menu-item" @click="activeMenu = 'story'">
          <span class="icon">🏆</span>
          <span>故事管理</span>
        </router-link>
        <router-link to="/question" class="menu-item" @click="activeMenu = 'question'">
          <span class="icon">📝</span>
          <span>题库管理</span>
        </router-link>
        <router-link to="/message" class="menu-item" @click="activeMenu = 'message'">
          <span class="icon">💬</span>
          <span>留言管理</span>
        </router-link>
        <router-link to="/book" class="menu-item" @click="activeMenu = 'book'">
          <span class="icon">📚</span>
          <span>书籍管理</span>
        </router-link>
        <router-link to="/orders" class="menu-item" @click="activeMenu = 'orders'">
          <span class="icon">🛒</span>
          <span>订单管理</span>
        </router-link>
        <router-link to="/users" class="menu-item" @click="activeMenu = 'users'">
          <span class="icon">👥</span>
          <span>用户管理</span>
        </router-link>
      </div>
      <div class="logout">
        <a href="#" @click="handleLogout">退出登录</a>
      </div>
    </div>
    <div class="main-content">
      <div class="header">
        <span class="title">{{ currentTitle }}</span>
        <div class="user">欢迎, {{ adminName }}</div>
      </div>
      <div class="content">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdminLayout',
  data() {
    return {
      activeMenu: 'index',
      adminName: '管理员'
    }
  },
  computed: {
    currentTitle() {
      const titles = {
        '/': '数据统计',
        '/news': '新闻管理',
        '/story': '故事管理',
        '/question': '题库管理',
        '/message': '留言管理',
        '/book': '书籍管理',
        '/orders': '订单管理',
        '/users': '用户管理'
      }
      return titles[this.$route.path] || '管理后台'
    }
  },
  mounted() {
    const admin = localStorage.getItem('admin')
    if (admin) {
      const data = JSON.parse(admin)
      this.adminName = data.username || '管理员'
    }
  },
  methods: {
    async handleLogout() {
      try {
        await fetch('/api/admin/login?action=logout', {
          method: 'GET',
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
      } catch (error) {
        console.error('退出登录失败', error)
      } finally {
        localStorage.removeItem('admin')
        localStorage.removeItem('adminToken')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.sidebar { width: 220px; background: #2c3e50; color: #fff; display: flex; flex-direction: column; }
.logo { padding: 20px; font-size: 18px; font-weight: bold; background: #1a252f; text-align: center; }
.menu { flex: 1; padding: 10px 0; }
.menu-item { display: flex; align-items: center; padding: 12px 20px; color: #fff; text-decoration: none; }
.menu-item:hover { background: #34495e; }
.menu-item .icon { margin-right: 10px; font-size: 18px; }
.logout { padding: 15px 20px; border-top: 1px solid #34495e; }
.logout a { color: #fff; text-decoration: none; }
.logout a:hover { color: #e74c3c; }
.main-content { flex: 1; display: flex; flex-direction: column; background: #f5f5f5; }
.header { padding: 15px 20px; background: #fff; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #ddd; }
.header .title { font-size: 20px; font-weight: bold; color: #2c3e50; }
.header .user { color: #666; }
.content { padding: 20px; }
</style>