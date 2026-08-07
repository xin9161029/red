<template>
  <div class="index-content">
    <div class="page-header">
      <h2>管理面板</h2>
      <p class="page-subtitle">实时数据概览</p>
    </div>
    <div class="stats">
      <div class="stat-item">
        <div class="stat-icon user-icon">👥</div>
        <div class="stat-info">
          <div class="number">{{ stats.userCount }}</div>
          <div class="label">用户总数</div>
        </div>
      </div>
      <div class="stat-item">
        <div class="stat-icon news-icon">📰</div>
        <div class="stat-info">
          <div class="number">{{ stats.newsCount }}</div>
          <div class="label">新闻总数</div>
        </div>
      </div>
      <div class="stat-item">
        <div class="stat-icon story-icon">📖</div>
        <div class="stat-info">
          <div class="number">{{ stats.storyCount }}</div>
          <div class="label">故事总数</div>
        </div>
      </div>
      <div class="stat-item">
        <div class="stat-icon order-icon">📦</div>
        <div class="stat-info">
          <div class="number">{{ stats.orderCount }}</div>
          <div class="label">订单总数</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { authFetch } from '../auth'

export default {
  name: 'AdminIndex',
  data() {
    return {
      stats: { userCount: 0, newsCount: 0, storyCount: 0, orderCount: 0 }
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await authFetch('/api/admin?action=stats')
        const data = await res.json()
        if (data.success && data.data) {
          this.stats.userCount = data.data.userCount || 0
          this.stats.newsCount = data.data.newsCount || 0
          this.stats.storyCount = data.data.storyCount || 0
          this.stats.orderCount = data.data.orderCount || 0
        }
      } catch (error) {
        console.error('加载统计数据失败', error)
      }
    }
  }
}
</script>

<style scoped>
.index-content {
  padding: 0;
}
.page-header {
  margin-bottom: 35px;
}
.page-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}
.page-subtitle {
  font-size: 14px;
  color: #999;
  margin-top: 8px;
}
.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 25px;
}
.stat-item {
  background: #fff;
  padding: 25px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s ease;
}
.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.12);
}
.stat-icon {
  width: 55px;
  height: 55px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}
.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.news-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}
.story-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}
.order-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}
.stat-info {
  flex: 1;
}
.number {
  font-size: 36px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}
.label {
  font-size: 13px;
  color: #999;
  margin-top: 5px;
}
@media (max-width: 1200px) {
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 600px) {
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>
