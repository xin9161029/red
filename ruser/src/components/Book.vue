<template>
  <div class="book-container">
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
        <div class="book-box">
          <div class="box-header">
            <h2>红色书籍</h2>
            <router-link to="/cart" class="cart-link">
              <span class="cart-icon">🛒</span>
              <span>购物车</span>
              <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
            </router-link>
          </div>
          <div class="book-list">
            <div v-for="book in page.list" :key="book.id" class="book-item" @click="goDetail(book.id)">
              <img :src="'/images/' + book.image" :alt="book.name">
              <h3>{{ book.name }}</h3>
              <div class="author">作者：{{ book.author }}</div>
              <div class="price">¥{{ book.price }}</div>
              <span class="view">查看详情</span>
            </div>
          </div>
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
  name: 'BookList',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      userInfo: {},
      cartCount: 0
    }
  },
  mounted() {
    this.loadBooks(1)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
    this.updateCartCount()
  },
  methods: {
    updateCartCount() {
      const cart = localStorage.getItem('cart')
      if (cart) {
        const cartItems = JSON.parse(cart)
        this.cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0)
      } else {
        this.cartCount = 0
      }
    },
    async loadBooks(pageNum) {
      try {
        const res = await fetch(`/api/book?pageNum=${pageNum}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.page = data.page || { list: [], totalPage: 1, currentPage: pageNum }
      } catch (error) {
        console.error('加载书籍失败', error)
      }
    },
    goDetail(id) {
      this.$router.push(`/book/detail/${id}`)
    },
    changePage(pageNum) {
      this.loadBooks(pageNum)
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.book-container { min-height: 100vh; background: #f5f5f5; }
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
.book-box { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.box-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.box-header h2 { color: #c0392b; margin: 0; }
.cart-link { display: flex; align-items: center; gap: 5px; padding: 10px 20px; background: #c0392b; color: #fff; text-decoration: none; border-radius: 5px; font-size: 16px; }
.cart-link:hover { background: #a93226; }
.cart-icon { font-size: 18px; }
.cart-badge { background: #f39c12; padding: 2px 8px; border-radius: 10px; font-size: 12px; }
.book-list { display: flex; flex-wrap: wrap; }
.book-item { width: 30%; margin-right: 3.33%; margin-bottom: 30px; background: #f9f9f9; padding: 20px; border-radius: 8px; text-align: center; cursor: pointer; transition: transform 0.3s; }
.book-item:hover { transform: translateY(-5px); }
.book-item img { width: 150px; height: 200px; margin-bottom: 15px; border-radius: 5px; background: #ddd; }
.book-item h3 { color: #333; margin-bottom: 10px; font-size: 16px; }
.author { color: #666; font-size: 14px; margin-bottom: 10px; }
.price { color: #c0392b; font-size: 20px; font-weight: bold; margin-bottom: 15px; }
.view { color: #c0392b; text-decoration: none; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>