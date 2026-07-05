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
      <div class="header">题库管理</div>
      <div class="content">
        <div v-if="success" class="success">{{ success }}</div>
        <div v-if="error" class="error">{{ error }}</div>
        <div class="add-form">
          <h3>添加题目</h3>
          <form @submit.prevent="handleAdd">
            <div class="form-group">
              <label>题目</label>
              <input v-model="question.question" type="text" required>
            </div>
            <div class="form-group">
              <label>选项A</label>
              <input v-model="question.optionA" type="text" required>
            </div>
            <div class="form-group">
              <label>选项B</label>
              <input v-model="question.optionB" type="text" required>
            </div>
            <div class="form-group">
              <label>选项C</label>
              <input v-model="question.optionC" type="text" required>
            </div>
            <div class="form-group">
              <label>选项D</label>
              <input v-model="question.optionD" type="text" required>
            </div>
            <div class="form-group">
              <label>答案</label>
              <select v-model="question.answer" required>
                <option value="A">A</option>
                <option value="B">B</option>
                <option value="C">C</option>
                <option value="D">D</option>
              </select>
            </div>
            <button type="submit" class="btn">添加</button>
          </form>
        </div>
        <table>
          <thead>
            <tr><th>ID</th><th>题目</th><th>选项A</th><th>选项B</th><th>选项C</th><th>选项D</th><th>答案</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="q in page.list" :key="q.id">
              <td>{{ q.id }}</td>
              <td>{{ q.question }}</td>
              <td>{{ q.optionA }}</td>
              <td>{{ q.optionB }}</td>
              <td>{{ q.optionC }}</td>
              <td>{{ q.optionD }}</td>
              <td>{{ q.answer }}</td>
              <td>
                <button @click="editQuestion(q)">编辑</button>
                <button @click="deleteQuestion(q.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="pagination">
          <button v-if="page.hasPreviousPage" @click="changePage(page.currentPage - 1)">上一页</button>
          <span v-for="i in page.totalPage" :key="i" :class="{ active: i === page.currentPage }" @click="changePage(i)">{{ i }}</span>
          <button v-if="page.hasNextPage" @click="changePage(page.currentPage + 1)">下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'QuestionManage',
  data() {
    return {
      question: { question: '', optionA: '', optionB: '', optionC: '', optionD: '', answer: 'A' },
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadQuestions(1)
  },
  methods: {
    async loadQuestions(pageNum) {
      try {
        const res = await fetch('/api/admin/question', {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.list || [], 
            totalPage: 1, 
            currentPage: pageNum 
          }
        }
      } catch (error) {
        console.error('加载题目失败', error)
      }
    },
    async handleAdd() {
      try {
        const res = await fetch('/api/admin/question', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `action=add&content=${encodeURIComponent(this.question.question)}&optionA=${encodeURIComponent(this.question.optionA)}&optionB=${encodeURIComponent(this.question.optionB)}&optionC=${encodeURIComponent(this.question.optionC)}&optionD=${encodeURIComponent(this.question.optionD)}&answer=${this.question.answer}&score=10`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '添加成功'
          this.question = { question: '', optionA: '', optionB: '', optionC: '', optionD: '', answer: 'A' }
          this.loadQuestions(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        this.error = '添加失败'
      }
    },
    editQuestion(q) {
      this.question = { ...q }
    },
    async deleteQuestion(id) {
      if (!confirm('确定删除该题目吗？')) return
      try {
        const res = await fetch(`/api/admin/question?action=delete&id=${id}`, {
          method: 'POST',
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadQuestions(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadQuestions(pageNum)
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
.success { color: #27ae60; margin-bottom: 15px; }
.error { color: #c0392b; margin-bottom: 15px; }
.add-form { background: #fff; padding: 30px; border-radius: 10px; margin-bottom: 30px; }
.add-form h3 { margin-bottom: 20px; }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 8px; font-weight: bold; }
.form-group input, .form-group select { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; }
.btn:hover { background: #a93226; }
table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 10px; }
th, td { padding: 12px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; }
td button { padding: 5px 15px; background: #3498db; color: #fff; border: none; border-radius: 3px; cursor: pointer; margin-right: 5px; }
td button:last-child { background: #e74c3c; }
td button:hover { opacity: 0.8; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
</style>