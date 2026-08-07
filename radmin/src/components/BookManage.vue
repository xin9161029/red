<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <div class="add-form">
      <h3>{{ book.id ? '编辑书籍' : '添加书籍' }}</h3>

      <form @submit.prevent="console.log('FORM SUBMIT triggered'); book.id ? handleUpdate() : handleAdd()">

        <div class="form-group">
          <label>书名</label>
          <input v-model="book.name" type="text" required>
        </div>
        <div class="form-group">
          <label>作者</label>
          <input v-model="book.author" type="text" required>
        </div>
        <div class="form-group">
          <label>价格</label>
          <input v-model="book.price" type="number" step="0.01" required>
        </div>
        <div class="form-group">
          <label>库存</label>
          <input v-model="book.stock" type="number" required>
        </div>
        <div class="form-group">
          <label>描述</label>
          <textarea v-model="book.description"></textarea>
        </div>
        <div class="form-group">
          <label>封面图片（拍照识别）</label>
          <div class="camera-section">
            <div class="camera-buttons">
              <button type="button" class="camera-btn" @click="openCamera">📷 拍照识别</button>
              <input type="file" accept="image/*" capture="camera" ref="cameraInput" @change="handleImageUpload" style="display:none">
            </div>
            <div v-if="uploading" class="uploading-tip">
              <span class="loading-spinner"></span> 正在上传图片...
            </div>
            <div v-if="recognizing" class="uploading-tip">
              <span class="loading-spinner"></span> 正在识别书名和作者...
            </div>
            <div v-if="ocrResults && ocrResults.length > 0" class="ocr-results">
              <h4>识别结果（点击选择）:</h4>
              <div class="ocr-tags">
                <span 
                  v-for="(result, index) in ocrResults" 
                  :key="index" 
                  class="ocr-tag"
                  :class="{ selected: book.name === result || book.author === result }"
                  @click="selectOcrResult(result)"
                >{{ result }}</span>
              </div>
            </div>
            <div v-if="book.image" class="image-preview">
              <img :src="'/api/images/' + book.image" :alt="book.name">
              <button type="button" class="remove-btn" @click="removeImage">移除图片</button>
            </div>
          </div>
        </div>
        <button type="submit" class="btn" @click="console.log('BUTTON CLICKED')">{{ book.id ? '保存修改' : '添加' }}</button>
        <button type="button" class="btn btn-cancel" @click="cancelEdit">取消</button>
      </form>
    </div>
    <div class="table-container">
      <table>
        <thead>
          <tr><th>ID</th><th>封面</th><th>书名</th><th>作者</th><th>价格</th><th>库存</th><th>销量</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="book in page.list" :key="book.id">
            <td>{{ book.id }}</td>
            <td>
              <img v-if="book.image" :src="'/api/images/' + book.image" :alt="book.name" class="thumb">
              <span v-else>无图片</span>
            </td>
            <td>{{ book.name }}</td>
            <td>{{ book.author }}</td>
            <td>¥{{ book.price }}</td>
            <td>{{ book.stock }}</td>
            <td>{{ book.sales }}</td>
            <td>
              <span :class="'status-badge status-' + (book.status === 1 ? '上架' : '下架')">
                {{ book.status === 1 ? '上架' : '下架' }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button @click="editBook(book)">编辑</button>
                <button @click="toggleStatus(book)">{{ book.status === 1 ? '下架' : '上架' }}</button>
                <button @click="deleteBook(book.id)">删除</button>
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
  name: 'BookManage',
  data() {
    return {
      book: { id: null, name: '', author: '', price: 0, stock: 0, description: '', image: '', status: 1 },
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: '',
      uploading: false,
      recognizing: false,
      ocrResults: []
    }
  },
  mounted() {
    this.loadBooks(1)
  },
  methods: {
    async loadBooks(pageNum) {
      try {
        const res = await authFetch(`/api/admin/book?pageNum=${pageNum}`)
        const text = await res.text()
        console.log('raw response:', text)
        const data = JSON.parse(text)
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载书籍失败', error)
      }
    },
    openCamera() {
      this.$refs.cameraInput.click()
    },
    selectOcrResult(text) {
      if (!this.book.name) {
        this.book.name = text
      } else if (!this.book.author) {
        this.book.author = text
      } else {
        this.book.name = text
      }
    },
    async recognizeBookInfo(file) {
      try {
        const formData = new FormData()
        formData.append('file', file)
        const res = await fetch('/api/admin/ocr', {
          method: 'POST',
          headers: { 'Accept': 'application/json' },
          credentials: 'include',
          body: formData
        })
        const data = await res.json()
        console.log('百度OCR识别结果:', data)
        
        if (!data.success || !data.result) {
          this.error = data.message || '识别失败'
          this.ocrResults = []
          return
        }
        
        const ocrResult = data.result
        const wordsResult = ocrResult.words_result || []
        
        if (wordsResult.length === 0) {
          this.error = '未识别到文字，请手动填写'
          this.ocrResults = []
          return
        }
        
        const lines = wordsResult.map(w => w.words.trim()).filter(w => w.length > 0)
        this.ocrResults = lines
        console.log('识别到的文字行:', lines)
        
        let bookName = ''
        let author = ''
        
        const noisePatterns = [
          /^版次/, /^印次/, /^定价/, /^价格/, /^ISBN/, /^出版/, /^社/, /^号/,
          /^装帧/, /^开本/, /^页数/, /^字数/, /^纸张/, /^印张/, /^版次/, /^印数/
        ]
        
        const isNoise = (text) => {
          return noisePatterns.some(p => p.test(text)) || /^\d+[.、]/.test(text)
        }
        
        for (const line of lines) {
          if (!isNoise(line) && line.length >= 2 && line.length <= 30 && !/^\d+$/.test(line)) {
            bookName = line
            break
          }
        }
        
        for (const line of lines) {
          if (/著|主编|作者|编著|编写|撰/.test(line)) {
            author = line.replace(/著$|主编$|作者$|编著$|编写$|撰$|著,|主编,/g, '').replace(/[（(].*?[）)]/g, '').trim()
            if (author.length >= 2 && author.length <= 20) break
            author = ''
          }
        }
        
        if (!author) {
          let count = 0
          for (const line of lines) {
            if (!isNoise(line) && line.length >= 2 && line.length <= 15 && line !== bookName) {
              count++
              if (count === 2) {
                author = line
                break
              }
            }
          }
        }
        
        if (bookName) {
          this.book.name = bookName
          this.success = '识别成功，可点击标签修改'
        }
        if (author) {
          this.book.author = author
        }
        if (!bookName && !author) {
          this.error = '未能识别书名和作者，请从识别结果中选择或手动填写'
        }
      } catch (error) {
        console.error('OCR识别失败:', error)
        this.error = 'OCR识别失败，请手动填写'
        this.ocrResults = []
      }
    },
    //处理图片上传
    async handleImageUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      this.uploading = true
      this.ocrProgress = 0
      try {
        const formData = new FormData()
        formData.append('file', file)
        //post
        const res = await fetch('/api/upload', {
          method: 'POST',
          headers: { 'Accept': 'application/json', 'Authorization': localStorage.getItem('adminToken') || '' },
          body: formData
        })
        const data = await res.json()
        if (data.success) {
          this.book.image = data.fileName
          this.uploading = false
          this.recognizing = true
          await this.recognizeBookInfo(file)//ocr识别
          this.recognizing = false
        } else {
          this.error = data.message || '上传失败'
        }
      } catch (error) {
        this.error = '上传失败'
      } finally {
        this.uploading = false
        this.recognizing = false
        event.target.value = ''//清空文件输入
      }
    },
    //移除图片
    removeImage() {
      this.book.image = ''
    },
    //处理添加
      async handleAdd() {
        console.log('handleAdd called, book:', JSON.stringify(this.book))
        try {
        const res = await authFetch('/api/admin/book', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          body: `action=add&name=${encodeURIComponent(this.book.name)}&author=${encodeURIComponent(this.book.author)}&price=${this.book.price}&stock=${this.book.stock}&description=${encodeURIComponent(this.book.description)}&image=${encodeURIComponent(this.book.image || '')}&status=${this.book.status}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '添加成功'
          this.book = { id: null, name: '', author: '', price: 0, stock: 0, description: '', image: '', status: 1 }
          this.loadBooks(1)
        } else {
          this.error = data.message || '添加失败'
        }
      } catch (error) {
        this.error = '添加失败'
      }
    },
    editBook(book) {
      this.book = { ...book }
    },
    cancelEdit() {
      this.book = { id: null, name: '', author: '', price: 0, stock: 0, description: '', image: '', status: 1 }
    },
    async handleUpdate() {
      try {
        const res = await authFetch('/api/admin/book', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          body: `action=update&id=${this.book.id}&name=${encodeURIComponent(this.book.name)}&author=${encodeURIComponent(this.book.author)}&price=${this.book.price}&stock=${this.book.stock}&sales=${this.book.sales || 0}&description=${encodeURIComponent(this.book.description)}&image=${encodeURIComponent(this.book.image || '')}&status=${this.book.status}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '更新成功'
          this.book = { id: null, name: '', author: '', price: 0, stock: 0, description: '', image: '', status: 1 }
          this.loadBooks(1)
        } else {
          this.error = data.message || '更新失败'
        }
      } catch (error) {
        this.error = '更新失败'
      }
    },
    async toggleStatus(book) {
      try {
        const newStatus = book.status === 1 ? 0 : 1
        const res = await authFetch('/api/admin/book', {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          body: `action=update&id=${book.id}&name=${encodeURIComponent(book.name)}&author=${encodeURIComponent(book.author)}&price=${book.price}&stock=${book.stock}&sales=${book.sales || 0}&description=${encodeURIComponent(book.description)}&image=${encodeURIComponent(book.image || '')}&status=${newStatus}`
        })
        const data = await res.json()
        if (data.success) {
          this.success = newStatus === 1 ? '上架成功' : '下架成功'
          this.loadBooks(1)
        } else {
          this.error = data.message || '操作失败'
        }
      } catch (error) {
        this.error = '操作失败'
      }
    },
    async deleteBook(id) {
      if (!confirm('确定删除该书吗？')) return
      try {
        const res = await authFetch(`/api/admin/book?action=delete&id=${id}`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '删除成功'
          this.loadBooks(1)
        } else {
          this.error = data.message || '删除失败'
        }
      } catch (error) {
        this.error = '删除失败'
      }
    },
    changePage(pageNum) {
      this.loadBooks(pageNum)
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
  height: 120px;
  resize: none;
}
.image-preview {
  margin-top: 15px;
  display: flex;
  align-items: center;
  gap: 20px;
}
.camera-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.camera-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 30px;
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(52,152,219,0.3);
}
.camera-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(52,152,219,0.4);
}
.uploading-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #3498db;
  font-size: 14px;
}
.loading-spinner {
  display: inline-block;
  width: 18px;
  height: 18px;
  border: 3px solid #3498db;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.image-preview img {
  width: 140px;
  height: 180px;
  border-radius: 10px;
  object-fit: cover;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.remove-btn {
  padding: 10px 20px;
  background: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}
.remove-btn:hover {
  background: #c0392b;
}
.ocr-results {
  margin-top: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  border: 1px solid #e9ecef;
}
.ocr-results h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #666;
}
.ocr-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.ocr-tag {
  padding: 6px 14px;
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 20px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
}
.ocr-tag:hover {
  background: #3498db;
  color: #fff;
  border-color: #3498db;
}
.ocr-tag.selected {
  background: #e74c3c;
  color: #fff;
  border-color: #e74c3c;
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
.thumb {
  width: 55px;
  height: 75px;
  border-radius: 6px;
  object-fit: cover;
}
.status-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}
.status-上架 {
  background: rgba(39,174,96,0.15);
  color: #27ae60;
}
.status-下架 {
  background: rgba(192,57,43,0.15);
  color: #c0392b;
}
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 8px;
}
.action-buttons button {
  padding: 8px 14px;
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
  background: #f39c12;
  color: #fff;
}
.action-buttons button:nth-child(2):hover {
  background: #e67e22;
}
.action-buttons button:nth-child(3) {
  background: #e74c3c;
  color: #fff;
}
.action-buttons button:nth-child(3):hover {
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