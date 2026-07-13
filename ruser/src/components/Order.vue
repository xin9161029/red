<template>
  <div class="order-container">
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
          <router-link to="/order">我的订单</router-link>
          <a href="#" @click="handleLogout">退出登录</a>
        </div>
      </div>
    </div>
    <div class="main">
      <div class="container">
        <div class="order-box">
          <h2>我的订单</h2>
          <table>
            <thead>
              <tr><th>订单编号</th><th>书籍名称</th><th>数量</th><th>总价</th><th>支付方式</th><th>状态</th><th>下单时间</th></tr>
            </thead>
            <tbody>
              <tr v-for="order in page.list" :key="order.id">
                <td>{{ order.orderNo }}</td>
                <td>{{ order.bookName }}</td>
                <td>{{ order.quantity }}</td>
                <td>¥{{ order.totalPrice }}</td>
                <td>{{ order.payMethod === 'wechat' ? '微信支付' : (order.payMethod === 'alipay' ? '支付宝' : '未知') }}</td>
                <td>{{ order.status === 0 ? '待发货' : '已发货' }}</td>
                <td>{{ formatTime(order.createTime) }}</td>
              </tr>
              <tr v-if="page.list.length === 0"><td colspan="7">暂无订单</td></tr>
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
    <div class="footer">
      <div class="container">
        <p>红色精神传承与学习平台 © 2024</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'OrderList',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      userInfo: {}
    }
  },
  mounted() {
    this.loadOrders(1)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadOrders(pageNum) {
      try {
        const res = await fetch(`/api/order?pageNum=${pageNum}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.page = data.page || { list: [], totalPage: 1, currentPage: pageNum }
      } catch (error) {
        console.error('加载订单失败', error)
      }
    },
    changePage(pageNum) {
      this.loadOrders(pageNum)
    },
    formatTime(time) {
      return time || ''
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.order-container { min-height: 100vh; background: #f5f5f5; }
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
.order-box { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.order-box h2 { color: #c0392b; margin-bottom: 30px; }
table { width: 100%; border-collapse: collapse; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #ddd; }
th { background: #f9f9f9; color: #333; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>