<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    
    <div class="ai-form">
      <h3>🤖 AI智能出题</h3>
      <form @submit.prevent="generateQuestions">
        <div class="form-group">
          <label>学习内容</label>
          <textarea v-model="aiForm.content" rows="6" required placeholder="请输入学习内容，如文章段落、知识点摘要等..."></textarea>
        </div>
        <div class="form-group">
          <label>试卷类型</label>
          <select v-model="aiForm.quizType" required>
            <option v-for="qt in quizTypes" :key="qt.id" :value="String(qt.id)">{{ qt.name }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>题目类型</label>
          <select v-model="aiForm.questionType" required>
            <option value="mixed">单选+多选</option>
            <option value="single">单选题</option>
            <option value="multiple">多选题</option>
          </select>
        </div>
        <div class="form-group">
          <label>题目数量</label>
          <input v-model="aiForm.count" type="number" min="1" max="10" value="5">
        </div>
        <button type="submit" class="btn btn-ai" :disabled="generating">
          <span v-if="generating" class="loading-spinner"></span>
          {{ generating ? '正在生成...' : '🚀 AI生成试题' }}
        </button>
      </form>
    </div>

    <div v-if="generatedQuestions.length > 0" class="generated-section">
      <h3>生成的试题（共{{ generatedQuestions.length }}道）</h3>
      <div class="save-options">
        <div class="save-option">
          <label>
            <input type="radio" v-model="saveMode" value="existing" checked>
            <span>保存到现有试卷</span>
          </label>
          <select v-model="selectedQuizType" :disabled="saveMode !== 'existing'" class="quiz-select">
            <option v-for="qt in quizTypes" :key="qt.id" :value="String(qt.id)">{{ qt.name }}</option>
          </select>
        </div>
        <div class="save-option">
          <label>
            <input type="radio" v-model="saveMode" value="new">
            <span>新建试卷</span>
          </label>
          <input type="text" v-model="newQuizName" :disabled="saveMode !== 'new'" placeholder="输入新试卷名称" class="new-quiz-input">
        </div>
      </div>
      <div class="generated-list">
        <div v-for="(q, index) in generatedQuestions" :key="index" class="generated-item">
          <div class="item-header">
            <span class="item-index">{{ index + 1 }}</span>
            <span :class="'type-badge type-' + (q.type === 1 ? 'single' : 'multiple')">
              {{ q.type === 1 ? '单选题' : '多选题' }}
            </span>
            <button class="remove-item" @click="removeGenerated(index)">删除</button>
          </div>
          <div class="item-content">
            <p class="question-text">{{ q.question }}</p>
            <div class="options">
              <label v-for="(opt, idx) in q.options" :key="idx">
                <input type="text" v-model="q.options[idx]" :style="{ width: '100%' }">
              </label>
            </div>
            <div class="answer-row">
              <label>答案：</label>
              <input type="text" v-model="q.answer" class="answer-input">
            </div>
            <div class="analysis-row">
              <label>解析：</label>
              <textarea v-model="q.analysis" rows="2"></textarea>
            </div>
          </div>
        </div>
      </div>
      <div class="save-buttons">
        <button class="btn btn-save-all" @click="saveAllGenerated">💾 批量保存到题库</button>
        <button class="btn btn-clear" @click="clearGenerated">清空</button>
      </div>
    </div>

    <div class="add-form">
      <h3>添加题目</h3>
      <form @submit.prevent="handleAdd">
        <div class="form-group">
          <label>试卷类型</label>
          <select v-model="question.quizType" required>
            <option v-for="qt in quizTypes" :key="qt.id" :value="String(qt.id)">{{ qt.name }}</option>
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
      aiForm: { content: '', quizType: '1', questionType: 'mixed', count: 5 },
      generatedQuestions: [],
      generating: false,
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: '',
      saveMode: 'existing',
      selectedQuizType: '1',
      newQuizName: '',
      quizTypes: []
    }
  },
  mounted() {
    this.loadQuestions(1)
    this.loadQuizTypes()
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
    async loadQuizTypes() {
      try {
        const res = await authFetch('/api/admin/question?action=quizTypes')
        const data = await res.json()
        if (data.success && data.types && data.types.length > 0) {
          this.quizTypes = data.types
        } else {
          this.quizTypes = [
            { id: 1, name: '毛泽东思想概论', description: '探索社会主义建设道路的理论成果' },
            { id: 2, name: '党的建设与红船精神', description: '中国共产党的基本理论与精神传承' },
            { id: 3, name: '长征精神与延安精神', description: '中国革命历史中的伟大精神' }
          ]
        }
      } catch (error) {
        console.error('加载试卷类型失败', error)
        this.quizTypes = [
          { id: 1, name: '毛泽东思想概论', description: '探索社会主义建设道路的理论成果' },
          { id: 2, name: '党的建设与红船精神', description: '中国共产党的基本理论与精神传承' },
          { id: 3, name: '长征精神与延安精神', description: '中国革命历史中的伟大精神' }
        ]
      }
      if (this.quizTypes.length > 0) {
        this.aiForm.quizType = String(this.quizTypes[0].id)
        this.selectedQuizType = String(this.quizTypes[0].id)
        this.question.quizType = String(this.quizTypes[0].id)
      }
    },
    async generateQuestions() {
      if (!this.aiForm.content.trim()) {
        this.error = '请输入学习内容'
        return
      }
      this.generating = true
      this.error = ''
      try {
        console.log('AI生成请求参数:', this.aiForm)
        const res = await authFetch('/api/admin/ai/generate', {
          method: 'POST',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
          body: `content=${encodeURIComponent(this.aiForm.content)}&quizType=${this.aiForm.quizType}&questionType=${this.aiForm.questionType}&count=${this.aiForm.count}`,
          credentials: 'include'
        })
        console.log('AI生成响应状态:', res.status)
        const text = await res.text()
        console.log('AI生成响应文本:', text)
        
        let data
        try {
          data = JSON.parse(text)
        } catch (e) {
          throw new Error('响应不是有效的JSON: ' + text.substring(0, 100))
        }
        
        if (data.success && data.questions) {
          this.generatedQuestions = data.questions.map(q => {
            const options = q.options || []
            return {
              question: q.question || '',
              optionA: options[0] || '',
              optionB: options[1] || '',
              optionC: options[2] || '',
              optionD: options[3] || '',
              answer: q.answer || '',
              type: q.type || 1,
              analysis: q.analysis || '',
              quizType: data.quizType || this.aiForm.quizType
            }
          })
          this.success = `AI生成成功！共生成${this.generatedQuestions.length}道试题`
        } else {
          this.error = data.message || '生成失败'
          console.error('AI生成失败:', data)
        }
      } catch (error) {
        console.error('AI生成失败', error)
        this.error = 'AI生成失败: ' + error.message
      } finally {
        this.generating = false
      }
    },
    removeGenerated(index) {
      this.generatedQuestions.splice(index, 1)
    },
    clearGenerated() {
      this.generatedQuestions = []
    },
    async saveAllGenerated() {
      if (this.generatedQuestions.length === 0) {
        this.error = '没有要保存的题目'
        return
      }
      
      if (this.saveMode === 'new' && !this.newQuizName.trim()) {
        this.error = '请输入新试卷名称'
        return
      }
      
      try {
        let targetQuizType = this.selectedQuizType
        
        if (this.saveMode === 'new') {
          const res = await authFetch('/api/admin/question', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `action=addQuizType&name=${encodeURIComponent(this.newQuizName)}&description=红色知识答题试卷`
          })
          const data = await res.json()
          if (data.success) {
            targetQuizType = String(data.id)
          } else {
            this.error = data.message || '创建试卷失败'
            return
          }
        }
        
        let successCount = 0
        for (const q of this.generatedQuestions) {
          const res = await authFetch('/api/admin/question', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `action=add&content=${encodeURIComponent(q.question)}&optionA=${encodeURIComponent(q.optionA)}&optionB=${encodeURIComponent(q.optionB)}&optionC=${encodeURIComponent(q.optionC)}&optionD=${encodeURIComponent(q.optionD)}&answer=${q.answer}&score=10&type=${q.type}&quizType=${targetQuizType}`
          })
          const data = await res.json()
          if (data.success) successCount++
        }
        
        if (this.saveMode === 'new') {
          this.success = `成功创建试卷「${this.newQuizName}」并保存${successCount}/${this.generatedQuestions.length}道题目`
          this.newQuizName = ''
        } else {
          this.success = `成功保存${successCount}/${this.generatedQuestions.length}道题目到试卷「${this.getQuizTypeName(targetQuizType)}」`
        }
        
        this.generatedQuestions = []
        this.loadQuestions(1)
      } catch (error) {
        this.error = '批量保存失败'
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
      const type = this.quizTypes.find(t => t.id == quizType)
      return type ? type.name : '试卷' + quizType
    }
  }
}
</script>

