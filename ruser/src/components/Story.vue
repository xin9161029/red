<template>
  <div class="story-container">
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
          <h2>英雄故事</h2>
          <div class="search-bar">
            <input type="text" v-model="keyword" placeholder="搜索英雄名称、故事标题..." @keyup.enter="handleSearch">
            <button @click="handleSearch">搜索</button>
            <button @click="clearSearch" v-if="keyword">清空</button>
          </div>
          <div class="story-list">
            <div v-for="story in page.list" :key="story.id" class="story-item" @click="goDetail(story.id)">
              <div class="story-image">
                <img :src="getImageUrl(story.image)" :alt="story.heroName" />
                <span v-if="story.isTop === 1" class="top-tag">置顶</span>
              </div>
              <div class="story-content">
                <h3>{{ story.title }}</h3>
                <p class="hero-name">英雄：{{ story.heroName }}</p>
                <p>{{ story.content }}</p>
                <div class="story-footer">
                  <span class="category">{{ story.category }}</span>
                  <span class="views">浏览量：{{ story.viewCount }}</span>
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
        <p>红色精神传承与学习平台 © 2024</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StoryList',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      userInfo: {},
      keyword: ''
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
        let url = `/api/story?pageNum=${pageNum}`
        if (this.keyword) {
          url += `&keyword=${encodeURIComponent(this.keyword)}`
        }
        const res = await fetch(url, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.page = data.page || data
      } catch (error) {
        console.error('加载故事失败', error)
      }
    },
    handleSearch() {
      this.loadData(1)
    },
    clearSearch() {
      this.keyword = ''
      this.loadData(1)
    },
    goDetail(id) {
      this.$router.push(`/story/detail/${id}`)
    },
    changePage(pageNum) {
      this.loadData(pageNum)
    },
    getImageUrl(image) {
      if (!image) return '/images/1.png'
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
.story-container { min-height: 100vh; background: #f5f5f5; }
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
.search-bar { display: flex; gap: 10px; margin-bottom: 20px; }
.search-bar input { flex: 1; padding: 12px 15px; border: 1px solid #ddd; border-radius: 5px; font-size: 16px; }
.search-bar button { padding: 12px 20px; background: #c0392b; color: #fff; border: none; border-radius: 5px; cursor: pointer; }
.search-bar button:hover { background: #a93226; }
.story-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 25px; }
.story-item { background: #fff; padding: 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s; display: flex; flex-direction: column; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
.story-item:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(0,0,0,0.15); }
.story-image { position: relative; width: 100%; height: 200px; margin-bottom: 15px; }
.story-image img { width: 100%; height: 100%; object-fit: cover; border-radius: 8px; }
.top-tag { position: absolute; top: 8px; left: 8px; background: #c0392b; color: #fff; padding: 4px 10px; font-size: 12px; border-radius: 4px; font-weight: 500; }
.story-content { flex: 1; display: flex; flex-direction: column; }
.story-content h3 { color: #2c3e50; margin-bottom: 10px; font-size: 16px; font-weight: 600; line-height: 1.4; }
.hero-name { color: #DC143C; font-size: 14px; margin-bottom: 10px; font-weight: 500; }
.story-content p { color: #666; font-size: 13px; line-height: 1.6; margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 4; -webkit-box-orient: vertical; overflow: hidden; }
.story-footer { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.category { color: #f39c12; font-size: 12px; background: rgba(243,156,18,0.15); padding: 4px 10px; border-radius: 4px; }
.views { color: #999; font-size: 12px; }
.more { color: #DC143C; font-size: 14px; margin-top: auto; font-weight: 500; text-align: right; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 10px; margin-top: 30px; }
.pagination button { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; cursor: pointer; background: #fff; }
.pagination button:hover { background: #c0392b; color: #fff; border-color: #c0392b; }
.pagination span { padding: 8px 16px; cursor: pointer; }
.pagination span.active { background: #c0392b; color: #fff; border-radius: 5px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }
</style>