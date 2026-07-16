<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo-icon">🔒</div>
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
      console.log('handleLogin called')
      console.log('username:', this.username)
      console.log('password:', this.password)
      
      try {
        console.log('sending request to /api/admin/login')
        const res = await fetch('/api/admin/login', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded',
            'Accept': 'application/json'
          },
          body: `username=${encodeURIComponent(this.username)}&password=${encodeURIComponent(this.password)}`,
          credentials: 'include'
        })
        console.log('response status:', res.status)
        console.log('response ok:', res.ok)
        
        const data = await res.json()
        console.log('response data:', data)
        
        if (data.success) {
          localStorage.setItem('admin', JSON.stringify({ username: data.username }))
          if (data.token) {
            localStorage.setItem('adminToken', data.token)
          }
          console.log('admin stored in localStorage:', localStorage.getItem('admin'))
          console.log('token stored:', localStorage.getItem('adminToken'))
          console.log('login success, redirecting to /index')
          setTimeout(() => {
            window.location.href = window.location.origin + '/#/index'
          }, 100)
        } else {
          this.error = data.message || '用户名或密码错误'
          console.log('login failed:', this.error)
        }
      } catch (error) {
        this.error = '登录失败: ' + error.message
        console.error('login error:', error)
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #8B0000 0%, #DC143C 30%, #FF4500 60%, #FF6347 100%);
  position: relative;
  overflow: hidden;
}
.login-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 50%);
  animation: rotate 20s linear infinite;
}
@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.login-box {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 60px 45px;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3), 0 0 0 1px rgba(255,255,255,0.1);
  width: 420px;
  position: relative;
  z-index: 1;
  animation: slideUp 0.5s ease-out;
}
@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.login-box h2 {
  text-align: center;
  color: #8B0000;
  margin-bottom: 35px;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 2px;
}
.login-box .logo-icon {
  text-align: center;
  font-size: 48px;
  margin-bottom: 20px;
}
.error {
  color: #DC143C;
  text-align: center;
  margin-bottom: 15px;
  padding: 10px;
  background: rgba(220,20,60,0.1);
  border-radius: 8px;
  font-size: 14px;
}
.form-group {
  margin-bottom: 25px;
}
.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #333;
  font-size: 14px;
}
.form-group input {
  width: 100%;
  padding: 15px 18px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 16px;
  transition: all 0.3s ease;
  background: #fafafa;
  box-sizing: border-box;
}
.form-group input:focus {
  outline: none;
  border-color: #DC143C;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(220,20,60,0.1);
}
.form-group input::placeholder {
  color: #999;
}
.btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #DC143C 0%, #8B0000 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 17px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 15px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(220,20,60,0.4);
}
.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(220,20,60,0.5);
}
.btn:active {
  transform: translateY(0);
}
</style>