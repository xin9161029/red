<template>
  <div class="history-container">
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
        <div class="history-box">
          <h2>答题历史</h2>
          <div class="total-score">累计得分：{{ totalScore }}分</div>
          <table>
            <thead>
              <tr><th>题目</th><th>你的答案</th><th>是否正确</th><th>得分</th><th>答题时间</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in records" :key="record.id">
                <td>{{ record.questionContent }}</td>
                <td>{{ record.userAnswer }}</td>
                <td>{{ record.isCorrect === 1 ? '正确' : '错误' }}</td>
                <td>{{ record.score }}</td>
                <td>{{ formatTime(record.createTime) }}</td>
              </tr>
              <tr v-if="records.length === 0"><td colspan="5">暂无答题记录</td></tr>
            </tbody>
          </table>
          <button class="btn" @click="$router.push('/quiz')">开始答题</button>
        </div>
      </div>
    </div>
    <div class="footer">
      <div class="container">
        <p>红色精神传承与学习平台 © 2024</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'QuizHistory',
  data() {
    return {
      records: [],
      totalScore: 0,
      userInfo: {}
    }
  },
  mounted() {
    this.loadHistory()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadHistory() {
      try {
        const res = await fetch('/api/quiz?action=history', {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.totalScore = data.totalScore || 0
        this.records = data.records || []
      } catch (error) {
        console.error('加载答题历史失败', error)
      }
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
.history-container { min-height: 100vh; background: #f5f5f5; }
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
.history-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.history-box h2 { color: #c0392b; margin-bottom: 20px; }
.total-score { font-size: 18px; color: #c0392b; margin-bottom: 20px; }
table { width: 100%; border-collapse: collapse; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; color: #333; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 20px; }
.btn:hover { background: #a93226; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>