<template>
  <div class="quiz-container">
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
        <div class="quiz-box">
          <h2>红色知识答题</h2>
          <form @submit.prevent="handleSubmit">
            <div v-for="(question, index) in questions" :key="question.id" class="question-item">
              <h3>{{ index + 1 }}. {{ question.content }}</h3>
              <div class="options">
                <label><input type="radio" :name="'question_' + question.id" value="A" required>A. {{ question.optionA }}</label>
                <label><input type="radio" :name="'question_' + question.id" value="B" required>B. {{ question.optionB }}</label>
                <label><input type="radio" :name="'question_' + question.id" value="C" required>C. {{ question.optionC }}</label>
                <label><input type="radio" :name="'question_' + question.id" value="D" required>D. {{ question.optionD }}</label>
              </div>
            </div>
            <button type="submit" class="btn">提交答案</button>
          </form>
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
  name: 'QuizPage',
  data() {
    return {
      questions: [],
      userInfo: {}
    }
  },
  mounted() {
    this.loadQuestions()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadQuestions() {
      try {
        const res = await fetch('/api/quiz', {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.questions = data.questions || []
      } catch (error) {
        console.error('加载题目失败', error)
      }
    },
    async handleSubmit() {
      const form = document.querySelector('form')
      const formData = new FormData(form)
      const params = new URLSearchParams()
      formData.forEach((value, key) => params.append(key, value))
      try {
        const res = await fetch('/api/quiz', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        const data = await res.json()
        if (data.success) {
          localStorage.setItem('quizResult', JSON.stringify({ 
            score: '得分：' + data.totalScore + '分', 
            info: '正确：' + data.correctCount + '/' + data.totalCount + ' 题' 
          }))
          this.$router.push('/quiz/result')
        }
      } catch (error) {
        console.error('提交答案失败', error)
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
.quiz-container { min-height: 100vh; background: #f5f5f5; }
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
.quiz-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.quiz-box h2 { color: #c0392b; margin-bottom: 30px; text-align: center; }
.question-item { margin-bottom: 30px; padding: 20px; background: #f9f9f9; border-radius: 8px; }
.question-item h3 { color: #333; margin-bottom: 15px; }
.options { display: flex; flex-direction: column; }
.options label { margin-bottom: 10px; padding: 10px; cursor: pointer; border-radius: 5px; transition: background 0.3s; }
.options label:hover { background: #ffebee; }
.options input[type="radio"] { margin-right: 10px; }
.btn { width: 100%; padding: 12px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 20px; }
.btn:hover { background: #a93226; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>