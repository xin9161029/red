<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <div class="add-form">
      <h3>{{ news.id ? '编辑新闻' : '添加新闻' }}</h3>
      <form>
        <div class="form-group">
          <label>标题</label>
          <input v-model="news.title" type="text" required>
        </div>
        <div class="form-group">
          <label>作者</label>
          <input v-model="news.author" type="text">
        </div>
        <div class="form-group">
          <label>新闻图片（可多选，点击图片可设为封面）</label>
          <div class="image-upload">
            <input type="file" accept="image/*" multiple @change="handleImageUpload" class="file-input">
            <button type="button" class="upload-btn" @click="triggerFileInput">选择图片</button>
            <span class="hint">支持多选，按住Ctrl可选择多张图片</span>
          </div>
          <div v-if="news.imageList && news.imageList.length > 0" class="image-preview-list">
            <div v-for="(img, index) in news.imageList" :key="index" 
                 class="image-preview-item" 
                 :class="{ 'cover-selected': news.image === img }">
              <img :src="getImageUrl(img)" :alt="'图片' + (index + 1)" @click="setCover(index)" />
              <div class="image-actions">
                <span v-if="news.image === img" class="cover-label">封面</span>
                <button type="button" class="set-cover-btn" v-if="news.image !== img" @click.stop="setCover(index)">设为封面</button>
                <button type="button" class="remove-btn" @click.stop="removeImage(index)">移除</button>
              </div>
            </div>
          </div>
        </div>
        <div class="form-group">
          <label>内容</label>
          <textarea v-model="news.content" required></textarea>
        </div>
        <button type="button" class="btn" @click="news.id ? handleUpdate() : handleAdd()">{{ news.id ? '保存' : '添加' }}</button>
        <button type="button" class="btn btn-cancel" @click="resetForm" v-if="news.id">取消</button>
      </form>
    </div>
    <div class="table-container">
      <table>
        <thead>
          <tr><th>ID</th><th>标题</th><th>作者</th><th>封面</th><th>发布时间</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="news in page.list" :key="news.id">
            <td>{{ news.id }}</td>
            <td>{{ news.title }}</td>
            <td>{{ news.author }}</td>
            <td>
              <img v-if="news.image" :src="getImageUrl(news.image)" class="small-img" :alt="news.title">
              <span v-else>-</span>
            </td>
            <td>{{ news.createTime }}</td>
            <td>
              <span :class="'status-badge status-' + (news.status === 1 ? '已发布' : '已下架')">
                {{ news.status === 1 ? '已发布' : '已下架' }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button @click="editNews(news)">编辑</button>
                <button @click="deleteNews(news.id)">删除</button>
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
  name: 'NewsManage',
  data() {
    return {
      news: { title: '', author: '', content: '', image: '', images: '', imageList: [] },
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: '',
      fileInputRef: null
    }
  },
  mounted() {
    this.loadNews(1)
  },
  methods: {
    async loadNews(pageNum) {
      try {
        const res = await authFetch(`/api/admin/news?pageNum=${pageNum}`)
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载新闻失败', error)
      }
    },
    triggerFileInput() {
      const fileInput = document.querySelector('.file-input')
      if (fileInput) {
        fileInput.click()
      }
    },
    handleImageUpload(event) {
      const files = event.target.files
      if (!files || files.length === 0) return

      Array.from(files).forEach(file => {
        const formData = new FormData()
        formData.append('file', file)

        fetch('/api/upload', {
          method: 'POST',
          headers: { 'Accept': 'application/json', 'Authorization': localStorage.getItem('adminToken') || '' },
          body: formData
        })
        .then(res => res.json())
        .then(data => {
          if (data.success) {
            const fileName = data.fileName
            this.news.imageList.push(fileName)
            if (!this.news.image) {
              this.news.image = fileName
            }
            if (this.news.images) {
              this.news.images += ',' + fileName
            } else {
              this.news.images = fileName
            }
          } else {
            this.error = data.message || '图片上传失败'
            setTimeout(() => { this.error = '' }, 2000)
          }
        })
        .catch(error => {
          this.error = '图片上传失败: ' + error.message
          setTimeout(() => { this.error = '' }, 2000)
        })
      })
    },
    setCover(index) {
      const coverImg = this.news.imageList[index]
      this.news.image = coverImg
      
      const imagesArray = [...this.news.imageList]
      imagesArray.splice(index, 1)
      imagesArray.unshift(coverImg)
      this.news.imageList = imagesArray
      this.news.images = imagesArray.join(',')
      
      this.success = '封面设置成功'
      setTimeout(() => { this.success = '' }, 2000)
    },
    removeImage(index) {
      const removedImg = this.news.imageList[index]
      this.news.imageList.splice(index, 1)
      
      if (this.news.images) {
        const imagesArray = this.news.imageList
        this.news.images = imagesArray.join(',')
        
        if (removedImg === this.news.image) {
          if (imagesArray.length > 0) {
            this.news.image = imagesArray[0]
          } else {
            this.news.image = ''
          }
        }
      }
    },
    async handleAdd() {
      if (!this.news.title || !this.news.content) {
        this.error = '请填写标题和内容'
        return
      }
      try {
        const formData = new FormData()
        formData.append('action', 'add')
        formData.append('title', this.news.title)
        formData.append('author', this.news.author)
        formData.append('content', this.news.content)
        formData.append('image', this.news.image || '')
        formData.append('images', this.news.images || '')
        formData.append('status', '1')

        const res = await authFetch('/api/admin/news', {
          method: 'POST',
          body: formData
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '添加成功'
          this.resetForm()
          this.loadNews(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        this.error = '添加失败: ' + error.message
      }
    },
    async handleUpdate() {
      if (!this.news.title || !this.news.content) {
        this.error = '请填写标题和内容'
        return
      }
      try {
        const formData = new FormData()
        formData.append('action', 'update')
        formData.append('id', this.news.id)
        formData.append('title', this.news.title)
        formData.append('author', this.news.author)
        formData.append('content', this.news.content)
        formData.append('image', this.news.image || '')
        formData.append('images', this.news.images || '')
        formData.append('status', this.news.status || '1')

        const res = await authFetch('/api/admin/news', {
          method: 'POST',
          body: formData
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '更新成功'
          this.resetForm()
          this.loadNews(1)
        } else {
          this.error = data.message || '更新失败'
        }
      } catch (error) {
        this.error = '更新失败: ' + error.message
      }
    },
    editNews(news) {
      this.news = { ...news }
      this.news.imageList = []
      if (news.images) {
        news.images.split(',').forEach(img => {
          if (img.trim()) {
            this.news.imageList.push(img.trim())
          }
        })
      } else if (news.image) {
        this.news.imageList.push(news.image)
      }
    },
    async deleteNews(id) {
      if (!confirm('确定删除该新闻吗？')) return
      try {
        const res = await authFetch(`/api/admin/news?action=delete&id=${id}`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadNews(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    resetForm() {
      this.news = { title: '', author: '', content: '', image: '', images: '', imageList: [] }
      const fileInput = document.querySelector('.file-input')
      if (fileInput) {
        fileInput.value = ''
      }
    },
    getImageUrl(image) {
      if (!image) return ''
      if (image.startsWith('http') || image.startsWith('data:')) {
        return image
      }
      return `/images/${image}`
    },
    changePage(pageNum) {
      this.loadNews(pageNum)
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
.form-group input, .form-group textarea {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 15px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}
.form-group input:focus, .form-group textarea:focus {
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
.hint {
  color: #999;
  font-size: 13px;
}
.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 20px;
}
.image-preview-item {
  position: relative;
  width: 160px;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
}
.image-preview-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.15);
}
.image-preview-item img {
  width: 100%;
  height: 110px;
  object-fit: cover;
  border: 2px solid #e0e0e0;
  transition: all 0.3s;
}
.image-preview-item.cover-selected img {
  border-color: #DC143C;
  box-shadow: 0 0 15px rgba(220,20,60,0.4);
}
.image-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0,0,0,0.7);
  padding: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.cover-label {
  background: linear-gradient(135deg, #DC143C 0%, #8B0000 100%);
  color: #fff;
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 4px;
  font-weight: 500;
}
.set-cover-btn {
  padding: 4px 10px;
  background: #3498db;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: background 0.3s ease;
}
.set-cover-btn:hover {
  background: #2980b9;
}
.remove-btn {
  padding: 4px 10px;
  background: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: background 0.3s ease;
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
  padding: 16px 15px;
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
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}
.status-已发布 {
  background: rgba(39,174,96,0.15);
  color: #27ae60;
}
.status-已下架 {
  background: rgba(149,165,166,0.15);
  color: #95a5a6;
}
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 8px;
}
.action-buttons button {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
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
  background: #e74c3c;
  color: #fff;
}
.action-buttons button:nth-child(2):hover {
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