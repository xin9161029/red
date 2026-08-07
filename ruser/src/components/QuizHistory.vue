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
          
          <div class="score-section">
            <div class="total-score-card">
              <div class="score-icon">🏆</div>
              <div class="score-info">
                <div class="score-label">累计学习积分</div>
                <div class="score-value">{{ totalScore }}</div>
              </div>
            </div>
            
            <div class="quiz-scores">
              <div v-for="type in quizTypes" :key="type.id" class="quiz-score-card">
                <div class="quiz-icon">{{ getQuizIcon(type.id) }}</div>
                <div class="quiz-info">
                  <div class="quiz-name">{{ type.name }}</div>
                  <div class="quiz-score">最新得分：{{ quizScores[type.id] || 0 }}分</div>
                </div>
              </div>
            </div>
          </div>

          <div v-for="(typeRecords, quizType) in groupedRecords" :key="quizType" class="record-group">
            <div class="group-header">
              <span class="group-icon">{{ getQuizIcon(quizType) }}</span>
              <span class="group-title">{{ getQuizTypeName(quizType) }}</span>
              <span class="group-count">共 {{ typeRecords.length }} 条记录</span>
            </div>
            <table>
              <thead>
                <tr><th>题目序号</th><th>你的答案</th><th>是否正确</th><th>得分</th><th>答题时间</th></tr>
              </thead>
              <tbody>
                <tr v-for="(record, index) in typeRecords" :key="record.id">
                  <td class="question-number">{{ index + 1 }}</td>
                  <td>{{ record.userAnswer }}</td>
                  <td :class="['correct-status', record.isCorrect === 1 ? 'correct' : 'wrong']">
                    {{ record.isCorrect === 1 ? '正确' : '错误' }}
                  </td>
                  <td>{{ record.score }}</td>
                  <td>{{ formatTime(record.createTime) }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div v-if="records.length === 0" class="empty-message">暂无答题记录</div>
          
          <button class="btn" @click="$router.push('/quiz')">开始答题</button>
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
  name: 'QuizHistory',
  data() {
    return {
      records: [],
      totalScore: 0,
      quizScores: {},
      quizTypes: [],
      userInfo: {}
    }
  },
  computed: {
    groupedRecords() {
      const groups = {}
      this.records.forEach(record => {
        const quizType = record.quizType || 1
        if (!groups[quizType]) {
          groups[quizType] = []
        }
        groups[quizType].push(record)
      })
      return groups
    }
  },
  mounted() {
    this.initData()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async initData() {
      await this.loadQuizTypes()
      await this.loadHistory()
    },
    async loadQuizTypes() {
      try {
        const res = await fetch('/api/quiz?action=types', {
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        if (data.success && data.types) {
          this.quizTypes = data.types
        } else {
          this.quizTypes = [
            { id: 1, name: '毛泽东思想概论', desc: '' },
            { id: 2, name: '党的建设与红船精神', desc: '' },
            { id: 3, name: '长征精神与延安精神', desc: '' }
          ]
        }
      } catch (error) {
        console.error('加载试卷类型失败', error)
        this.quizTypes = [
          { id: 1, name: '毛泽东思想概论', desc: '' },
          { id: 2, name: '党的建设与红船精神', desc: '' },
          { id: 3, name: '长征精神与延安精神', desc: '' }
        ]
      }
    },
    async loadHistory() {
      try {
        const res = await fetch('/api/quiz?action=history', {
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        console.log('答题历史数据:', data)
        this.totalScore = data.totalScore || 0
        this.quizScores = {}
        this.quizTypes.forEach(type => {
          const scoreKey = 'score' + type.id
          this.quizScores[type.id] = data[scoreKey] !== undefined ? data[scoreKey] : 0
        })
        this.records = data.records || []
      } catch (error) {
        console.error('加载答题历史失败', error)
      }
    },
    formatTime(time) {
      return time || ''
    },
    getQuizTypeName(quizType) {
      const type = this.quizTypes.find(t => Number(t.id) === Number(quizType))
      return type ? type.name : '未知试卷'
    },
    getQuizIcon(quizType) {
      const icons = ['📚', '🚢', '🏔️', '🎯', '📖', '⭐', '🔥', '💪']
      const index = (quizType - 1) % icons.length
      return icons[index] || '📝'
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
.history-box h2 { color: #c0392b; margin-bottom: 30px; font-size: 24px; }

.score-section { margin-bottom: 30px; }
.total-score-card { display: flex; align-items: center; gap: 20px; padding: 25px; background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); border-radius: 15px; color: #fff; margin-bottom: 20px; }
.total-score-card .score-icon { font-size: 48px; }
.total-score-card .score-info { flex: 1; }
.total-score-card .score-label { font-size: 16px; opacity: 0.9; }
.total-score-card .score-value { font-size: 42px; font-weight: bold; }

.quiz-scores { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; }
.quiz-score-card { display: flex; align-items: center; gap: 15px; padding: 20px; background: #f9f9f9; border-radius: 10px; border: 2px solid #eee; }
.quiz-score-card:hover { border-color: #c0392b; }
.quiz-score-card .quiz-icon { font-size: 32px; }
.quiz-score-card .quiz-info { flex: 1; }
.quiz-score-card .quiz-name { font-size: 15px; color: #333; font-weight: 500; }
.quiz-score-card .quiz-score { font-size: 18px; color: #c0392b; font-weight: bold; margin-top: 5px; }

.record-group { margin-bottom: 30px; }
.group-header { display: flex; align-items: center; gap: 10px; padding: 15px 20px; background: #f9f9f9; border-radius: 8px; margin-bottom: 15px; }
.group-icon { font-size: 24px; }
.group-title { font-size: 18px; font-weight: 600; color: #333; }
.group-count { font-size: 14px; color: #666; margin-left: auto; }

table { width: 100%; border-collapse: collapse; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; color: #333; font-weight: 600; }
.question-number { font-weight: bold; color: #c0392b; font-size: 16px; }
.correct-status { font-weight: bold; }
.correct-status.correct { color: #27ae60; }
.correct-status.wrong { color: #e74c3c; }

.empty-message { text-align: center; color: #999; padding: 40px; font-size: 16px; }

.btn { padding: 14px 40px; background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); color: #fff; border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer; margin-top: 20px; transition: all 0.3s; }
.btn:hover { transform: translateY(-2px); box-shadow: 0 4px 15px rgba(192,57,43,0.3); }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>