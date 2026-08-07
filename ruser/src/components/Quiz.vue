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
          
          <div class="quiz-select">
            <h3>选择试卷</h3>
            <div class="quiz-options">
              <div v-for="quiz in quizTypes" :key="quiz.id" 
                   :class="['quiz-card', { active: selectedQuiz === quiz.id }]"
                   @click="selectQuiz(quiz.id)">
                <div class="quiz-icon">{{ quiz.icon }}</div>
                <div class="quiz-info">
                  <h4>{{ quiz.name }}</h4>
                  <p>{{ quiz.desc }}</p>
                  <span class="quiz-count">{{ quiz.count }}道题</span>
                </div>
              </div>
            </div>
          </div>

          <form @submit.prevent="handleSubmit">
            <div v-for="(question, index) in questions" :key="question.id" class="question-item">
              <h3>{{ index + 1 }}. {{ question.content }} 
                <span :class="['type-tag', question.type === 1 ? 'single' : 'multi']">
                  {{ question.type === 1 ? '单选题' : '多选题' }}
                </span>
              </h3>
              <div class="options">
                <label :class="{ selected: isSelected(question.id, 'A') }">
                  <input type="checkbox" v-if="question.type === 2" 
                         :checked="isSelected(question.id, 'A')" 
                         @change="toggleOption(question.id, 'A')">
                  <input type="radio" v-else 
                         v-model="answers[question.id]" value="A">
                  A. {{ question.optionA }}
                </label>
                <label :class="{ selected: isSelected(question.id, 'B') }">
                  <input type="checkbox" v-if="question.type === 2" 
                         :checked="isSelected(question.id, 'B')" 
                         @change="toggleOption(question.id, 'B')">
                  <input type="radio" v-else 
                         v-model="answers[question.id]" value="B">
                  B. {{ question.optionB }}
                </label>
                <label :class="{ selected: isSelected(question.id, 'C') }">
                  <input type="checkbox" v-if="question.type === 2" 
                         :checked="isSelected(question.id, 'C')" 
                         @change="toggleOption(question.id, 'C')">
                  <input type="radio" v-else 
                         v-model="answers[question.id]" value="C">
                  C. {{ question.optionC }}
                </label>
                <label :class="{ selected: isSelected(question.id, 'D') }">
                  <input type="checkbox" v-if="question.type === 2" 
                         :checked="isSelected(question.id, 'D')" 
                         @change="toggleOption(question.id, 'D')">
                  <input type="radio" v-else 
                         v-model="answers[question.id]" value="D">
                  D. {{ question.optionD }}
                </label>
              </div>
            </div>
            <button type="submit" class="btn">提交答案</button>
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
  name: 'QuizPage',
  data() {
    return {
      questions: [],
      userInfo: {},
      answers: {},
      selectedQuiz: 1,
      quizTypes: [
        { id: 1, name: '毛泽东思想概论', desc: '探索社会主义建设道路的理论成果', icon: '📚', count: 5 },
        { id: 2, name: '党的建设与红船精神', desc: '中国共产党的基本理论与精神传承', icon: '🚢', count: 5 },
        { id: 3, name: '长征精神与延安精神', desc: '中国革命历史中的伟大精神', icon: '🏔️', count: 5 }
      ]
    }
  },
  mounted() {
    this.loadQuizTypes()
    this.loadQuestions()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadQuizTypes() {
      try {
        const res = await fetch('/api/quiz?action=types', {
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        if (data.success && data.types && data.types.length > 0) {
          this.quizTypes = data.types.map(t => ({
            id: t.id,
            name: t.name,
            desc: t.desc || '',
            icon: this.getIconForQuiz(t.id),
            count: t.count || 5
          }))
        } else {
          this.quizTypes = [
            { id: 1, name: '毛泽东思想概论', desc: '探索社会主义建设道路的理论成果', icon: '📚', count: 5 },
            { id: 2, name: '党的建设与红船精神', desc: '中国共产党的基本理论与精神传承', icon: '🚢', count: 5 },
            { id: 3, name: '长征精神与延安精神', desc: '中国革命历史中的伟大精神', icon: '🏔️', count: 5 }
          ]
        }
      } catch (error) {
        console.error('加载试卷类型失败', error)
        this.quizTypes = [
          { id: 1, name: '毛泽东思想概论', desc: '探索社会主义建设道路的理论成果', icon: '📚', count: 5 },
          { id: 2, name: '党的建设与红船精神', desc: '中国共产党的基本理论与精神传承', icon: '🚢', count: 5 },
          { id: 3, name: '长征精神与延安精神', desc: '中国革命历史中的伟大精神', icon: '🏔️', count: 5 }
        ]
      }
      if (this.quizTypes.length > 0) {
        this.selectedQuiz = this.quizTypes[0].id
      }
    },
    getIconForQuiz(id) {
      const icons = ['📚', '🚢', '🏔️', '⭐', '🔥', '💡', '🎯', '🌟']
      return icons[(id - 1) % icons.length]
    },
    selectQuiz(quizId) {
      this.selectedQuiz = quizId
      this.loadQuestions()
    },
    async loadQuestions() {
      try {
        const res = await fetch(`/api/quiz?quizType=${this.selectedQuiz}`, {
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        this.questions = data.questions || []
        this.questions.forEach(q => {
          this.answers[q.id] = ''
        })
      } catch (error) {
        console.error('加载题目失败', error)
      }
    },
    isSelected(questionId, option) {
      const answer = this.answers[questionId] || ''
      return answer.includes(option)
    },
    toggleOption(questionId, option) {
      let current = this.answers[questionId] || ''
      if (current.includes(option)) {
        current = current.replace(option, '')
      } else {
        current = (current + option).split('').sort().join('')
      }
      this.answers[questionId] = current
    },
    async handleSubmit() {
      const params = new URLSearchParams()
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        if (user.id) {
          params.append('userId', user.id.toString())
        }
      }
      params.append('quizType', this.selectedQuiz.toString())
      for (const question of this.questions) {
        params.append('question_' + question.id, this.answers[question.id] || '')
      }
      try {
        const res = await fetch('/api/quiz', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params,
          credentials: 'include'
        })
        const data = await res.json()
        if (data.success) {
          localStorage.setItem('quizResult', JSON.stringify({ 
            score: '得分：' + data.totalScore + '分', 
            info: '正确：' + data.correctCount + '/' + data.totalCount + ' 题',
            quizName: this.quizTypes.find(q => q.id === this.selectedQuiz)?.name
          }))
          this.$router.push('/quiz/result')
        } else {
          alert(data.message || '提交失败')
        }
      } catch (error) {
        console.error('提交答案失败', error)
        alert('提交失败，请稍后重试')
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

.quiz-select { margin-bottom: 30px; padding: 20px; background: #f9f9f9; border-radius: 10px; }
.quiz-select h3 { color: #333; margin-bottom: 20px; font-size: 18px; }
.quiz-options { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; }
.quiz-card { display: flex; align-items: center; gap: 15px; padding: 20px; background: #fff; border-radius: 10px; cursor: pointer; transition: all 0.3s; border: 2px solid #eee; }
.quiz-card:hover { border-color: #c0392b; transform: translateY(-3px); }
.quiz-card.active { border-color: #c0392b; background: #fff5f5; }
.quiz-icon { font-size: 36px; }
.quiz-info { flex: 1; }
.quiz-info h4 { color: #333; margin-bottom: 5px; font-size: 16px; }
.quiz-info p { color: #666; font-size: 13px; margin-bottom: 8px; }
.quiz-count { background: #c0392b; color: #fff; padding: 3px 8px; border-radius: 4px; font-size: 12px; }

.question-item { margin-bottom: 30px; padding: 25px; background: #f9f9f9; border-radius: 10px; }
.question-item h3 { color: #333; margin-bottom: 15px; font-size: 16px; }
.type-tag { margin-left: 10px; padding: 4px 10px; border-radius: 4px; font-size: 13px; font-weight: normal; }
.type-tag.single { background: #e3f2fd; color: #1976d2; }
.type-tag.multi { background: #fce4ec; color: #c2185b; }

.options { display: flex; flex-direction: column; }
.options label { margin-bottom: 12px; padding: 14px 18px; cursor: pointer; border-radius: 8px; transition: all 0.3s; border: 2px solid #eee; display: flex; align-items: center; }
.options label:hover { background: #fff5f5; border-color: #e74c3c; }
.options label.selected { background: #fff5f5; border-color: #e74c3c; }
.options input[type="radio"],
.options input[type="checkbox"] { margin-right: 14px; width: 18px; height: 18px; accent-color: #e74c3c; }

.btn { width: 100%; padding: 14px; background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); color: #fff; border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer; margin-top: 20px; transition: all 0.3s; }
.btn:hover { transform: translateY(-2px); box-shadow: 0 4px 15px rgba(192,57,43,0.3); }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>