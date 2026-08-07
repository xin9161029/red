<template>
  <div class="message-container">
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
        <div class="message-box">
          <h2>学习心得</h2>
          <div class="message-form">
            <form @submit.prevent="handleSubmit">
              <textarea v-model="content" placeholder="分享你的学习心得..." required></textarea>
              <button type="submit" class="btn">发表心得</button>
            </form>
          </div>
          <div v-if="success" class="success">{{ success }}</div>
          <div v-if="error" class="error">{{ error }}</div>
          <div class="message-list">
            <div v-for="msg in page.list" :key="msg.id" class="message-item">
              <div class="username">{{ msg.username }}</div>
              <div class="msg-content">{{ msg.content }}</div>
              <div class="time">{{ formatTime(msg.createTime) }}</div>
            </div>
          </div>
          <div class="pagination">
            <button v-if="page.hasPreviousPage" @click="changePage(page.currentPage - 1)">上一页</button>
            <span v-for="i in page.totalPage" :key="i" :class="{ active: i === page.currentPage }" @click="changePage(i)">{{ i }}</span>
            <button v-if="page.hasNextPage" @click="changePage(page.currentPage + 1)">下一页</button>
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
  name: 'MessageBoard',
  data() {
    return {
      content: '',
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: '',
      userInfo: {}
    }
  },
  mounted() {
    this.loadMessages(1)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadMessages(pageNum) {
      try {
        const res = await fetch(`/api/message?pageNum=${pageNum}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.page = data.page || { list: [], totalPage: 1, currentPage: pageNum }
      } catch (error) {
        console.error('加载留言失败', error)
      }
    },
    async handleSubmit() {
      try {
        const res = await fetch('/api/message', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `content=${encodeURIComponent(this.content)}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message
        } else {
          this.error = data.message || '留言提交失败'
        }
        this.content = ''
        this.loadMessages(1)
      } catch (error) {
        this.error = '留言提交失败'
      }
    },
    changePage(pageNum) {
      this.loadMessages(pageNum)
    },
    formatTime(time) {
      return time || ''
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.message-container { min-height: 100vh; background: #f5f5f5; }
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
.message-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.message-box h2 { color: #c0392b; margin-bottom: 30px; }
.message-form textarea { width: 100%; height: 150px; padding: 15px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; resize: none; }
.message-form textarea:focus { outline: none; border-color: #c0392b; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 15px; }
.btn:hover { background: #a93226; }
.success { color: #27ae60; margin: 15px 0; }
.error { color: #c0392b; margin: 15px 0; }
.message-list { border-top: 1px solid #ddd; padding-top: 20px; }
.message-item { padding: 20px; background: #f9f9f9; border-radius: 8px; margin-bottom: 15px; }
.username { color: #c0392b; font-weight: bold; margin-bottom: 10px; }
.msg-content { color: #333; line-height: 1.6; }
.time { color: #999; font-size: 12px; margin-top: 10px; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>