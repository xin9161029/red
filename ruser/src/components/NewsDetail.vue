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
          <h1>{{ news.title }}</h1>
          <div class="meta">
            <span>{{ formatTime(news.createTime) }}</span>
            <span class="views">浏览量：{{ news.viewCount || 0 }}</span>
            <span v-if="news.author">作者：{{ news.author }}</span>
          </div>
          <div v-if="imageList.length > 0" class="news-images">
            <div class="image-gallery">
              <div v-for="(img, index) in imageList" :key="index" class="gallery-item">
                <img :src="getImageUrl(img)" :alt="news.title" @click="previewImage(img)" />
              </div>
            </div>
          </div>
          <div class="content" v-html="formatContent(news.content)"></div>
          <router-link to="/news" class="back">返回列表</router-link>
          
          <div class="comments-section">
            <h3>用户评论 ({{ comments.length }})</h3>
            
            <div class="comment-form">
              <textarea v-model="newComment" placeholder="发表您的评论..." rows="3"></textarea>
              <button type="button" class="btn" @click="submitComment">发表评论</button>
            </div>
            
            <div class="comment-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-header">
                  <span class="username">{{ comment.username }}</span>
                  <span class="time">{{ formatTime(comment.createTime) }}</span>
                </div>
                <div class="comment-content">{{ comment.content }}</div>
                <div class="comment-footer">
                  <button class="like-btn" @click="likeComment(comment.id)">
                    <span class="like-icon">♥</span>
                    <span>{{ comment.likeCount || 0 }}</span>
                  </button>
                </div>
              </div>
              <div v-if="comments.length === 0" class="no-comment">暂无评论，快来发表第一条评论吧！</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="footer">
      <div class="container">
        <p>红色精神传承与学习平台 © 2024</p>
      </div>
    </div>
    
    <div v-if="previewUrl" class="preview-overlay" @click="closePreview">
      <img :src="getImageUrl(previewUrl)" :alt="news.title" />
      <button class="close-btn" @click="closePreview">×</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NewsDetail',
  data() {
    return {
      news: {},
      userInfo: {},
      comments: [],
      newComment: '',
      imageList: [],
      previewUrl: ''
    }
  },
  mounted() {
    this.loadData(this.$route.params.id)
    this.loadComments(this.$route.params.id)
    const user = localStorage.getItem('user')
    if (user) this.userInfo = JSON.parse(user)
  },
  methods: {
    async loadData(id) {
      try {
        const res = await fetch(`/api/news?action=detail&id=${id}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.news = data.data || {}
        this.imageList = this.getImageList(this.news)
      } catch (error) {
        console.error('加载新闻详情失败', error)
      }
    },
    async loadComments(newsId) {
      try {
        const res = await fetch(`/api/news/comment?action=list&newsId=${newsId}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        this.comments = data.data || []
      } catch (error) {
        console.error('加载评论失败', error)
      }
    },
    async submitComment() {
      if (!this.newComment.trim()) {
        alert('请输入评论内容')
        return
      }
      try {
        const params = new URLSearchParams()
        params.append('action', 'add')
        params.append('newsId', this.$route.params.id)
        params.append('userId', this.userInfo.id)
        params.append('username', this.userInfo.realname || this.userInfo.username)
        params.append('content', this.newComment)
        
        const res = await fetch('/api/news/comment', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        const data = await res.json()
        if (data.success) {
          this.newComment = ''
          this.loadComments(this.$route.params.id)
          alert('评论成功')
        } else {
          alert(data.message || '评论失败')
        }
      } catch (error) {
        console.error('提交评论失败', error)
        alert('评论失败')
      }
    },
    async likeComment(commentId) {
      try {
        const res = await fetch(`/api/news/comment?action=like&id=${commentId}`, {
          headers: { 'Accept': 'application/json' }
        })
        const data = await res.json()
        if (data.success) {
          const comment = this.comments.find(c => c.id === commentId)
          if (comment) {
            comment.likeCount = (comment.likeCount || 0) + 1
          }
        }
      } catch (error) {
        console.error('点赞失败', error)
      }
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString()
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br/>')
    },
    getImageUrl(image) {
      if (!image) return ''
      return `/images/${image}`
    },
    getImageList(news) {
      const images = []
      if (news.images) {
        news.images.split(',').forEach(img => {
          if (img.trim()) {
            images.push(img.trim())
          }
        })
      } else if (news.image) {
        images.push(news.image)
      }
      return images
    },
    previewImage(img) {
      this.previewUrl = img
    },
    closePreview() {
      this.previewUrl = ''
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
.detail-box h1 { color: #c0392b; margin-bottom: 20px; font-size: 28px; }
.meta { color: #999; font-size: 14px; margin-bottom: 30px; display: flex; gap: 20px; }
.meta .views { color: #3498db; }
.news-images { margin-bottom: 30px; }
.image-gallery { display: flex; flex-wrap: wrap; gap: 10px; }
.gallery-item { flex: 1; min-width: 200px; max-width: 350px; cursor: pointer; background: #f5f5f5; border-radius: 8px; overflow: hidden; }
.gallery-item img { width: 100%; height: auto; display: block; transition: transform 0.3s; }
.gallery-item img:hover { transform: scale(1.05); }
.content { line-height: 1.8; font-size: 16px; color: #333; }
.back { display: inline-block; margin-top: 30px; color: #c0392b; text-decoration: none; }
.comments-section { margin-top: 50px; padding-top: 30px; border-top: 1px solid #eee; }
.comments-section h3 { color: #c0392b; margin-bottom: 20px; }
.comment-form { margin-bottom: 30px; }
.comment-form textarea { width: 100%; padding: 15px; border: 1px solid #ddd; border-radius: 8px; font-size: 15px; resize: vertical; }
.comment-form .btn { padding: 12px 30px; background: #c0392b; color: #fff; border: none; border-radius: 8px; cursor: pointer; margin-top: 10px; }
.comment-form .btn:hover { background: #a93226; }
.comment-list { margin-top: 20px; }
.comment-item { padding: 20px; background: #f9f9f9; border-radius: 8px; margin-bottom: 15px; }
.comment-header { display: flex; justify-content: space-between; margin-bottom: 10px; }
.comment-header .username { color: #c0392b; font-weight: bold; }
.comment-header .time { color: #999; font-size: 14px; }
.comment-content { color: #333; line-height: 1.6; margin-bottom: 15px; }
.comment-footer { display: flex; justify-content: flex-end; }
.like-btn { display: flex; align-items: center; gap: 5px; padding: 5px 15px; background: #fff; border: 1px solid #ddd; border-radius: 20px; cursor: pointer; font-size: 14px; color: #999; }
.like-btn:hover { border-color: #c0392b; color: #c0392b; }
.like-btn:hover .like-icon { color: #c0392b; }
.like-icon { font-size: 16px; }
.no-comment { text-align: center; color: #999; padding: 30px; }
.footer { background: #333; color: #fff; padding: 30px 0; text-align: center; margin-top: 50px; }

.preview-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.8); display: flex; justify-content: center; align-items: center; z-index: 1000; }
.preview-overlay img { max-width: 90%; max-height: 90%; border-radius: 8px; }
.close-btn { position: absolute; top: 20px; right: 20px; color: #fff; font-size: 30px; cursor: pointer; background: none; border: none; }
.close-btn:hover { color: #c0392b; }
</style>