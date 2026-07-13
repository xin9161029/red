<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <div class="add-form">
      <h3>添加题目</h3>
      <form @submit.prevent="handleAdd">
        <div class="form-group">
          <label>试卷类型</label>
          <select v-model="question.quizType" required>
            <option value="1">毛泽东思想概论</option>
            <option value="2">党的建设与红船精神</option>
            <option value="3">长征精神与延安精神</option>
          </select>
        </div>
        <div class="form-group">
          <label>题目类型</label>
          <select v-model="question.type" required>
            <option value="1">单选题</option>
            <option value="2">多选题</option>
          </select>
        </div>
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
          <label>答案（多选请输入如：ABC）</label>
          <input v-model="question.answer" type="text" required placeholder="输入正确答案选项，如：A 或 ABC">
        </div>
        <div class="form-group">
          <label>分数</label>
          <input v-model="question.score" type="number" required value="10">
        </div>
        <button type="submit" class="btn">添加</button>
      </form>
    </div>
    <div class="init-btn">
      <button @click="initQuestions" class="btn btn-init">初始化题目数据</button>
    </div>
    <table>
      <thead>
        <tr><th>ID</th><th>试卷</th><th>题型</th><th>题目</th><th>选项A</th><th>选项B</th><th>选项C</th><th>选项D</th><th>答案</th><th>分数</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="q in page.list" :key="q.id">
          <td>{{ q.id }}</td>
          <td>{{ getQuizTypeName(q.quizType) }}</td>
          <td>{{ q.type === 1 ? '单选题' : '多选题' }}</td>
          <td>{{ q.content }}</td>
          <td>{{ q.optionA }}</td>
          <td>{{ q.optionB }}</td>
          <td>{{ q.optionC }}</td>
          <td>{{ q.optionD }}</td>
          <td>{{ q.answer }}</td>
          <td>{{ q.score }}</td>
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
</template>

<script>
import { authFetch } from '../auth'

export default {
  name: 'QuestionManage',
  data() {
    return {
      question: { type: '1', quizType: '1', question: '', optionA: '', optionB: '', optionC: '', optionD: '', answer: '', score: 10 },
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
        const res = await authFetch('/api/admin/question')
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
        const res = await authFetch('/api/admin/question', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          body: `action=add&content=${encodeURIComponent(this.question.question)}&optionA=${encodeURIComponent(this.question.optionA)}&optionB=${encodeURIComponent(this.question.optionB)}&optionC=${encodeURIComponent(this.question.optionC)}&optionD=${encodeURIComponent(this.question.optionD)}&answer=${this.question.answer}&score=${this.question.score}&type=${this.question.type}&quizType=${this.question.quizType}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '添加成功'
          this.question = { type: '1', question: '', optionA: '', optionB: '', optionC: '', optionD: '', answer: '', score: 10 }
          this.loadQuestions(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        this.error = '添加失败'
      }
    },
    async initQuestions() {
      if (!confirm('确定要初始化题目数据吗？这将清空现有数据！')) return
      try {
        const res = await authFetch('/api/admin/question/init')
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '初始化成功'
          this.loadQuestions(1)
        } else {
          this.error = data.message || '初始化失败'
        }
      } catch (error) {
        this.error = '初始化失败'
      }
    },
    editQuestion(q) {
      this.question = { ...q, type: String(q.type), score: q.score || 10 }
    },
    async deleteQuestion(id) {
      if (!confirm('确定删除该题目吗？')) return
      try {
        const res = await authFetch(`/api/admin/question?action=delete&id=${id}`, {
          method: 'POST'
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
    getQuizTypeName(quizType) {
      const names = {
        1: '毛泽东思想',
        2: '党的建设',
        3: '长征精神'
      }
      return names[quizType] || '未知'
    }
  }
}
</script>

<style scoped>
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
.btn-init { background: #3498db; margin-bottom: 20px; }
.btn-init:hover { background: #2980b9; }
.init-btn { margin-bottom: 20px; }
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
