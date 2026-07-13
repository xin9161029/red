<template>
  <div class="cart-container">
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
          <router-link to="/cart" class="active">购物车</router-link>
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
        <h2>购物车</h2>
        <div v-if="cartItems.length === 0" class="empty-cart">
          <div>购物车是空的</div>
          <router-link to="/book" class="go-shopping">去购物</router-link>
        </div>
        <div v-else class="cart-content">
          <table>
            <thead>
              <tr>
                <th>商品</th>
                <th>价格</th>
                <th>数量</th>
                <th>小计</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in cartItems" :key="item.id">
                <td class="product-info">
                  <img :src="'/images/' + item.image" :alt="item.name">
                  <span>{{ item.name }}</span>
                </td>
                <td>¥{{ item.price }}</td>
                <td class="quantity-cell">
                  <button @click="decreaseQty(item.id)" class="qty-btn">-</button>
                  <input type="number" v-model="item.quantity" @change="updateQty(item)" class="qty-input">
                  <button @click="increaseQty(item.id)" class="qty-btn">+</button>
                </td>
                <td>¥{{ (item.price * item.quantity).toFixed(2) }}</td>
                <td>
                  <button @click="removeItem(item.id)" class="delete-btn">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
          <div class="cart-footer">
            <div class="total">
              <span>合计：</span>
              <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
            </div>
            <button @click="goToPay" class="pay-btn">去支付</button>
          </div>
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
          <button @click="confirmPay" class="confirm-btn">确认支付 ¥{{ totalPrice.toFixed(2) }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'CartView',
  data() {
    return {
      cartItems: [],
      userInfo: {},
      showPayModal: false,
      payMethod: 'wechat',
      success: ''
    }
  },
  computed: {
    totalPrice() {
      return this.cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
    }
  },
  mounted() {
    this.loadCart()
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    loadCart() {
      const cart = localStorage.getItem('cart')
      if (cart) {
        this.cartItems = JSON.parse(cart)
      }
    },
    saveCart() {
      localStorage.setItem('cart', JSON.stringify(this.cartItems))
    },
    increaseQty(id) {
      const item = this.cartItems.find(i => i.id === id)
      if (item) {
        item.quantity++
        this.saveCart()
      }
    },
    decreaseQty(id) {
      const item = this.cartItems.find(i => i.id === id)
      if (item && item.quantity > 1) {
        item.quantity--
        this.saveCart()
      }
    },
    updateQty(item) {
      if (item.quantity < 1) item.quantity = 1
      this.saveCart()
    },
    removeItem(id) {
      this.cartItems = this.cartItems.filter(i => i.id !== id)
      this.saveCart()
    },
    goToPay() {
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
      try {
        for (const item of this.cartItems) {
          await fetch('/api/order', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/x-www-form-urlencoded',
              'Accept': 'application/json'
            },
            credentials: 'include',
            body: `bookId=${item.id}&quantity=${item.quantity}&payMethod=${this.payMethod}`
          })
        }
        localStorage.removeItem('cart')
        this.cartItems = []
        alert('支付成功！')
        this.$router.push('/order')
      } catch (error) {
        alert('支付失败，请重试')
      }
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
.cart-container { min-height: 100vh; background: #f5f5f5; }
.header { background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); padding: 15px 0; color: #fff; }
.container { width: 1200px; margin: 0 auto; }
.header .container { display: flex; justify-content: space-between; align-items: center; }
.logo { font-size: 24px; font-weight: bold; }
.nav { display: flex; gap: 30px; }
.nav a { color: #fff; text-decoration: none; font-size: 16px; }
.nav a:hover, .nav a.active { color: #ffd700; }
.user-info { display: flex; align-items: center; gap: 15px; }
.user-info a { color: #fff; text-decoration: none; }
.main { padding: 30px 0; }
.main h2 { color: #c0392b; margin-bottom: 30px; }
.empty-cart { text-align: center; padding: 100px 0; background: #fff; border-radius: 10px; }
.empty-cart div { font-size: 24px; color: #999; margin-bottom: 20px; }
.go-shopping { display: inline-block; padding: 12px 30px; background: #c0392b; color: #fff; text-decoration: none; border-radius: 5px; }
.go-shopping:hover { background: #a93226; }
.cart-content { background: #fff; border-radius: 10px; padding: 30px; }
table { width: 100%; border-collapse: collapse; }
th, td { padding: 15px; text-align: center; border-bottom: 1px solid #eee; }
th { background: #f9f9f9; color: #333; }
.product-info { display: flex; align-items: center; gap: 15px; justify-content: center; }
.product-info img { width: 80px; height: 100px; border-radius: 5px; }
.product-info span { font-weight: bold; }
.quantity-cell { display: flex; align-items: center; justify-content: center; gap: 10px; }
.qty-btn { width: 30px; height: 30px; border: 1px solid #ddd; background: #fff; cursor: pointer; font-size: 16px; }
.qty-btn:hover { background: #f5f5f5; }
.qty-input { width: 60px; text-align: center; border: 1px solid #ddd; padding: 5px; }
.delete-btn { padding: 5px 15px; background: #e74c3c; color: #fff; border: none; border-radius: 3px; cursor: pointer; }
.delete-btn:hover { background: #c0392b; }
.cart-footer { display: flex; justify-content: flex-end; align-items: center; gap: 20px; margin-top: 30px; padding-top: 30px; border-top: 1px solid #eee; }
.total span { font-size: 18px; }
.total-price { color: #c0392b; font-size: 24px; font-weight: bold; }
.pay-btn { padding: 15px 40px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 18px; cursor: pointer; }
.pay-btn:hover { background: #a93226; }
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