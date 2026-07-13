<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <table>
      <thead>
        <tr><th>ID</th><th>用户名</th><th>真实姓名</th><th>手机号</th><th>邮箱</th><th>注册时间</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="user in page.list" :key="user.id">
          <td>{{ user.id }}</td>
          <td>{{ user.username }}</td>
          <td>{{ user.realname }}</td>
          <td>{{ user.phone }}</td>
          <td>{{ user.email }}</td>
          <td>{{ user.createTime }}</td>
          <td><button @click="deleteUser(user.id)">删除</button></td>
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
  name: 'UserManage',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadUsers(1)
  },
  methods: {
    async loadUsers(pageNum) {
      try {
        const res = await authFetch('/api/admin/user')
        const data = await res.json()
        this.page = { list: data.list || [], totalPage: 1, currentPage: pageNum }
      } catch (error) {
        console.error('加载用户失败', error)
      }
    },
    async deleteUser(id) {
      if (!confirm('确定删除该用户吗？')) return
      try {
        const res = await authFetch('/api/admin/user', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          body: `action=delete&id=${id}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message
          this.loadUsers(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadUsers(pageNum)
    }
  }
}
</script>

<style scoped>
.content { padding: 30px; }
.success { color: #27ae60; margin-bottom: 15px; }
.error { color: #c0392b; margin-bottom: 15px; }
table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 10px; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; }
td button { padding: 5px 15px; background: #e74c3c; color: #fff; border: none; border-radius: 3px; cursor: pointer; }
td button:hover { background: #c0392b; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
</style>