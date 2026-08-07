<template>
  <div class="admin-layout">
    <div class="sidebar">
      <div class="logo">红色平台管理后台</div>
      <div class="menu">
        <router-link to="/index" class="menu-item">
          <span class="icon">📊</span>
          <span>数据统计</span>
        </router-link>
        <router-link to="/news" class="menu-item">
          <span class="icon">📰</span>
          <span>新闻管理</span>
        </router-link>
        <router-link to="/story" class="menu-item">
          <span class="icon">🏆</span>
          <span>故事管理</span>
        </router-link>
        <router-link to="/question" class="menu-item">
          <span class="icon">📝</span>
          <span>题库管理</span>
        </router-link>
        <router-link to="/message" class="menu-item">
          <span class="icon">💬</span>
          <span>留言管理</span>
        </router-link>
        <router-link to="/book" class="menu-item">
          <span class="icon">📚</span>
          <span>书籍管理</span>
        </router-link>
        <router-link to="/orders" class="menu-item">
          <span class="icon">🛒</span>
          <span>订单管理</span>
        </router-link>
        <router-link to="/users" class="menu-item">
          <span class="icon">👥</span>
          <span>用户管理</span>
        </router-link>
      </div>
      <div class="logout">
        <a href="#" @click.prevent="handleLogout">
          <span class="icon">🚪</span>
          <span>退出登录</span>
        </a>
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
      adminName: '管理员'
    }
  },
  computed: {
    currentTitle() {
      const titles = {
        '/index': '数据统计',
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
.sidebar {
  width: 230px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0,0,0,0.1);
}
.logo {
  padding: 25px 20px;
  font-size: 18px;
  font-weight: bold;
  background: rgba(0,0,0,0.2);
  text-align: center;
  letter-spacing: 2px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.menu { flex: 1; padding: 15px 10px; }
.menu-item {
  display: flex;
  align-items: center;
  padding: 13px 18px;
  color: #b8c5d6;
  text-decoration: none;
  border-radius: 8px;
  margin-bottom: 4px;
  transition: all 0.3s ease;
}
.menu-item:hover {
  background: rgba(220,20,60,0.15);
  color: #fff;
  transform: translateX(3px);
}
.menu-item.router-link-active {
  background: linear-gradient(135deg, rgba(220,20,60,0.35) 0%, rgba(139,0,0,0.35) 100%);
  color: #fff;
  border-left: 3px solid #DC143C;
  padding-left: 15px;
}
.menu-item .icon { margin-right: 12px; font-size: 18px; width: 24px; text-align: center; }
.logout {
  padding: 15px 20px;
  border-top: 1px solid rgba(255,255,255,0.08);
}
.logout a {
  color: #ff8a80;
  text-decoration: none;
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  background: rgba(220,20,60,0.1);
  justify-content: center;
}
.logout a:hover {
  background: rgba(220,20,60,0.25);
  color: #fff;
}
.logout .icon { margin-right: 8px; }
.main-content { flex: 1; display: flex; flex-direction: column; background: #f0f2f5; }
.header {
  padding: 16px 30px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.header .title { font-size: 20px; font-weight: bold; color: #2c3e50; }
.header .user { color: #666; font-size: 14px; }
.content { padding: 25px 30px; flex: 1; overflow-x: auto; }
</style>
