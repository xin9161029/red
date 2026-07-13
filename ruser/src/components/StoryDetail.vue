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
          <a href="#" @click="handleLogout">退出登录</a>
        </div>
      </div>
    </div>
    <div class="main">
      <div class="container">
        <div class="detail-box">
          <div class="hero-section">
            <img :src="getImageUrl(story.image)" :alt="story.heroName" class="hero-image" />
            <div class="hero-info">
              <h1>{{ story.title }}</h1>
              <p class="hero-name">英雄：{{ story.heroName }}</p>
              <div class="meta">
                <span>{{ story.category }}</span>
                <span>浏览量：{{ story.viewCount }}</span>
                <span>{{ formatTime(story.createTime) }}</span>
              </div>
            </div>
          </div>
          <div class="content">{{ story.content }}</div>
          <router-link to="/story" class="back">返回列表</router-link>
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
  name: 'StoryDetail',
  data() {
    return {
      story: {},
      userInfo: {}
    }
  },
  mounted() {
    this.loadData(this.$route.params.id)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadData(id) {
      try {
        const res = await fetch(`/api/story?action=detail&id=${id}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.story = data.data || {}
      } catch (error) {
        console.error('加载故事详情失败', error)
      }
    },
    getImageUrl(image) {
      if (!image) return '/images/1.png'
      return `/images/${image}`
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString()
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
.hero-section { display: flex; gap: 30px; margin-bottom: 30px; }
.hero-image { width: 200px; height: 200px; object-fit: cover; border-radius: 10px; }
.hero-info { flex: 1; }
.hero-info h1 { color: #c0392b; margin-bottom: 15px; font-size: 28px; }
.hero-name { color: #3498db; font-size: 18px; margin-bottom: 15px; }
.meta { display: flex; gap: 20px; color: #999; font-size: 14px; }
.meta span { background: #f9f9f9; padding: 5px 12px; border-radius: 3px; }
.content { line-height: 1.8; font-size: 16px; color: #333; }
.back { display: inline-block; margin-top: 30px; color: #c0392b; text-decoration: none; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>