<template>
  <div class="orders-container">
    <div class="orders-header">
      <h1 class="page-title">新建订单</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showAddForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增订单
        </button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 搜索和筛选 -->
      <div class="search-filter">
        <div class="search-box">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="11" cy="11" r="8"></circle>
            <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
          </svg>
          <input type="text" v-model="searchKeyword" placeholder="搜索订单号或客户名称" class="search-input">
        </div>
        <div class="filter-box">
          <select v-model="statusFilter" class="filter-select">
            <option value="">全部状态</option>
            <option value="pending">待处理</option>
            <option value="processing">处理中</option>
            <option value="completed">已完成</option>
            <option value="cancelled">已取消</option>
          </select>
        </div>
      </div>

      <!-- 订单表单 -->
      <div v-if="showAddForm" class="add-form">
        <div class="form-header">
          <h3>新增订单</h3>
          <button class="close-btn" @click="showAddForm = false">×</button>
        </div>
        <form @submit.prevent="addOrder">
          <div class="form-grid">
            <div class="form-group">
              <label>客户名称</label>
              <input type="text" v-model="newOrder.customerName" required class="form-input">
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input type="tel" v-model="newOrder.customerPhone" required class="form-input">
            </div>
            <div class="form-group">
              <label>订单类型</label>
              <select v-model="newOrder.type" required class="form-select">
                <option value="retail">零售订单</option>
                <option value="wholesale">批发订单</option>
                <option value="online">线上订单</option>
              </select>
            </div>
            <div class="form-group">
              <label>支付方式</label>
              <select v-model="newOrder.paymentMethod" required class="form-select">
                <option value="cash">现金</option>
                <option value="alipay">支付宝</option>
                <option value="wechat">微信支付</option>
                <option value="card">银行卡</option>
              </select>
            </div>
          </div>

          <!-- 订单商品 -->
          <div class="order-items">
            <h4>订单商品</h4>
            <div v-for="(item, index) in newOrder.items" :key="index" class="order-item">
              <div class="item-grid">
                <div class="form-group">
                  <label>商品名称</label>
                  <input type="text" v-model="item.name" required class="form-input">
                </div>
                <div class="form-group">
                  <label>数量</label>
                  <input type="number" v-model="item.quantity" required min="1" class="form-input">
                </div>
                <div class="form-group">
                  <label>单价</label>
                  <input type="number" v-model="item.price" required min="0" step="0.01" class="form-input">
                </div>
                <div class="form-group">
                  <label>操作</label>
                  <button type="button" class="btn btn-danger btn-sm" @click="removeItem(index)">删除</button>
                </div>
              </div>
            </div>
            <button type="button" class="btn btn-secondary" @click="addItem">添加商品</button>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showAddForm = false">取消</button>
            <button type="submit" class="btn btn-primary">确认创建</button>
          </div>
        </form>
      </div>

      <!-- 订单列表 -->
      <div class="orders-list">
        <table class="orders-table">
          <thead>
            <tr>
              <th>订单号</th>
              <th>客户名称</th>
              <th>订单类型</th>
              <th>商品数量</th>
              <th>订单金额</th>
              <th>订单状态</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in filteredOrders" :key="order.id">
              <td>{{ order.orderId }}</td>
              <td>{{ order.customerName }}</td>
              <td>{{ getOrderTypeName(order.type) }}</td>
              <td>{{ order.items.length }}</td>
              <td>¥{{ calculateOrderTotal(order).toFixed(2) }}</td>
              <td>
                <span :class="`status-badge status-${order.status}`">
                  {{ getStatusName(order.status) }}
                </span>
              </td>
              <td>{{ order.createdAt }}</td>
              <td>
                <button class="btn btn-sm btn-primary" @click="viewOrder(order)">查看</button>
                <button class="btn btn-sm btn-secondary" @click="editOrder(order)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="cancelOrder(order.id)">取消</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <!-- 右侧边栏 -->
    <div class="sidebar">
      <!-- 订单统计 -->
      <div class="sidebar-card order-stats">
        <div class="sidebar-header">
          <h3 class="sidebar-title">订单统计</h3>
        </div>
        <div class="sidebar-content">
          <div class="stat-item">
            <div class="stat-label">总订单数</div>
            <div class="stat-value">{{ totalOrders }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">总订单金额</div>
            <div class="stat-value">¥{{ totalRevenue.toFixed(2) }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">平均订单金额</div>
            <div class="stat-value">¥{{ averageOrderValue.toFixed(2) }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">待处理订单</div>
            <div class="stat-value pending">{{ pendingOrdersCount }}</div>
          </div>
        </div>
      </div>

      <!-- 订单状态概览 -->
      <div class="sidebar-card order-status">
        <div class="sidebar-header">
          <h3 class="sidebar-title">订单状态概览</h3>
        </div>
        <div class="sidebar-content">
          <div class="status-list">
            <div v-for="(status, index) in orderStatusOverview" :key="index" class="status-item">
              <div class="status-info">
                <div class="status-name">{{ getStatusName(status.name) }}</div>
                <div class="status-count">{{ status.count }} 个订单</div>
              </div>
              <div class="status-bar">
                <div :class="`status-fill status-${status.name}`" :style="{ width: status.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 支付方式分布 -->
      <div class="sidebar-card payment-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">支付方式分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="payment-list">
            <div v-for="(payment, index) in paymentMethodDistribution" :key="index" class="payment-item">
              <div class="payment-info">
                <div class="payment-name">{{ getPaymentMethodName(payment.name) }}</div>
                <div class="payment-count">{{ payment.count }} 笔订单</div>
              </div>
              <div class="payment-bar">
                <div class="payment-fill" :style="{ width: payment.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 最近订单 -->
      <div class="sidebar-card recent-orders">
        <div class="sidebar-header">
          <h3 class="sidebar-title">最近订单</h3>
        </div>
        <div class="sidebar-content">
          <div class="recent-list">
            <div v-for="(order, index) in recentOrders" :key="index" class="recent-item">
              <div class="recent-info">
                <div class="recent-order-id">{{ order.orderId }}</div>
                <div class="recent-customer">{{ order.customerName }}</div>
                <div class="recent-amount">¥{{ calculateOrderTotal(order).toFixed(2) }}</div>
              </div>
              <span :class="`status-badge status-${order.status}`">
                {{ getStatusName(order.status) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

// 状态管理
const searchKeyword = ref('')
const statusFilter = ref('')
const showAddForm = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 新增订单数据
const newOrder = ref({
  customerName: '',
  customerPhone: '',
  type: 'retail',
  paymentMethod: 'cash',
  items: [
    { name: '', quantity: 1, price: 0 }
  ]
})

// 模拟订单数据
const orders = ref([
  {
    id: 1,
    orderId: 'ORD20240120001',
    customerName: '张三',
    customerPhone: '13800138000',
    type: 'retail',
    paymentMethod: 'alipay',
    status: 'completed',
    createdAt: '2024-01-20 09:30',
    items: [
      { name: '金龙鱼食用油', quantity: 2, price: 59.9 },
      { name: '伊利纯牛奶', quantity: 1, price: 69.9 }
    ]
  },
  {
    id: 2,
    orderId: 'ORD20240120002',
    customerName: '李四',
    customerPhone: '13900139000',
    type: 'wholesale',
    paymentMethod: 'bank',
    status: 'processing',
    createdAt: '2024-01-20 10:15',
    items: [
      { name: '可口可乐', quantity: 50, price: 2.5 },
      { name: '康师傅方便面', quantity: 30, price: 4.5 }
    ]
  },
  {
    id: 3,
    orderId: 'ORD20240120003',
    customerName: '王五',
    customerPhone: '13700137000',
    type: 'online',
    paymentMethod: 'wechat',
    status: 'pending',
    createdAt: '2024-01-20 11:20',
    items: [
      { name: '宝洁洗衣液', quantity: 2, price: 39.9 },
      { name: '蓝月亮洗手液', quantity: 3, price: 12.9 }
    ]
  },
  {
    id: 4,
    orderId: 'ORD20240120004',
    customerName: '赵六',
    customerPhone: '13600136000',
    type: 'retail',
    paymentMethod: 'cash',
    status: 'cancelled',
    createdAt: '2024-01-20 14:45',
    items: [
      { name: '海天酱油', quantity: 1, price: 19.9 }
    ]
  }
])

// 计算属性
const filteredOrders = computed(() => {
  let filtered = orders.value.filter(order => {
    const matchesKeyword = order.customerName.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          order.orderId.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesStatus = !statusFilter.value || order.status === statusFilter.value
    return matchesKeyword && matchesStatus
  })
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filtered.slice(start, end)
})

const totalPages = computed(() => {
  const filteredCount = orders.value.filter(order => {
    const matchesKeyword = order.customerName.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          order.orderId.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesStatus = !statusFilter.value || order.status === statusFilter.value
    return matchesKeyword && matchesStatus
  }).length
  return Math.ceil(filteredCount / pageSize.value)
})

// 方法
const getOrderTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    retail: '零售订单',
    wholesale: '批发订单',
    online: '线上订单'
  }
  return typeMap[type] || type
}

const getStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const calculateOrderTotal = (order: any) => {
  return order.items.reduce((total: number, item: any) => {
    return total + (item.quantity * item.price)
  }, 0)
}

const addItem = () => {
  newOrder.value.items.push({ name: '', quantity: 1, price: 0 })
}

const removeItem = (index: number) => {
  if (newOrder.value.items.length > 1) {
    newOrder.value.items.splice(index, 1)
  }
}

const addOrder = () => {
  const orderTotal = newOrder.value.items.reduce((total: number, item: any) => {
    return total + (item.quantity * item.price)
  }, 0)

  const newOrderItem = {
    id: orders.value.length + 1,
    orderId: `ORD${new Date().toISOString().slice(0, 10).replace(/-/g, '')}${String(orders.value.length + 1).padStart(3, '0')}`,
    customerName: newOrder.value.customerName,
    customerPhone: newOrder.value.customerPhone,
    type: newOrder.value.type,
    paymentMethod: newOrder.value.paymentMethod,
    status: 'pending',
    createdAt: new Date().toLocaleString('zh-CN'),
    items: [...newOrder.value.items]
  }
  
  orders.value.unshift(newOrderItem)
  showAddForm.value = false
  
  // 重置表单
  newOrder.value = {
    customerName: '',
    customerPhone: '',
    type: 'retail',
    paymentMethod: 'cash',
    items: [
      { name: '', quantity: 1, price: 0 }
    ]
  }
}

const viewOrder = (order: any) => {
  alert(`查看订单: ${order.orderId}`)
}

const editOrder = (order: any) => {
  alert(`编辑订单: ${order.orderId}`)
}

const cancelOrder = (id: number) => {
  if (confirm('确定要取消这个订单吗？')) {
    const order = orders.value.find(o => o.id === id)
    if (order) {
      order.status = 'cancelled'
    }
  }
}

// 计算属性 - 订单统计
const totalOrders = computed(() => {
  return orders.value.length
})

const totalRevenue = computed(() => {
  return orders.value.reduce((total, order) => {
    return total + calculateOrderTotal(order)
  }, 0)
})

const averageOrderValue = computed(() => {
  if (orders.value.length === 0) return 0
  return totalRevenue.value / orders.value.length
})

const pendingOrdersCount = computed(() => {
  return orders.value.filter(order => order.status === 'pending').length
})

// 订单状态概览
const orderStatusOverview = computed(() => {
  const statusMap = new Map<string, number>()
  
  // 计算每种状态的订单数量
  orders.value.forEach(order => {
    if (statusMap.has(order.status)) {
      statusMap.set(order.status, statusMap.get(order.status)! + 1)
    } else {
      statusMap.set(order.status, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = orders.value.length
  return Array.from(statusMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})

// 支付方式分布
const paymentMethodDistribution = computed(() => {
  const paymentMap = new Map<string, number>()
  
  // 计算每种支付方式的订单数量
  orders.value.forEach(order => {
    if (paymentMap.has(order.paymentMethod)) {
      paymentMap.set(order.paymentMethod, paymentMap.get(order.paymentMethod)! + 1)
    } else {
      paymentMap.set(order.paymentMethod, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = orders.value.length
  return Array.from(paymentMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})

// 最近订单
const recentOrders = computed(() => {
  return [...orders.value].sort((a, b) => {
    return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
  }).slice(0, 3)
})

// 获取支付方式名称
const getPaymentMethodName = (method: string) => {
  const methodMap: Record<string, string> = {
    cash: '现金',
    alipay: '支付宝',
    wechat: '微信支付',
    card: '银行卡',
    bank: '银行卡'
  }
  return methodMap[method] || method
}
</script>

<style scoped>
.orders-container {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 32px;
}

.main-content {
  grid-column: 1;
}

.sidebar {
  grid-column: 2;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.orders-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  grid-column: 1 / -1;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-primary {
  background-color: #3B82F6;
  color: white;
}

.btn-primary:hover {
  background-color: #2563EB;
}

.btn-secondary {
  background-color: #6B7280;
  color: white;
}

.btn-secondary:hover {
  background-color: #4B5563;
}

.btn-danger {
  background-color: #EF4444;
  color: white;
}

.btn-danger:hover {
  background-color: #DC2626;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
}

/* 搜索和筛选 */
.search-filter {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  flex: 1;
  min-width: 300px;
}

.search-input {
  width: 100%;
  padding: 12px 40px 12px 16px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
}

.search-box svg {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #9CA3AF;
}

.filter-select {
  padding: 12px 16px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
  min-width: 150px;
}

/* 表单样式 */
.add-form {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  margin-bottom: 24px;
  overflow: hidden;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

.form-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #6B7280;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  padding: 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.form-input, .form-select {
  padding: 10px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
}

/* 订单商品 */
.order-items {
  padding: 0 24px 24px;
}

.order-items h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.order-item {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
}

.item-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
}

/* 表单操作 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

/* 表格样式 */
.orders-list {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
}

.orders-table th,
.orders-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.orders-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.orders-table tr:hover {
  background-color: #F9FAFB;
}

/* 状态徽章 */
.status-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background-color: #FEF3C7;
  color: #92400E;
}

.status-processing {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.status-completed {
  background-color: #D1FAE5;
  color: #065F46;
}

.status-cancelled {
  background-color: #FEE2E2;
  color: #991B1B;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  background-color: white;
  cursor: pointer;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  background-color: #F3F4F6;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #6B7280;
}

/* 侧边栏样式 */
.sidebar-card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

.sidebar-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.sidebar-content {
  padding: 20px 24px;
}

/* 订单统计样式 */
.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #F3F4F6;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #1F2937;
}

.stat-value.pending {
  color: #92400E;
}

/* 订单状态概览样式 */
.status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.status-count {
  font-size: 12px;
  color: #6B7280;
}

.status-bar {
  height: 8px;
  background-color: #F3F4F6;
  border-radius: 4px;
  overflow: hidden;
}

.status-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.status-fill.status-pending {
  background-color: #F59E0B;
}

.status-fill.status-processing {
  background-color: #3B82F6;
}

.status-fill.status-completed {
  background-color: #10B981;
}

.status-fill.status-cancelled {
  background-color: #EF4444;
}

/* 支付方式分布样式 */
.payment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.payment-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.payment-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.payment-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.payment-count {
  font-size: 12px;
  color: #6B7280;
}

.payment-bar {
  height: 8px;
  background-color: #F3F4F6;
  border-radius: 4px;
  overflow: hidden;
}

.payment-fill {
  height: 100%;
  background-color: #8B5CF6;
  border-radius: 4px;
  transition: width 0.3s ease;
}

/* 最近订单样式 */
.recent-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.recent-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 0;
  border-bottom: 1px solid #F3F4F6;
}

.recent-item:last-child {
  border-bottom: none;
}

.recent-info {
  flex: 1;
}

.recent-order-id {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 4px;
}

.recent-customer {
  font-size: 12px;
  color: #6B7280;
  margin-bottom: 4px;
}

.recent-amount {
  font-size: 14px;
  font-weight: 600;
  color: #1F2937;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .orders-container {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    grid-column: 1;
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .sidebar-card {
    flex: 1;
    min-width: 280px;
  }
}

@media (max-width: 768px) {
  .orders-container {
    padding: 16px;
  }
  
  .search-filter {
    flex-direction: column;
  }
  
  .search-box {
    min-width: 100%;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .item-grid {
    grid-template-columns: 1fr;
  }
  
  .orders-table {
    font-size: 13px;
  }
  
  .orders-table th,
  .orders-table td {
    padding: 8px 12px;
  }
  
  .sidebar {
    flex-direction: column;
  }
  
  .sidebar-card {
    min-width: 100%;
  }
}
</style>