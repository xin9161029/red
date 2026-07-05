<template>
  <div class="login-container">
    <div class="login-box">
      <h2>管理员登录</h2>
      <div v-if="error" class="error">{{ error }}</div>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" required placeholder="请输入用户名">
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" required placeholder="请输入密码">
        </div>
        <button type="submit" class="btn">登录</button>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdminLogin',
  data() {
    return {
      username: '',
      password: '',
      error: ''
    }
  },
  methods: {
    async handleLogin() {
      try {
        const res = await fetch('/api/admin/login', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `username=${encodeURIComponent(this.username)}&password=${encodeURIComponent(this.password)}`
        })
        const data = await res.json()
        if (data.success) {
          localStorage.setItem('admin', JSON.stringify({ username: data.username }))
          this.$router.push('/index')
        } else {
          this.error = data.message || '用户名或密码错误'
        }
      } catch (error) {
        this.error = '登录失败'
      }
    }
  }
}
</script>

<style scoped>
.login-container { min-height: 100vh; display: flex; justify-content: center; align-items: center; background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%); }
.login-box { background: #fff; padding: 50px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); width: 400px; }
.login-box h2 { text-align: center; color: #c0392b; margin-bottom: 30px; }
.error { color: #c0392b; text-align: center; margin-bottom: 15px; }
.form-group { margin-bottom: 20px; }
.form-group label { display: block; margin-bottom: 8px; font-weight: bold; }
.form-group input { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.form-group input:focus { outline: none; border-color: #c0392b; }
.btn { width: 100%; padding: 12px; background: #c0392b; color: #fff; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; margin-top: 10px; }
.btn:hover { background: #a93226; }
</style>