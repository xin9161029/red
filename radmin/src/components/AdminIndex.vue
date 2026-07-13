<template>
  <div class="admin-container">
    <div class="sidebar">
      <div class="logo-section">
        <div class="logo-icon">⚙️</div>
        <div class="logo-text">管理后台</div>
      </div>
      <div class="menu">
        <router-link to="/user" class="menu-item">
          <span class="menu-icon">👥</span>
          <span class="menu-text">用户管理</span>
        </router-link>
        <router-link to="/news" class="menu-item">
          <span class="menu-icon">📰</span>
          <span class="menu-text">新闻管理</span>
        </router-link>
        <router-link to="/story" class="menu-item">
          <span class="menu-icon">📖</span>
          <span class="menu-text">故事管理</span>
        </router-link>
        <router-link to="/message" class="menu-item">
          <span class="menu-icon">💬</span>
          <span class="menu-text">留言管理</span>
        </router-link>
        <router-link to="/book" class="menu-item">
          <span class="menu-icon">📚</span>
          <span class="menu-text">书籍管理</span>
        </router-link>
        <router-link to="/order" class="menu-item">
          <span class="menu-icon">📦</span>
          <span class="menu-text">订单管理</span>
        </router-link>
        <router-link to="/question" class="menu-item">
          <span class="menu-icon">❓</span>
          <span class="menu-text">题库管理</span>
        </router-link>
      </div>
      <div class="logout-section">
        <a href="#" @click="handleLogout" class="logout">
          <span class="logout-icon">🚪</span>
          <span class="logout-text">退出登录</span>
        </a>
      </div>
    </div>
    <div class="main">
      <div class="header">
        <div class="header-left">
          <span class="welcome-text">欢迎回来</span>
          <span class="username">{{ adminInfo.username }}</span>
        </div>
        <div class="header-right">
          <span class="current-time">{{ currentTime }}</span>
        </div>
      </div>
      <div class="content">
        <div class="page-header">
          <h2>管理面板</h2>
          <p class="page-subtitle">实时数据概览</p>
        </div>
        <div class="stats">
          <div class="stat-item">
            <div class="stat-icon user-icon">👥</div>
            <div class="stat-info">
              <div class="number">{{ stats.userCount }}</div>
              <div class="label">用户总数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon news-icon">📰</div>
            <div class="stat-info">
              <div class="number">{{ stats.newsCount }}</div>
              <div class="label">新闻总数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon story-icon">📖</div>
            <div class="stat-info">
              <div class="number">{{ stats.storyCount }}</div>
              <div class="label">故事总数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon order-icon">📦</div>
            <div class="stat-info">
              <div class="number">{{ stats.orderCount }}</div>
              <div class="label">订单总数</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { authFetch } from '../auth'

export default {
  name: 'AdminIndex',
  data() {
    return {
      adminInfo: {},
      stats: { userCount: 0, newsCount: 0, storyCount: 0, orderCount: 0 },
      currentTime: ''
    }
  },
  mounted() {
    const admin = localStorage.getItem('admin')
    if (admin) this.adminInfo = JSON.parse(admin)
    this.loadStats()
    this.updateTime()
    setInterval(() => this.updateTime(), 1000)
  },
  methods: {
    updateTime() {
      const now = new Date()
      this.currentTime = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },

    async loadStats() {
      try {
        const res = await authFetch('/api/admin?action=stats')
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
      const token = localStorage.getItem('adminToken')
      if (token) {
        authFetch(`/api/admin/login?action=logout&token=${token}`)
      }
      localStorage.removeItem('admin')
      localStorage.removeItem('adminToken')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.admin-container {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}
.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0,0,0,0.1);
}
.logo-section {
  padding: 30px 20px;
  text-align: center;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.logo-icon {
  font-size: 40px;
  margin-bottom: 10px;
}
.logo-text {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 3px;
  color: #fff;
}
.menu {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  background: rgba(255,255,255,0.05);
  border-radius: 10px;
  text-decoration: none;
  color: #b8c5d6;
  transition: all 0.3s ease;
}
.menu-item:hover {
  background: rgba(220,20,60,0.2);
  color: #fff;
  transform: translateX(5px);
}
.menu-item.router-link-active {
  background: linear-gradient(135deg, rgba(220,20,60,0.3) 0%, rgba(139,0,0,0.3) 100%);
  color: #fff;
  border-left: 3px solid #DC143C;
}
.menu-icon {
  font-size: 18px;
  width: 28px;
  text-align: center;
}
.menu-text {
  font-size: 15px;
  font-weight: 500;
}
.logout-section {
  padding: 20px;
  border-top: 1px solid rgba(255,255,255,0.1);
}
.logout {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px;
  background: rgba(220,20,60,0.2);
  border-radius: 10px;
  text-decoration: none;
  color: #ff6b6b;
  transition: all 0.3s ease;
}
.logout:hover {
  background: rgba(220,20,60,0.4);
  color: #fff;
}
.logout-icon {
  font-size: 16px;
}
.logout-text {
  font-size: 14px;
  font-weight: 500;
}
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.header {
  background: #fff;
  padding: 20px 35px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}
.welcome-text {
  font-size: 14px;
  color: #666;
}
.username {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.header-right {
  display: flex;
  align-items: center;
}
.current-time {
  font-size: 14px;
  color: #666;
  padding: 8px 16px;
  background: #f5f5f5;
  border-radius: 20px;
}
.content {
  flex: 1;
  padding: 35px;
}
.page-header {
  margin-bottom: 35px;
}
.page-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}
.page-subtitle {
  font-size: 14px;
  color: #999;
  margin-top: 8px;
}
.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 25px;
}
.stat-item {
  background: #fff;
  padding: 25px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s ease;
}
.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.12);
}
.stat-icon {
  width: 55px;
  height: 55px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}
.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.news-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}
.story-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}
.order-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}
.stat-info {
  flex: 1;
}
.number {
  font-size: 36px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}
.label {
  font-size: 13px;
  color: #999;
  margin-top: 5px;
}
</style>