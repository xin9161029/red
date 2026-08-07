<template>
  <div class="profile-container">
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
        <div class="profile-box">
          <h2>个人中心</h2>
          <div v-if="success" class="success">{{ success }}</div>
          <div v-if="error" class="error">{{ error }}</div>
          <form @submit.prevent="handleUpdate">
            <div class="form-group">
              <label>用户名</label>
              <input v-model="user.username" type="text" readonly>
            </div>
            <div class="form-group">
              <label>真实姓名</label>
              <input v-model="user.realname" type="text" required>
            </div>
            <div class="form-group">
              <label>手机号</label>
              <input v-model="user.phone" type="tel">
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input v-model="user.email" type="email">
            </div>
            <button type="submit" class="btn">保存修改</button>
          </form>
          <div class="links">
            <router-link to="/changepassword">修改密码</router-link>
            <router-link to="/quiz/history">查看答题记录</router-link>
            <router-link to="/order">查看订单</router-link>
          </div>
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
  name: 'UserProfile',
  data() {
    return {
      user: { username: '', realname: '', phone: '', email: '' },
      success: '',
      error: '',
      userInfo: {}
    }
  },
  mounted() {
    this.loadProfile()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadProfile() {
      try {
        const res = await fetch('/api/user?action=profile', {
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        this.user = data.data || { username: '', realname: '', phone: '', email: '' }
      } catch (error) {
        console.error('加载个人信息失败', error)
      }
    },
    async handleUpdate() {
      try {
        const res = await fetch('/api/user?action=update', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `username=${encodeURIComponent(this.user.username)}&realname=${encodeURIComponent(this.user.realname)}&phone=${encodeURIComponent(this.user.phone)}&email=${encodeURIComponent(this.user.email)}`,
          credentials: 'include'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message
        } else {
          this.error = data.message || '更新失败'
        }
      } catch (error) {
        this.error = '更新失败'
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
.profile-container { min-height: 100vh; background: #f5f5f5; }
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
.profile-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.profile-box h2 { color: #c0392b; margin-bottom: 30px; }
.success { color: #27ae60; margin-bottom: 15px; }
.error { color: #c0392b; margin-bottom: 15px; }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 8px; font-weight: bold; }
.form-group input { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.form-group input:focus { outline: none; border-color: #c0392b; }
.btn { width: 100%; padding: 12px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 10px; }
.btn:hover { background: #a93226; }
.links { margin-top: 20px; }
.links a { display: block; color: #c0392b; text-decoration: none; margin-bottom: 10px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>