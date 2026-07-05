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
      <div class="header">订单管理</div>
      <div class="content">
        <div v-if="success" class="success">{{ success }}</div>
        <div v-if="error" class="error">{{ error }}</div>
        <table>
          <thead>
            <tr><th>ID</th><th>订单编号</th><th>用户名</th><th>书籍名称</th><th>数量</th><th>总价</th><th>状态</th><th>下单时间</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="order in page.list" :key="order.id">
              <td>{{ order.id }}</td>
              <td>{{ order.orderNo }}</td>
              <td>{{ order.username }}</td>
              <td>{{ order.bookName }}</td>
              <td>{{ order.quantity }}</td>
              <td>¥{{ order.totalPrice }}</td>
              <td>{{ order.status === 0 ? '待发货' : '已发货' }}</td>
              <td>{{ order.createTime }}</td>
              <td>
                <button v-if="order.status === 0" @click="shipOrder(order.id)">发货</button>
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
  name: 'OrderManage',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadOrders(1)
  },
  methods: {
    async loadOrders(pageNum) {
      try {
        const res = await fetch(`/api/admin/order?pageNum=${pageNum}`, {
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
        console.error('加载订单失败', error)
      }
    },
    async shipOrder(id) {
      try {
        const res = await fetch(`/api/admin/order?action=updateStatus&id=${id}&status=1`, {
          method: 'POST',
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '发货成功'
          this.loadOrders(1)
        } else {
          this.error = data.message || '发货失败'
        }
      } catch (error) {
        this.error = '发货失败'
      }
    },
    changePage(pageNum) {
      this.loadOrders(pageNum)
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
table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 10px; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; }
td button { padding: 5px 15px; background: #27ae60; color: #fff; border: none; border-radius: 3px; cursor: pointer; }
td button:hover { opacity: 0.8; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
</style>