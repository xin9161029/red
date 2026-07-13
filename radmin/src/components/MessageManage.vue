<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <table>
      <thead>
        <tr><th>ID</th><th>用户名</th><th>内容</th><th>状态</th><th>提交时间</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="msg in page.list" :key="msg.id">
          <td>{{ msg.id }}</td>
          <td>{{ msg.username }}</td>
          <td>{{ msg.content }}</td>
          <td>{{ msg.status === 0 ? '待审核' : '已通过' }}</td>
          <td>{{ msg.createTime }}</td>
          <td>
            <button v-if="msg.status === 0" @click="approveMsg(msg.id)">通过</button>
            <button @click="deleteMsg(msg.id)">删除</button>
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
  name: 'MessageManage',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadMessages(1)
  },
  methods: {
    async loadMessages(pageNum) {
      try {
        const res = await authFetch(`/api/admin/message?pageNum=${pageNum}`)
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载留言失败', error)
      }
    },
    async approveMsg(id) {
      try {
        const res = await authFetch(`/api/admin/message?action=audit&id=${id}&status=1`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '审核通过'
          this.loadMessages(1)
        } else {
          this.error = data.message || '审核失败'
        }
      } catch (error) {
        this.error = '审核失败'
      }
    },
    async deleteMsg(id) {
      if (!confirm('确定删除该留言吗？')) return
      try {
        const res = await authFetch(`/api/admin/message?action=delete&id=${id}`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadMessages(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadMessages(pageNum)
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
td button { padding: 5px 15px; background: #27ae60; color: #fff; border: none; border-radius: 3px; cursor: pointer; margin-right: 5px; }
td button:last-child { background: #e74c3c; }
td button:hover { opacity: 0.8; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
</style>