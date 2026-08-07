<template>
  <div class="index-container">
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
    <div class="carousel">
      <div class="container">
        <div class="carousel-wrapper">
          <div class="carousel-inner" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
            <div class="carousel-item">
              <img src="../images/1.png" alt="红色精神">
            </div>
            <div class="carousel-item">
              <img src="../images/国徽.png" alt="国徽">
            </div>
            <div class="carousel-item">
              <img src="../images/天安门.png" alt="天安门">
            </div>
          </div>
          <button class="carousel-prev" @click="prevSlide">&#10094;</button>
          <button class="carousel-next" @click="nextSlide">&#10095;</button>
          <div class="carousel-indicators">
            <span v-for="(img, index) in carouselImages" :key="index" 
                  :class="['indicator', { active: currentIndex === index }]"
                  @click="goToSlide(index)"></span>
          </div>
        </div>
      </div>
    </div>
    <div class="main">
      <div class="container">
        <div class="section">
          <h2>红色新闻</h2>
          <div class="news-list">
            <div v-for="news in newsList" :key="news.id" class="news-item" @click="goNewsDetail(news.id)">
              <h3>{{ news.title }}</h3>
              <p>{{ news.content }}</p>
              <span class="more">查看详情 ></span>
            </div>
          </div>
          <router-link to="/news" class="view-more">查看更多 ></router-link>
        </div>
        <div class="section">
          <h2>英雄故事</h2>
          <div class="story-list">
            <div v-for="story in storyList" :key="story.id" class="story-item" @click="goStoryDetail(story.id)">
              <h3>{{ story.title }}</h3>
              <p>{{ story.content }}</p>
              <span class="more">查看详情 ></span>
            </div>
          </div>
          <router-link to="/story" class="view-more">查看更多 ></router-link>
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
  name: 'HomeIndex',
  data() {
    return {
      newsList: [],
      storyList: [],
      userInfo: {},
      carouselImages: ['1.png', '国徽.png', '天安门.png'],
      currentIndex: 0,
      timer: null
    }
  },
  mounted() {
    this.loadData()
    const user = localStorage.getItem('user')
    if (user) {
      this.userInfo = JSON.parse(user)
    }
    this.startCarousel()
  },
  beforeUnmount() {
    this.stopCarousel()
  },
  methods: {
    async loadData() {
      try {
        const newsRes = await fetch('/api/news?pageNum=1', {
          headers: { 'Accept': 'application/json' }
        })
        const newsData = await newsRes.json()
        this.newsList = newsData.page?.list || newsData.list || []
        
        const storyRes = await fetch('/api/story?pageNum=1', {
          headers: { 'Accept': 'application/json' }
        })
        const storyData = await storyRes.json()
        this.storyList = storyData.page?.list || storyData.list || []
      } catch (error) {
        console.error('加载数据失败', error)
      }
    },
    goNewsDetail(id) {
      this.$router.push(`/news/detail/${id}`)
    },
    goStoryDetail(id) {
      this.$router.push(`/story/detail/${id}`)
    },
    handleLogout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    },
    startCarousel() {
      this.timer = setInterval(() => {
        this.nextSlide()
      }, 4000)
    },
    stopCarousel() {
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    nextSlide() {
      this.currentIndex = (this.currentIndex + 1) % this.carouselImages.length
    },
    prevSlide() {
      this.currentIndex = (this.currentIndex - 1 + this.carouselImages.length) % this.carouselImages.length
    },
    goToSlide(index) {
      this.currentIndex = index
    }
  }
}
</script>

<style scoped>
.index-container {
  min-height: 100vh;
  background: #f5f5f5;
}
.header {
  background: linear-gradient(135deg, #c0392b 0%, #e74c3c 100%);
  padding: 15px 0;
  color: #fff;
}
.container {
  width: 1200px;
  margin: 0 auto;
}
.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo {
  font-size: 24px;
  font-weight: bold;
}
.nav {
  display: flex;
  gap: 30px;
}
.nav a {
  color: #fff;
  text-decoration: none;
  font-size: 16px;
}
.nav a:hover {
  color: #ffd700;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
.user-info a {
  color: #fff;
  text-decoration: none;
}
.main {
  padding: 30px 0;
}
.section {
  background: #fff;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  margin-bottom: 30px;
}
.section h2 {
  color: #c0392b;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #c0392b;
}
.news-list, .story-list {
  display: flex;
  flex-wrap: wrap;
}
.news-item, .story-item {
  width: 30%;
  margin-right: 3.33%;
  margin-bottom: 20px;
  background: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s;
}
.news-item:hover, .story-item:hover {
  transform: translateY(-5px);
}
.news-item h3, .story-item h3 {
  color: #c0392b;
  margin-bottom: 10px;
  font-size: 16px;
}
.news-item p, .story-item p {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.more {
  color: #c0392b;
  font-size: 14px;
}
.view-more {
  display: block;
  text-align: right;
  color: #c0392b;
  text-decoration: none;
  margin-top: 20px;
}
.footer {
  background: #333;
  color: #fff;
  padding: 30px 0;
  text-align: center;
  margin-top: 50px;
}
.carousel {
  background: #fff;
  padding: 20px 0;
}
.carousel-wrapper {
  position: relative;
  width: 100%;
  height: 500px;
  overflow: hidden;
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}
.carousel-inner {
  display: flex;
  transition: transform 0.5s ease-in-out;
  height: 100%;
}
.carousel-item {
  flex: 0 0 100%;
  height: 100%;
}
.carousel-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 30%;
}
.carousel-prev, .carousel-next {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(192, 57, 43, 0.8);
  color: #fff;
  border: none;
  width: 40px;
  height: 40px;
  font-size: 20px;
  cursor: pointer;
  border-radius: 50%;
  transition: background 0.3s;
}
.carousel-prev:hover, .carousel-next:hover {
  background: rgba(192, 57, 43, 1);
}
.carousel-prev {
  left: 15px;
}
.carousel-next {
  right: 15px;
}
.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
}
.indicator {
  width: 12px;
  height: 12px;
  background: rgba(255,255,255,0.6);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
}
.indicator.active {
  background: #c0392b;
  width: 30px;
  border-radius: 6px;
}
</style>