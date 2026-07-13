<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <div class="add-form">
      <h3>{{ story.id ? '编辑故事' : '添加故事' }}</h3>
      <form>
        <div class="form-group">
          <label>标题</label>
          <input v-model="story.title" type="text" required>
        </div>
        <div class="form-group">
          <label>英雄名称</label>
          <input v-model="story.heroName" type="text" placeholder="如：雷锋">
        </div>
        <div class="form-group">
          <label>英雄头像</label>
          <div class="image-upload">
            <input type="file" accept="image/*" @change="handleImageUpload" class="file-input">
            <button type="button" class="upload-btn" @click="triggerFileInput">选择头像</button>
          </div>
          <div v-if="story.image" class="image-preview">
            <img :src="getImageUrl(story.image)" :alt="story.heroName" class="preview">
            <button type="button" class="remove-btn" @click="removeImage">移除图片</button>
          </div>
          <div v-else class="image-preview-placeholder">
            <img src="/images/1.png" alt="默认头像" class="preview">
          </div>
        </div>
        <div class="form-group">
          <label>分类</label>
          <input v-model="story.category" type="text">
        </div>
        <div class="form-group">
          <label>内容</label>
          <textarea v-model="story.content" required></textarea>
        </div>
        <button type="button" class="btn" @click="story.id ? handleEdit() : handleAdd()">{{ story.id ? '保存' : '添加' }}</button>
        <button type="button" class="btn btn-cancel" @click="resetForm" v-if="story.id">取消</button>
      </form>
    </div>
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>英雄名称</th>
            <th>头像</th>
            <th>分类</th>
            <th>浏览量</th>
            <th>状态</th>
            <th>置顶</th>
            <th>发布时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="story in page.list" :key="story.id">
            <td>{{ story.id }}</td>
            <td>{{ story.title }}</td>
            <td>{{ story.heroName }}</td>
            <td><img :src="getImageUrl(story.image)" class="small-img" :alt="story.heroName"></td>
            <td>{{ story.category }}</td>
            <td>{{ story.viewCount }}</td>
            <td>
              <span :class="story.status === 1 ? 'status-badge status-approved' : 'status-badge status-pending'">
                {{ story.status === 1 ? '已审核' : '待审核' }}
              </span>
            </td>
            <td>
              <span :class="story.isTop === 1 ? 'status-badge status-top' : 'status-badge status-normal'">
                {{ story.isTop === 1 ? '已置顶' : '普通' }}
              </span>
            </td>
            <td>{{ formatTime(story.createTime) }}</td>
            <td>
              <div class="action-buttons">
                <button @click="editStory(story)">编辑</button>
                <button @click="handleAudit(story.id, story.status === 1 ? 0 : 1)">
                  {{ story.status === 1 ? '取消审核' : '审核通过' }}
                </button>
                <button @click="handleTop(story.id, story.isTop === 1 ? 0 : 1)">
                  {{ story.isTop === 1 ? '取消置顶' : '置顶' }}
                </button>
                <button @click="deleteStory(story.id)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="pagination">
      <button v-if="page.hasPreviousPage" @click="changePage(page.currentPage - 1)">上一页</button>
      <span v-for="i in page.totalPage" :key="i" :class="{ active: i === page.currentPage }" @click="changePage(i)">{{ i }}</span>
      <button v-if="page.hasNextPage" @click="changePage(page.currentPage + 1)">下一页</button>
    </div>
  </div>
</template>

<script>
import { authFetch } from '../auth'