<style scoped>
.content { padding: 30px; }
.success { color: #27ae60; margin-bottom: 15px; padding: 12px; background: rgba(39,174,96,0.1); border-radius: 8px; }
.error { color: #c0392b; margin-bottom: 15px; padding: 12px; background: rgba(192,57,43,0.1); border-radius: 8px; }
.ai-form { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; border-radius: 15px; margin-bottom: 30px; color: #fff; }
.ai-form h3 { margin-bottom: 20px; }
.ai-form .form-group { margin-bottom: 15px; }
.ai-form .form-group label { display: block; margin-bottom: 8px; font-weight: bold; opacity: 0.9; }
.ai-form .form-group input, .ai-form .form-group select, .ai-form .form-group textarea { width: 100%; padding: 12px; border: none; border-radius: 8px; font-size: 16px; }
.ai-form .form-group textarea { resize: vertical; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 8px; font-size: 16px; cursor: pointer; transition: all 0.3s ease; }
.btn:hover { transform: translateY(-2px); box-shadow: 0 4px 15px rgba(0,0,0,0.2); }
.btn-ai { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); width: 100%; font-size: 18px; font-weight: bold; }
.btn-ai:disabled { opacity: 0.7; cursor: not-allowed; }
.btn-init { background: #3498db; }
.btn-save-all { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.btn-clear { background: #95a5a6; }
.init-btn { margin-bottom: 20px; }
.loading-spinner { display: inline-block; width: 20px; height: 20px; border: 3px solid #fff; border-top-color: transparent; border-radius: 50%; animation: spin 0.8s linear infinite; margin-right: 10px; }
@keyframes spin { to { transform: rotate(360deg); } }
.generated-section { background: #fff; padding: 30px; border-radius: 15px; margin-bottom: 30px; border: 2px dashed #667eea; }
.save-options { display: flex; gap: 30px; margin-bottom: 20px; padding: 15px; background: #f8f9fa; border-radius: 10px; }
.save-option { display: flex; align-items: center; gap: 10px; }
.save-option label { display: flex; align-items: center; gap: 8px; cursor: pointer; font-weight: bold; color: #333; }
.save-option input[type="radio"] { width: 18px; height: 18px; cursor: pointer; }
.quiz-select, .new-quiz-input { padding: 8px 15px; border: 1px solid #ddd; border-radius: 6px; font-size: 14px; }
.new-quiz-input { width: 200px; }
.save-option :disabled { opacity: 0.5; cursor: not-allowed; }
.generated-section h3 { margin-bottom: 20px; color: #667eea; }
.generated-list { display: flex; flex-direction: column; gap: 20px; }
.generated-item { background: #f8f9fa; padding: 20px; border-radius: 12px; }
.item-header { display: flex; align-items: center; gap: 10px; margin-bottom: 15px; }
.item-index { width: 30px; height: 30px; background: #667eea; color: #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-weight: bold; }
.type-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: bold; }
.type-single { background: #e74c3c; color: #fff; }
.type-multiple { background: #3498db; color: #fff; }
.remove-item { margin-left: auto; padding: 5px 12px; background: #e74c3c; color: #fff; border: none; border-radius: 5px; cursor: pointer; }
.item-content { display: flex; flex-direction: column; gap: 10px; }
.question-text { font-weight: bold; margin: 0; color: #333; }
.options { display: flex; flex-direction: column; gap: 5px; }
.options input { padding: 8px 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 14px; }
.answer-row, .analysis-row { display: flex; gap: 10px; align-items: flex-start; }
.answer-row label, .analysis-row label { font-weight: bold; color: #666; white-space: nowrap; }
.answer-input { padding: 8px 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 14px; width: 100px; }
.analysis-row textarea { padding: 8px 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 14px; flex: 1; resize: vertical; }
.save-buttons { display: flex; gap: 15px; margin-top: 20px; }
.add-form { background: #fff; padding: 30px; border-radius: 15px; margin-bottom: 30px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); }
.add-form h3 { margin-bottom: 20px; }
.form-group { margin-bottom: 15px; }
.form-group label { display: block; margin-bottom: 8px; font-weight: bold; color: #333; }
.form-group input, .form-group select { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 16px; }
table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 15px; overflow: hidden; }
th, td { padding: 12px; text-align: center; border-bottom: 1px solid #eee; }
th { background: #f8f9fa; font-weight: bold; color: #666; }
td button { padding: 6px 15px; background: #3498db; color: #fff; border: none; border-radius: 5px; cursor: pointer; margin-right: 5px; transition: all 0.3s ease; }
td button:last-child { background: #e74c3c; }
td button:hover { opacity: 0.8; transform: translateY(-1px); }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 10px 20px; border: 1px solid #ddd; border-radius: 8px; cursor: pointer; background: #fff; transition: all 0.3s ease; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 10px 20px; cursor: pointer; border-radius: 8px; }
.pagination span.active { background: #c0392b; color: #fff; }
</style>
