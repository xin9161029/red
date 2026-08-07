<template>
  <div class="password-container">
    <div class="header">
      <div class="container">
        <div class="logo">红色精神传承与学习平台</div>
        <div class="nav">
          <router-link to="/index">首页</router-link>
          <router-link to="/news">红色新闻</router-link>
          <router-link to="/story">英雄故事</router-link>
          <router-link to="/quiz">知识答题</router-link>
          <router-link to="/message">学习心得</router-link>
          <router-link to="/book">红色商城</router-link>
        </div>
        <div class="user-info">
          <span>欢迎, {{ userInfo.realname || userInfo.username }}</span>
          <router-link to="/profile">个人中心</router-link>
          <a href="#" @click="handleLogout">退出登录</a>
        </div>
      </div>
    </div>
    <div class="main">
      <div class="container">
        <div class="password-box">
          <h2>修改密码</h2>
          <div v-if="success" class="success">{{ success }}</div>
          <div v-if="error" class="error">{{ error }}</div>
          <form @submit.prevent="handleChange">
            <div class="form-group">
              <label>原密码</label>
              <input v-model="oldPassword" type="password" required>
            </div>
            <div class="form-group">
              <label>新密码</label>
              <input v-model="newPassword" type="password" required>
            </div>
            <button type="submit" class="btn">修改密码</button>
            <router-link to="/profile" class="back">返回个人中心</router-link>
          </form>
        </div>
      </div>
    </div>
    <div class="footer">
      <div class="container">
        <p>红色精神传承与学习平台 © 2026</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChangePassword',
  data() {
    return {
      oldPassword: '',
      newPassword: '',
      success: '',
      error: '',
      userInfo: {}
    }
  },
  mounted() {
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async handleChange() {
      try {
        const res = await fetch('/api/user?action=changePassword', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `oldPassword=${encodeURIComponent(this.oldPassword)}&newPassword=${encodeURIComponent(this.newPassword)}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message
        } else {
          this.error = data.message || '原密码错误'
        }
      } catch (error) {
        this.error = '密码修改失败'
      }
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.password-container { min-height: 100vh; background: #f5f5f5; }
.header { background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); padding: 15px 0; color: #fff; }
.container { width: 1200px; margin: 0 auto; }
.header .container { display: flex; justify-content: space-between; align-items: center; }
.logo { font-size: 24px; font-weight: bold; }
.nav { display: flex; gap: 30px; }
.nav a { color: #fff; text-decoration: none; font-size: 16px; }
.nav a:hover { color: #ffd700; }
.user-info { display: flex; align-items: center; gap: 15px; }
.user-info a { color: #fff; text-decoration: none; }
.main { padding: 30px 0; }
.password-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); width: 500px; margin: 0 auto; }
.password-box h2 { color: #c0392b; margin-bottom: 30px; text-align: center; }
.success { color: #27ae60; text-align: center; margin-bottom: 15px; }
.error { color: #c0392b; text-align: center; margin-bottom: 15px; }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 8px; font-weight: bold; }
.form-group input { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.form-group input:focus { outline: none; border-color: #c0392b; }
.btn { width: 100%; padding: 12px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 10px; }
.btn:hover { background: #a93226; }
.back { display: block; text-align: center; color: #c0392b; text-decoration: none; margin-top: 15px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>