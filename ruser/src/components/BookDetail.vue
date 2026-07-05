<template>
  <div class="detail-container">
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
        <div class="detail-box">
          <div class="book-info">
            <img :src="'/api/images/' + book.image" :alt="book.name">
            <div class="info">
              <h1>{{ book.name }}</h1>
              <div class="author">作者：{{ book.author }}</div>
              <div class="price">¥{{ book.price }}</div>
              <div class="stock">库存：{{ book.stock }}本</div>
              <div class="description">{{ book.description }}</div>
            </div>
          </div>
          <div v-if="success" class="success">{{ success }}</div>
          <div v-if="error" class="error">{{ error }}</div>
          <div class="order-form">
            <form @submit.prevent="handleOrder">
              <input type="hidden" :value="book.id">
              <label>购买数量：</label>
              <input v-model="quantity" type="number" min="1" :max="book.stock" value="1" required>
              <button type="submit" class="btn">立即购买</button>
            </form>
          </div>
          <router-link to="/book" class="back">返回商城</router-link>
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
  name: 'BookDetail',
  data() {
    return {
      book: { id: 0, name: '', author: '', price: 0, stock: 0, description: '', image: 'book.jpg' },
      quantity: 1,
      success: '',
      error: '',
      userInfo: {}
    }
  },
  mounted() {
    this.loadBook(this.$route.params.id)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadBook(id) {
      try {
        const res = await fetch(`/api/book?action=detail&id=${id}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.book = data.data || { id: 0, name: '', author: '', price: 0, stock: 0, description: '', image: 'book.jpg' }
      } catch (error) {
        console.error('加载书籍详情失败', error)
      }
    },
    async handleOrder() {
      try {
        const res = await fetch('/api/order', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `bookId=${this.book.id}&quantity=${this.quantity}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message
        } else {
          this.error = data.message || '下单失败'
        }
      } catch (error) {
        this.error = '下单失败'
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
.detail-container { min-height: 100vh; background: #f5f5f5; }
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
.detail-box { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.book-info { display: flex; }
.book-info img { width: 200px; height: 280px; margin-right: 40px; border-radius: 10px; background: #ddd; }
.info h1 { color: #c0392b; margin-bottom: 15px; }
.author { color: #666; font-size: 18px; margin-bottom: 15px; }
.price { color: #c0392b; font-size: 32px; font-weight: bold; margin-bottom: 15px; }
.stock { color: #27ae60; font-size: 16px; margin-bottom: 20px; }
.description { line-height: 1.8; color: #333; margin-bottom: 30px; }
.success { color: #27ae60; margin-bottom: 15px; }
.error { color: #c0392b; margin-bottom: 15px; }
.order-form { margin-bottom: 30px; }
.order-form label { margin-right: 10px; font-weight: bold; }
.order-form input[type="number"] { width: 100px; padding: 10px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-left: 20px; }
.btn:hover { background: #a93226; }
.back { color: #c0392b; text-decoration: none; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>