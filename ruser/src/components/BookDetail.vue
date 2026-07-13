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
            <img :src="'/images/' + book.image" :alt="book.name">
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
              <label>购买数量：</label>
              <input v-model="quantity" type="number" min="1" :max="book.stock" value="1" required>
              <button type="submit" class="btn">立即购买</button>
              <button type="button" class="btn cart-btn" @click="addToCart">加入购物车</button>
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
    <div v-if="showPayModal" class="pay-modal" @click.self="closePayModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>选择支付方式</h3>
          <button @click="closePayModal" class="close-btn">×</button>
        </div>
        <div class="pay-options">
          <div @click="selectPayMethod('wechat')" :class="['pay-option', { active: payMethod === 'wechat' }]">
            <img src="/images/wechat.jpg" alt="微信支付">
            <span>微信支付</span>
          </div>
          <div @click="selectPayMethod('alipay')" :class="['pay-option', { active: payMethod === 'alipay' }]">
            <img src="/images/alipay.jpg" alt="支付宝">
            <span>支付宝</span>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closePayModal" class="cancel-btn">取消</button>
          <button @click="confirmPay" class="confirm-btn">确认支付 ¥{{ (book.price * quantity).toFixed(2) }}</button>
        </div>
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
      userInfo: {},
      showPayModal: false,
      payMethod: 'wechat'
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
          headers: { 'Accept': 'application/json' },
          credentials: 'include'
        })
        const data = await res.json()
        this.book = data.data || { id: 0, name: '', author: '', price: 0, stock: 0, description: '', image: 'book.jpg' }
      } catch (error) {
        console.error('加载书籍详情失败', error)
      }
    },
    handleOrder() {
      this.showPayModal = true
    },
    closePayModal() {
      this.showPayModal = false
      this.payMethod = 'wechat'
    },
    selectPayMethod(method) {
      this.payMethod = method
    },
    async confirmPay() {
      this.showPayModal = false
      console.log('confirmPay called, payMethod:', this.payMethod)
      try {
        const res = await fetch('/api/order', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          credentials: 'include',
          body: `bookId=${this.book.id}&quantity=${this.quantity}&payMethod=${this.payMethod}`
        })
        const data = await res.json()
        if (data.success) {
          alert('支付成功！')
          this.$router.push('/order')
        } else {
          this.error = data.message || '支付失败'
        }
      } catch (error) {
        this.error = '支付失败'
      }
    },
    addToCart() {
      const cart = localStorage.getItem('cart')
      let cartItems = cart ? JSON.parse(cart) : []
      const existingItem = cartItems.find(item => item.id === this.book.id)
      if (existingItem) {
        existingItem.quantity += this.quantity
      } else {
        cartItems.push({
          id: this.book.id,
          name: this.book.name,
          price: this.book.price,
          image: this.book.image,
          quantity: this.quantity
        })
      }
      localStorage.setItem('cart', JSON.stringify(cartItems))
      this.success = '已加入购物车'
    },
    async handleLogout() {
      try {
        await fetch('/api/login?action=logout', {
          credentials: 'include'
        })
      } catch (e) {
        console.error('退出登录失败', e)
      }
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
.cart-btn { background: #27ae60; }
.cart-btn:hover { background: #1e8449; }
.back { color: #c0392b; text-decoration: none; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
.pay-modal { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; z-index: 1000; }
.modal-content { background: #fff; border-radius: 10px; width: 400px; padding: 20px; }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.modal-header h3 { margin: 0; color: #333; }
.close-btn { font-size: 24px; color: #999; background: none; border: none; cursor: pointer; }
.close-btn:hover { color: #333; }
.pay-options { display: flex; flex-direction: column; gap: 15px; }
.pay-option { display: flex; align-items: center; gap: 15px; padding: 15px; border: 2px solid #ddd; border-radius: 10px; cursor: pointer; transition: all 0.3s; }
.pay-option:hover { border-color: #c0392b; }
.pay-option.active { border-color: #c0392b; background: #fdf5f5; }
.pay-option img { width: 50px; height: 50px; border-radius: 5px; }
.pay-option span { font-size: 18px; font-weight: bold; }
.modal-footer { display: flex; justify-content: flex-end; gap: 15px; margin-top: 30px; }
.cancel-btn { padding: 10px 20px; border: 1px solid #ddd; background: #fff; border-radius: 5px; cursor: pointer; }
.cancel-btn:hover { background: #f5f5f5; }
.confirm-btn { padding: 10px 30px; background: #c0392b; color: #fff; border: none; border-radius: 5px; cursor: pointer; font-size: 16px; }
.confirm-btn:hover { background: #a93226; }
</style>