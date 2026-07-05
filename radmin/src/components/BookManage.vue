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
      <div class="header">书籍管理</div>
      <div class="content">
        <div v-if="success" class="success">{{ success }}</div>
        <div v-if="error" class="error">{{ error }}</div>
        <div class="add-form">
          <h3>添加书籍</h3>
          <form @submit.prevent="handleAdd">
            <div class="form-group">
              <label>书名</label>
              <input v-model="book.name" type="text" required>
            </div>
            <div class="form-group">
              <label>作者</label>
              <input v-model="book.author" type="text" required>
            </div>
            <div class="form-group">
              <label>价格</label>
              <input v-model="book.price" type="number" step="0.01" required>
            </div>
            <div class="form-group">
              <label>库存</label>
              <input v-model="book.stock" type="number" required>
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea v-model="book.description"></textarea>
            </div>
            <button type="submit" class="btn">添加</button>
          </form>
        </div>
        <table>
          <thead>
            <tr><th>ID</th><th>书名</th><th>作者</th><th>价格</th><th>库存</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="book in page.list" :key="book.id">
              <td>{{ book.id }}</td>
              <td>{{ book.name }}</td>
              <td>{{ book.author }}</td>
              <td>¥{{ book.price }}</td>
              <td>{{ book.stock }}</td>
              <td>
                <button @click="editBook(book)">编辑</button>
                <button @click="deleteBook(book.id)">删除</button>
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
  name: 'BookManage',
  data() {
    return {
      book: { name: '', author: '', price: 0, stock: 0, description: '' },
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadBooks(1)
  },
  methods: {
    async loadBooks(pageNum) {
      try {
        const res = await fetch(`/api/admin/book?pageNum=${pageNum}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载书籍失败', error)
      }
    },
    async handleAdd() {
      try {
        const res = await fetch('/api/admin/book', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `action=add&name=${encodeURIComponent(this.book.name)}&author=${encodeURIComponent(this.book.author)}&price=${this.book.price}&stock=${this.book.stock}&description=${encodeURIComponent(this.book.description)}&status=1`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '添加成功'
          this.book = { name: '', author: '', price: 0, stock: 0, description: '' }
          this.loadBooks(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        this.error = '添加失败'
      }
    },
    editBook(book) {
      this.book = { ...book }
    },
    async deleteBook(id) {
      if (!confirm('确定删除该书吗？')) return
      try {
        const res = await fetch(`/api/admin/book?action=delete&id=${id}`, {
          method: 'POST',
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadBooks(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadBooks(pageNum)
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
.form-group input, .form-group textarea { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.form-group textarea { height: 100px; resize: none; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; }
.btn:hover { background: #a93226; }
table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 10px; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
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