export default {
  name: 'StoryManage',
  data() {
    return {
      story: { id: '', title: '', heroName: '', image: '', category: '', content: '', status: 0, isTop: 0 },
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadStories(1)
  },
  methods: {
    async loadStories(pageNum) {
      try {
        const res = await authFetch(`/api/admin/story?pageNum=${pageNum}`)
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载故事失败', error)
      }
    },
    async handleAdd() {
      try {
        console.log('handleAdd called, story data:', this.story)
        
        const params = new URLSearchParams()
        params.append('action', 'add')
        params.append('title', this.story.title)
        params.append('heroName', this.story.heroName)
        params.append('image', this.story.image)
        params.append('category', this.story.category)
        params.append('content', this.story.content)
        params.append('status', '0')
        params.append('isTop', '0')
        
        console.log('Sending request to:', '/api/admin/story')
        console.log('Request body:', params.toString())
        
        const res = await authFetch('/api/admin/story', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        
        console.log('Response status:', res.status)
        console.log('Response headers:', res.headers)
        
        const text = await res.text()
        console.log('Response text:', text)
        
        const data = JSON.parse(text)
        if (data.success) {
          this.success = data.message || '添加成功'
          this.resetForm()
          this.loadStories(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        console.error('Add error:', error)
        this.error = '添加失败: ' + error.message
      }
    },
    async handleEdit() {
      try {
        const params = new URLSearchParams()
        params.append('action', 'update')
        params.append('id', this.story.id)
        params.append('title', this.story.title)
        params.append('heroName', this.story.heroName)
        params.append('image', this.story.image)
        params.append('category', this.story.category)
        params.append('content', this.story.content)
        params.append('status', this.story.status)
        params.append('isTop', this.story.isTop)
        
        const res = await authFetch('/api/admin/story', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '修改成功'
          this.resetForm()
          this.loadStories(1)
        } else {
          this.error = data.message || '修改失败'
        }
      } catch (error) {
        this.error = '修改失败: ' + error.message
      }
    },
    editStory(story) {
      this.story = { ...story }
    },
    resetForm() {
      this.story = { id: '', title: '', heroName: '', image: '', category: '', content: '', status: 0, isTop: 0 }
    },
    async handleAudit(id, status) {
      try {
        const params = new URLSearchParams()
        params.append('action', 'audit')
        params.append('id', id)
        params.append('status', status)
        
        const res = await authFetch('/api/admin/story', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '审核成功'
          this.loadStories(1)
        } else {
          this.error = data.message || '审核失败'
        }
      } catch (error) {
        this.error = '审核失败: ' + error.message
      }
    },
    async handleTop(id, isTop) {
      try {
        const params = new URLSearchParams()
        params.append('action', 'top')
        params.append('id', id)
        params.append('isTop', isTop)
        
        const res = await authFetch('/api/admin/story', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          body: params
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '操作成功'
          this.loadStories(1)
        } else {
          this.error = data.message || '操作失败'
        }
      } catch (error) {
        this.error = '操作失败'
      }
    },
    async deleteStory(id) {
      if (!confirm('确定删除该故事吗？')) return
      try {
        const res = await authFetch(`/api/admin/story?action=delete&id=${id}`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadStories(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadStories(pageNum)
    },
    triggerFileInput() {
      const fileInput = document.querySelector('.file-input')
      if (fileInput) {
        fileInput.click()
      }
    },
    async handleImageUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      try {
        const formData = new FormData()
        formData.append('file', file)
        const res = await fetch('/api/upload', {
          method: 'POST',
          headers: { 'Accept': 'application/json', 'Authorization': localStorage.getItem('adminToken') || '' },
          body: formData
        })
        const data = await res.json()
        if (data.success) {
          this.story.image = data.fileName
          this.success = '头像上传成功'
          setTimeout(() => { this.success = '' }, 2000)
        } else {
          this.error = data.message || '上传失败'
          setTimeout(() => { this.error = '' }, 2000)
        }
      } catch (error) {
        this.error = '上传失败: ' + error.message
        setTimeout(() => { this.error = '' }, 2000)
      }
    },
    removeImage() {
      this.story.image = ''
      const fileInput = document.querySelector('.file-input')
      if (fileInput) {
        fileInput.value = ''
      }
    },
    getImageUrl(image) {
      if (!image) return '/images/1.png'
      return `/images/${image}`
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString()
    }
  }
}
</script>

<style scoped>
.content {
  padding: 35px;
}
.success {
  color: #27ae60;
  margin-bottom: 15px;
  padding: 12px 18px;
  background: rgba(39,174,96,0.1);
  border-radius: 8px;
  border-left: 4px solid #27ae60;
}
.error {
  color: #c0392b;
  margin-bottom: 15px;
  padding: 12px 18px;
  background: rgba(192,57,43,0.1);
  border-radius: 8px;
  border-left: 4px solid #c0392b;
}
.add-form {
  background: #fff;
  padding: 35px;
  border-radius: 16px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
}
.add-form h3 {
  margin-bottom: 25px;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 15px;
}
.form-group {
  margin-bottom: 22px;
}
.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #333;
  font-size: 14px;
}
.form-group input, .form-group textarea, .form-group select {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 15px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}
.form-group input:focus, .form-group textarea:focus, .form-group select:focus {
  outline: none;
  border-color: #DC143C;
  box-shadow: 0 0 0 3px rgba(220,20,60,0.1);
}
.form-group textarea {
  height: 140px;
  resize: none;
}
.file-input {
  display: none;
}
.image-upload {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}
.upload-btn {
  padding: 12px 25px;
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(52,152,219,0.3);
}
.upload-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(52,152,219,0.4);
}
.image-preview {
  display: flex;
  align-items: center;
  gap: 20px;
}
.image-preview .preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.image-preview-placeholder {
  display: flex;
  align-items: center;
}
.image-preview-placeholder .preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 10px;
  opacity: 0.5;
  border: 2px dashed #ddd;
}
.remove-btn {
  padding: 10px 20px;
  background: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}
.remove-btn:hover {
  background: #c0392b;
}
.btn {
  padding: 14px 35px;
  background: linear-gradient(135deg, #DC143C 0%, #8B0000 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  margin-right: 15px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(220,20,60,0.3);
}
.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(220,20,60,0.4);
}
.btn-cancel {
  background: #95a5a6;
  box-shadow: none;
}
.btn-cancel:hover {
  background: #7f8c8d;
  transform: translateY(0);
}
.table-container {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
  overflow: hidden;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th {
  padding: 18px 15px;
  text-align: center;
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  color: #555;
  font-weight: 600;
  font-size: 14px;
  position: sticky;
  top: 0;
}
td {
  padding: 16px 12px;
  text-align: center;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.3s ease;
}
tbody tr:hover td {
  background: #fafafa;
}
.small-img {
  width: 55px;
  height: 55px;
  object-fit: cover;
  border-radius: 8px;
}
.status-badge {
  display: inline-block;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}
.status-approved {
  background: rgba(39,174,96,0.15);
  color: #27ae60;
}
.status-pending {
  background: rgba(243,156,18,0.15);
  color: #f39c12;
}
.status-top {
  background: rgba(220,20,60,0.15);
  color: #DC143C;
}
.status-normal {
  background: rgba(149,165,166,0.15);
  color: #95a5a6;
}
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 6px;
}
.action-buttons button {
  padding: 7px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
}
.action-buttons button:nth-child(1) {
  background: #3498db;
  color: #fff;
}
.action-buttons button:nth-child(1):hover {
  background: #2980b9;
}
.action-buttons button:nth-child(2) {
  background: #27ae60;
  color: #fff;
}
.action-buttons button:nth-child(2):hover {
  background: #229954;
}
.action-buttons button:nth-child(3) {
  background: #f39c12;
  color: #fff;
}
.action-buttons button:nth-child(3):hover {
  background: #e67e22;
}
.action-buttons button:nth-child(4) {
  background: #e74c3c;
  color: #fff;
}
.action-buttons button:nth-child(4):hover {
  background: #c0392b;
}
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 35px;
  padding: 20px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.06);
}
.pagination button {
  padding: 10px 18px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  background: #fff;
  color: #555;
  font-size: 14px;
  transition: all 0.3s ease;
}
.pagination button:hover {
  background: #DC143C;
  color: #fff;
  border-color: #DC143C;
}
.pagination span {
  padding: 10px 18px;
  cursor: pointer;
  border-radius: 8px;
  font-size: 14px;
  color: #555;
  transition: all 0.3s ease;
}
.pagination span:hover {
  background: #f0f0f0;
}
.pagination span.active {
  background: #DC143C;
  color: #fff;
}
</style>