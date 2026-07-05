<template>
  <div class="register-container">
    <div class="header">
      <div class="logo">红色精神传承与学习平台</div>
    </div>
    <div class="register-box">
      <h2>用户注册</h2>
      <div v-if="error" class="error">{{ error }}</div>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" required />
        </div>
        <div class="form-group">
          <label>真实姓名</label>
          <input v-model="realname" type="text" required />
        </div>
        <div class="form-group">
          <label>手机号</label>
          <input v-model="phone" type="tel" />
        </div>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="email" type="email" />
        </div>
        <button type="submit" class="btn">注册</button>
        <p>已有账号？<router-link to="/login">立即登录</router-link></p>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserRegister',
  data() {
    return {
      username: '',
      password: '',
      realname: '',
      phone: '',
      email: '',
      error: ''
    }
  },
  methods: {
    async handleRegister() {
      try {
        const response = await fetch('/api/register', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `username=${encodeURIComponent(this.username)}&password=${encodeURIComponent(this.password)}&realname=${encodeURIComponent(this.realname)}&phone=${encodeURIComponent(this.phone)}&email=${encodeURIComponent(this.email)}`
        })
        const data = await response.json()
        if (data.success) {
          this.$router.push('/login')
        } else {
          this.error = data.message || '注册失败，请重试'
        }
      } catch (error) {
        this.error = '注册失败，请重试'
      }
    }
  }
}
</script>

<style scoped>
.register-container {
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
.register-box {
  width: 450px;
  margin: 60px auto;
  background: #fff;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.1);
}
.register-box h2 {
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
.register-box p {
  text-align: center;
  margin-top: 15px;
}
.register-box p a {
  color: #c0392b;
  text-decoration: none;
}
</style>