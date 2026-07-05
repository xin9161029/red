<template>
  <div class="admin-container">
    <div class="sidebar">
      <div class="logo">管理后台</div>
      <div class="menu">
        <router-link to="/user">用户管理</router-link>
        <router-link to="/news">新闻管理</router-link>
        <router-link to="/story">故事管理</router-link>
        <router-link to="/message">留言管理</router-link>
        <router-link to="/book">书籍管理</router-link>
        <router-link to="/order">订单管理</router-link>
        <router-link to="/question">题库管理</router-link>
      </div>
      <a href="#" @click="handleLogout" class="logout">退出登录</a>
    </div>
    <div class="main">
      <div class="header">欢迎, {{ adminInfo.username }}</div>
      <div class="content">
        <h2>管理面板</h2>
        <div class="stats">
          <div class="stat-item">
            <div class="number">{{ stats.userCount }}</div>
            <div class="label">用户总数</div>
          </div>
          <div class="stat-item">
            <div class="number">{{ stats.newsCount }}</div>
            <div class="label">新闻总数</div>
          </div>
          <div class="stat-item">
            <div class="number">{{ stats.storyCount }}</div>
            <div class="label">故事总数</div>
          </div>
          <div class="stat-item">
            <div class="number">{{ stats.orderCount }}</div>
            <div class="label">订单总数</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdminIndex',
  data() {
    return {
      adminInfo: {},
      stats: { userCount: 0, newsCount: 0, storyCount: 0, orderCount: 0 }
    }
  },
  mounted() {
    const admin = localStorage.getItem('admin')
    if (admin) this.adminInfo = JSON.parse(admin)
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await fetch('/api/admin?action=stats', {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success && data.data) {
          this.stats.userCount = data.data.userCount || 0
          this.stats.newsCount = data.data.newsCount || 0
          this.stats.storyCount = data.data.storyCount || 0
          this.stats.orderCount = data.data.orderCount || 0
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    },
    handleLogout() {
      localStorage.removeItem('admin')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.admin-container { display: flex; min-height: 100vh; }
.sidebar { width: 250px; background: #2c3e50; color: #fff; padding: 20px; }
.logo { font-size: 24px; font-weight: bold; margin-bottom: 30px; text-align: center; }
.menu { display: flex; flex-direction: column; gap: 10px; }
.menu a { padding: 15px; background: #34495e; border-radius: 5px; text-decoration: none; color: #fff; }
.menu a:hover { background: #c0392b; }
.logout { display: block; margin-top: 50px; text-align: center; color: #fff; text-decoration: none; padding: 15px; background: #e74c3c; border-radius: 5px; }
.main { flex: 1; background: #f5f5f5; }
.header { background: #fff; padding: 20px 30px; font-size: 18px; font-weight: bold; }
.content { padding: 30px; }
.content h2 { margin-bottom: 30px; }
.stats { display: flex; gap: 30px; }
.stat-item { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); width: 25%; text-align: center; }
.number { font-size: 48px; font-weight: bold; color: #c0392b; margin-bottom: 10px; }
.label { color: #666; }
</style>