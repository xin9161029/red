<template>
  <div class="login-container">
    <div class="header">
      <div class="logo">红色精神传承与学习平台</div>
    </div>
    <div class="login-box">
      <h2>用户登录</h2>
      <div v-if="error" class="error">{{ error }}</div>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" required />
        </div>
        <button type="submit" class="btn">登录</button>
        <p>还没有账号？<router-link to="/register">立即注册</router-link></p>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserLogin',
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
        const response = await fetch('/api/login', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `username=${encodeURIComponent(this.username)}&password=${encodeURIComponent(this.password)}`
        })
        const data = await response.json()
        if (data.success) {
          localStorage.setItem('user', JSON.stringify({ 
            id: data.id,
            username: data.username, 
            realname: data.realname,
            role: data.role 
          }))
          if (data.role === 1) {
            localStorage.setItem('admin', JSON.stringify({ username: data.username }))
            window.location.href = 'http://localhost:8082'
          } else {
            this.$router.push('/index')
          }
        } else {
          this.error = data.message || '用户名或密码错误'
        }
      } catch (error) {
        this.error = '登录失败，请重试'
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f5f5 0%, #ffebee 100%);
}
.header {
  background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%);
  padding: 20px 0;
  text-align: center;
}
.logo {
  font-size: 28px;
  font-weight: bold;
  color: #fff;
}
.login-box {
  width: 400px;
  margin: 80px auto;
  background: #fff;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.1);
}
.login-box h2 {
  text-align: center;
  color: #c0392b;
  margin-bottom: 30px;
}
.form-group {
  margin-bottom: 20px;
}
.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: bold;
}
.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 16px;
}
.form-group input:focus {
  outline: none;
  border-color: #c0392b;
}
.btn {
  width: 100%;
  padding: 12px;
  background: #c0392b;
  color: #fff;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  margin-top: 10px;
}
.btn:hover {
  background: #a93226;
}
.error {
  color: #c0392b;
  text-align: center;
  margin-bottom: 15px;
}
.login-box p {
  text-align: center;
  margin-top: 15px;
}
.login-box p a {
  color: #c0392b;
  text-decoration: none;
}
</style>