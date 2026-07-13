<template>
  <div class="content">
    <div v-if="success" class="success">{{ success }}</div>
    <div v-if="error" class="error">{{ error }}</div>
    <div class="table-container">
      <table>
        <thead>
          <tr><th>ID</th><th>订单编号</th><th>用户名</th><th>书籍名称</th><th>数量</th><th>总价</th><th>状态</th><th>下单时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="order in page.list" :key="order.id">
            <td>{{ order.id }}</td>
            <td>{{ order.orderNo }}</td>
            <td>{{ order.username }}</td>
            <td>{{ order.bookName }}</td>
            <td>{{ order.quantity }}</td>
            <td>¥{{ order.totalPrice }}</td>
            <td>
              <span :class="'status-badge status-' + (order.status === 0 ? '待发货' : '已发货')">
                {{ order.status === 0 ? '待发货' : '已发货' }}
              </span>
            </td>
            <td>{{ order.createTime }}</td>
            <td>
              <button v-if="order.status === 0" @click="shipOrder(order.id)" class="ship-btn">发货</button>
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
  name: 'OrderManage',
  data() {
    return {
      page: { list: [], totalPage: 1, currentPage: 1 },
      success: '',
      error: ''
    }
  },
  mounted() {
    this.loadOrders(1)
  },
  methods: {
    async loadOrders(pageNum) {
      try {
        const res = await authFetch(`/api/admin/order?pageNum=${pageNum}`)
        const data = await res.json()
        if (data.success) {
          this.page = { 
            list: data.page?.list || [], 
            totalPage: data.page?.totalPage || 1, 
            currentPage: data.page?.currentPage || pageNum 
          }
        }
      } catch (error) {
        console.error('加载订单失败', error)
      }
    },
    async shipOrder(id) {
      try {
        const res = await authFetch(`/api/admin/order?action=updateStatus&id=${id}&status=1`, {
          method: 'POST'
        })
        const data = await res.json()
        if (data.success) {
          this.success = data.message || '发货成功'
          this.loadOrders(1)
        } else {
          this.error = data.message || '发货失败'
        }
      } catch (error) {
        this.error = '发货失败'
      }
    },
    changePage(pageNum) {
      this.loadOrders(pageNum)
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
.status-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}
.status-待发货 {
  background: rgba(243,156,18,0.15);
  color: #f39c12;
}
.status-已发货 {
  background: rgba(39,174,96,0.15);
  color: #27ae60;
}
.ship-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(39,174,96,0.3);
}
.ship-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(39,174,96,0.4);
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