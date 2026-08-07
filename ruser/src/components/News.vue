<template>
  <div class="news-container">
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
        <div class="section">
          <h2>红色新闻</h2>
          <div class="news-list">
            <div v-for="news in page.list" :key="news.id" class="news-item" @click="goDetail(news.id)">
              <div v-if="news.image" class="news-image">
                <img :src="getImageUrl(news.image)" :alt="news.title" />
              </div>
              <div class="news-content">
                <h3>{{ news.title }}</h3>
                <p>{{ news.content }}</p>
                <div class="news-footer">
                  <span class="views">浏览量：{{ news.viewCount || 0 }}</span>
                </div>
                <span class="more">查看详情 ></span>
              </div>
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
        <p>红色精神传承与学习平台 © 2026</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NewsList',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      userInfo: {}
    }
  },
  mounted() {
    this.loadData(1)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadData(pageNum) {
      try {
        const res = await fetch(`/api/news?pageNum=${pageNum}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.page = data.page || data
      } catch (error) {
        console.error('加载新闻失败', error)
      }
    },
    goDetail(id) {
      this.$router.push(`/news/detail/${id}`)
    },
    changePage(pageNum) {
      this.loadData(pageNum)
    },
    getImageUrl(image) {
      if (!image) return ''
      return `/images/${image}`
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.news-container { min-height: 100vh; background: #f5f5f5; }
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
.section { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
.section h2 { color: #c0392b; margin-bottom: 20px; padding-bottom: 10px; border-bottom: 2px solid #c0392b; }
.news-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 25px; }
.news-item { background: #fff; padding: 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s; display: flex; flex-direction: column; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
.news-item:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(0,0,0,0.15); }
.news-image { width: 100%; height: 180px; margin-bottom: 15px; background: #f5f5f5; border-radius: 8px; overflow: hidden; display: flex; align-items: center; justify-content: center; }
.news-image img { width: 100%; height: 100%; object-fit: cover; }
.news-content { flex: 1; display: flex; flex-direction: column; }
.news-content h3 { color: #2c3e50; margin-bottom: 10px; font-size: 16px; font-weight: 600; line-height: 1.4; }
.news-content p { color: #666; font-size: 13px; line-height: 1.6; margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 4; -webkit-box-orient: vertical; overflow: hidden; }
.news-footer { margin-bottom: 12px; }
.news-footer .views { color: #999; font-size: 12px; }
.more { color: #DC143C; font-size: 14px; margin-top: auto; font-weight: 500; text-align: right; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>