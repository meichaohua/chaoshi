<template>
  <div class="customers-container">
    <div class="customers-header">
      <h1 class="page-title">客户管理</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showAddForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增客户
        </button>
        <button class="btn btn-secondary" @click="exportCustomers">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出客户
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
          <input type="text" v-model="searchKeyword" placeholder="搜索客户名称或电话" @input="handleSearch" class="search-input">
        </div>
        <div class="filter-row">
          <div class="filter-group">
            <label>客户类型</label>
            <select v-model="filters.customerType" @change="filterCustomers" class="filter-select">
              <option value="">全部类型</option>
              <option value="retail">零售客户</option>
              <option value="wholesale">批发客户</option>
              <option value="vip">VIP客户</option>
              <option value="corporate">企业客户</option>
            </select>
          </div>
          <div class="filter-group">
            <label>客户等级</label>
            <select v-model="filters.customerLevel" @change="filterCustomers" class="filter-select">
              <option value="">全部等级</option>
              <option value="level1">一级客户</option>
              <option value="level2">二级客户</option>
              <option value="level3">三级客户</option>
              <option value="level4">四级客户</option>
            </select>
          </div>
          <div class="filter-group">
            <label>排序方式</label>
            <select v-model="filters.sortBy" @change="sortCustomers" class="filter-select">
              <option value="name-asc">名称升序</option>
              <option value="spending-desc">消费降序</option>
              <option value="join-date-desc">加入时间降序</option>
            </select>
          </div>
        </div>
      </div>

      <!-- 客户统计 -->
      <div class="customer-stats">
        <div class="stat-card">
          <div class="stat-icon total-icon">👥</div>
          <div class="stat-content">
            <div class="stat-value">{{ totalCustomers }}</div>
            <div class="stat-label">客户总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon vip-icon">💎</div>
          <div class="stat-content">
            <div class="stat-value">{{ vipCustomers }}</div>
            <div class="stat-label">VIP客户</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon spending-icon">💰</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ totalSpending.toLocaleString() }}</div>
            <div class="stat-label">总消费额</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon avg-icon">🎯</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ avgSpending.toLocaleString() }}</div>
            <div class="stat-label">平均消费</div>
          </div>
        </div>
      </div>

      <!-- 客户表单 -->
      <div v-if="showAddForm" class="add-form">
        <div class="form-header">
          <h3>新增客户</h3>
          <button class="close-btn" @click="showAddForm = false">×</button>
        </div>
        <form @submit.prevent="addCustomer">
          <div class="form-grid">
            <div class="form-group">
              <label>客户名称</label>
              <input type="text" v-model="newCustomer.name" required class="form-input">
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input type="tel" v-model="newCustomer.phone" required class="form-input">
            </div>
            <div class="form-group">
              <label>客户类型</label>
              <select v-model="newCustomer.customerType" required class="form-select">
                <option value="retail">零售客户</option>
                <option value="wholesale">批发客户</option>
                <option value="vip">VIP客户</option>
                <option value="corporate">企业客户</option>
              </select>
            </div>
            <div class="form-group">
              <label>客户等级</label>
              <select v-model="newCustomer.customerLevel" required class="form-select">
                <option value="level1">一级客户</option>
                <option value="level2">二级客户</option>
                <option value="level3">三级客户</option>
                <option value="level4">四级客户</option>
              </select>
            </div>
            <div class="form-group">
              <label>电子邮箱</label>
              <input type="email" v-model="newCustomer.email" class="form-input">
            </div>
            <div class="form-group">
              <label>地址</label>
              <input type="text" v-model="newCustomer.address" class="form-input">
            </div>
            <div class="form-group">
              <label>备注</label>
              <textarea v-model="newCustomer.notes" class="form-textarea"></textarea>
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showAddForm = false">取消</button>
            <button type="submit" class="btn btn-primary">确认添加</button>
          </div>
        </form>
      </div>

      <!-- 客户列表 -->
      <div class="customers-list">
        <table class="customers-table">
          <thead>
            <tr>
              <th>客户ID</th>
              <th>客户名称</th>
              <th>联系电话</th>
              <th>客户类型</th>
              <th>客户等级</th>
              <th>累计消费</th>
              <th>加入时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="customer in filteredCustomers" :key="customer.id">
              <td>{{ customer.customerId }}</td>
              <td>{{ customer.name }}</td>
              <td>{{ customer.phone }}</td>
              <td>
                <span :class="`type-badge type-${customer.customerType}`">
                  {{ getCustomerTypeName(customer.customerType) }}
                </span>
              </td>
              <td>
                <span :class="`level-badge level-${customer.customerLevel}`">
                  {{ getCustomerLevelName(customer.customerLevel) }}
                </span>
              </td>
              <td>¥{{ customer.totalSpending.toLocaleString() }}</td>
              <td>{{ customer.joinDate }}</td>
              <td>
                <button class="btn btn-sm btn-primary" @click="viewCustomerDetail(customer)">详情</button>
                <button class="btn btn-sm btn-secondary" @click="editCustomer(customer)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="deleteCustomer(customer.id)">删除</button>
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
      <!-- 客户统计 -->
      <div class="sidebar-card customer-stats">
        <div class="sidebar-header">
          <h3 class="sidebar-title">客户统计</h3>
        </div>
        <div class="sidebar-content">
          <div class="stat-item">
            <div class="stat-label">客户总数</div>
            <div class="stat-value">{{ totalCustomers }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">VIP客户</div>
            <div class="stat-value vip">{{ vipCustomers }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">平均消费</div>
            <div class="stat-value">¥{{ avgSpending.toLocaleString() }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">活跃客户</div>
            <div class="stat-value active">{{ activeCustomers }}</div>
          </div>
        </div>
      </div>

      <!-- 客户类型分布 -->
      <div class="sidebar-card type-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">客户类型分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="distribution-list">
            <div v-for="(type, index) in customerTypeDistribution" :key="index" class="distribution-item">
              <div class="distribution-info">
                <div class="distribution-name">{{ type.name }}</div>
                <div class="distribution-count">{{ type.count }} 人</div>
              </div>
              <div class="distribution-bar">
                <div class="distribution-fill" :style="{ width: type.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 消费分析 -->
      <div class="sidebar-card spending-analysis">
        <div class="sidebar-header">
          <h3 class="sidebar-title">消费分析</h3>
        </div>
        <div class="sidebar-content">
          <div class="analysis-item">
            <div class="analysis-label">高消费客户</div>
            <div class="analysis-value">{{ highSpendingCustomers }}</div>
          </div>
          <div class="analysis-item">
            <div class="analysis-label">中等消费</div>
            <div class="analysis-value">{{ mediumSpendingCustomers }}</div>
          </div>
          <div class="analysis-item">
            <div class="analysis-label">低消费客户</div>
            <div class="analysis-value">{{ lowSpendingCustomers }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 客户详情弹窗 -->
    <div v-if="showDetail" class="detail-modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>客户详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">客户ID：</span>
              <span class="detail-value">{{ selectedCustomer.customerId }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">客户名称：</span>
              <span class="detail-value">{{ selectedCustomer.name }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系电话：</span>
              <span class="detail-value">{{ selectedCustomer.phone }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">电子邮箱：</span>
              <span class="detail-value">{{ selectedCustomer.email || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">客户类型：</span>
              <span class="detail-value">{{ getCustomerTypeName(selectedCustomer.customerType) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">客户等级：</span>
              <span class="detail-value">{{ getCustomerLevelName(selectedCustomer.customerLevel) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">累计消费：</span>
              <span class="detail-value">¥{{ selectedCustomer.totalSpending.toLocaleString() }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">总订单数：</span>
              <span class="detail-value">{{ selectedCustomer.totalOrders }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">加入时间：</span>
              <span class="detail-value">{{ selectedCustomer.joinDate }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">地址：</span>
              <span class="detail-value">{{ selectedCustomer.address || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">备注：</span>
              <span class="detail-value">{{ selectedCustomer.notes || '无' }}</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showDetail = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

// 状态管理
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const showAddForm = ref(false)
const showDetail = ref(false)
const selectedCustomer = ref<any>({})

// 过滤条件
const filters = ref({
  customerType: '',
  customerLevel: '',
  sortBy: 'name-asc'
})

// 新增客户数据
const newCustomer = ref({
  name: '',
  phone: '',
  customerType: 'retail',
  customerLevel: 'level1',
  email: '',
  address: '',
  notes: ''
})

// 模拟客户数据
const customers = ref([
  { id: 1, customerId: 'C001', name: '张三', phone: '13800138001', email: 'zhangsan@example.com', customerType: 'retail', customerLevel: 'level2', totalSpending: 12500, totalOrders: 25, joinDate: '2023-06-15', address: '北京市朝阳区', notes: '普通零售客户' },
  { id: 2, customerId: 'C002', name: '李四', phone: '13800138002', email: 'lisi@example.com', customerType: 'wholesale', customerLevel: 'level3', totalSpending: 85000, totalOrders: 12, joinDate: '2023-07-20', address: '上海市浦东新区', notes: '批发客户，每月固定采购' },
  { id: 3, customerId: 'C003', name: '王五', phone: '13800138003', email: 'wangwu@example.com', customerType: 'vip', customerLevel: 'level4', totalSpending: 158000, totalOrders: 45, joinDate: '2023-08-05', address: '广州市天河区', notes: 'VIP客户，享受9折优惠' },
  { id: 4, customerId: 'C004', name: '赵六', phone: '13800138004', email: 'zhaoliu@example.com', customerType: 'corporate', customerLevel: 'level3', totalSpending: 256000, totalOrders: 8, joinDate: '2023-09-10', address: '深圳市南山区', notes: '企业客户，批量采购' },
  { id: 5, customerId: 'C005', name: '钱七', phone: '13800138005', email: 'qianqi@example.com', customerType: 'retail', customerLevel: 'level1', totalSpending: 3200, totalOrders: 8, joinDate: '2023-10-15', address: '成都市锦江区', notes: '新客户' },
  { id: 6, customerId: 'C006', name: '孙八', phone: '13800138006', email: 'sunba@example.com', customerType: 'vip', customerLevel: 'level4', totalSpending: 98000, totalOrders: 32, joinDate: '2023-11-20', address: '杭州市西湖区', notes: 'VIP客户' },
  { id: 7, customerId: 'C007', name: '周九', phone: '13800138007', email: 'zhoujiu@example.com', customerType: 'wholesale', customerLevel: 'level2', totalSpending: 45000, totalOrders: 15, joinDate: '2023-12-05', address: '武汉市江汉区', notes: '批发客户' },
  { id: 8, customerId: 'C008', name: '吴十', phone: '13800138008', email: 'wushi@example.com', customerType: 'corporate', customerLevel: 'level3', totalSpending: 185000, totalOrders: 6, joinDate: '2024-01-10', address: '重庆市渝中区', notes: '企业客户' }
])

// 计算属性
const filteredCustomers = computed(() => {
  let items = [...customers.value]
  
  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    items = items.filter(item => 
      item.name.toLowerCase().includes(keyword) || 
      item.phone.includes(keyword)
    )
  }
  
  // 客户类型过滤
  if (filters.value.customerType) {
    items = items.filter(item => item.customerType === filters.value.customerType)
  }
  
  // 客户等级过滤
  if (filters.value.customerLevel) {
    items = items.filter(item => item.customerLevel === filters.value.customerLevel)
  }
  
  // 排序
  items = sortCustomersItems(items, filters.value.sortBy)
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return items.slice(start, end)
})

const totalCustomers = computed(() => customers.value.length)

const vipCustomers = computed(() => {
  return customers.value.filter(customer => customer.customerType === 'vip').length
})

const totalSpending = computed(() => {
  return customers.value.reduce((total, customer) => {
    return total + customer.totalSpending
  }, 0)
})

const avgSpending = computed(() => {
  if (customers.value.length === 0) return 0
  return Math.floor(totalSpending.value / customers.value.length)
})

const totalPages = computed(() => {
  const filteredCount = filteredCustomers.value.length
  return Math.ceil(filteredCount / pageSize.value)
})

// 计算属性 - 活跃客户数量
const activeCustomers = computed(() => {
  // 假设活跃客户是指有订单的客户
  return customers.value.filter(customer => customer.totalOrders > 0).length
})

// 计算属性 - 客户类型分布
const customerTypeDistribution = computed(() => {
  interface DistributionItem {
    name: string;
    count: number;
    percentage: number;
  }
  
  const distribution: DistributionItem[] = [];
  const total = customers.value.length;
  
  if (total > 0) {
    // 统计每个类型的客户数量
    const typeCounts: Record<string, number> = {};
    
    customers.value.forEach(customer => {
      typeCounts[customer.customerType] = (typeCounts[customer.customerType] || 0) + 1;
    });
    
    // 转换为数组并计算百分比
    Object.entries(typeCounts).forEach(([type, count]) => {
      distribution.push({
        name: getCustomerTypeName(type),
        count,
        percentage: Math.round((count / total) * 100)
      });
    });
    
    // 按数量排序
    distribution.sort((a, b) => b.count - a.count);
  }
  
  return distribution;
})

// 计算属性 - 消费分析
const highSpendingCustomers = computed(() => {
  return customers.value.filter(customer => customer.totalSpending >= 100000).length
})

const mediumSpendingCustomers = computed(() => {
  return customers.value.filter(customer => customer.totalSpending >= 10000 && customer.totalSpending < 100000).length
})

const lowSpendingCustomers = computed(() => {
  return customers.value.filter(customer => customer.totalSpending < 10000).length
})

// 方法
const getCustomerTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    retail: '零售客户',
    wholesale: '批发客户',
    vip: 'VIP客户',
    corporate: '企业客户'
  }
  return typeMap[type] || type
}

const getCustomerLevelName = (level: string) => {
  const levelMap: Record<string, string> = {
    level1: '一级客户',
    level2: '二级客户',
    level3: '三级客户',
    level4: '四级客户'
  }
  return levelMap[level] || level
}

const sortCustomersItems = (items: any[], sortBy: string) => {
  return [...items].sort((a, b) => {
    switch (sortBy) {
      case 'name-asc':
        return a.name.localeCompare(b.name)
      case 'spending-desc':
        return b.totalSpending - a.totalSpending
      case 'join-date-desc':
        return new Date(b.joinDate).getTime() - new Date(a.joinDate).getTime()
      default:
        return 0
    }
  })
}

const handleSearch = () => {
  currentPage.value = 1
}

const filterCustomers = () => {
  currentPage.value = 1
}

const sortCustomers = () => {
  currentPage.value = 1
}

const addCustomer = () => {
  const newCustomerItem = {
    id: customers.value.length + 1,
    customerId: `C${String(customers.value.length + 1).padStart(3, '0')}`,
    name: newCustomer.value.name,
    phone: newCustomer.value.phone,
    email: newCustomer.value.email,
    customerType: newCustomer.value.customerType,
    customerLevel: newCustomer.value.customerLevel,
    totalSpending: 0,
    totalOrders: 0,
    joinDate: new Date().toISOString().split('T')[0] || '',
    address: newCustomer.value.address,
    notes: newCustomer.value.notes
  }
  
  customers.value.unshift(newCustomerItem)
  showAddForm.value = false
  
  // 重置表单
  newCustomer.value = {
    name: '',
    phone: '',
    customerType: 'retail',
    customerLevel: 'level1',
    email: '',
    address: '',
    notes: ''
  }
}

const viewCustomerDetail = (customer: any) => {
  selectedCustomer.value = customer
  showDetail.value = true
}

const editCustomer = (customer: any) => {
  alert(`编辑客户: ${customer.name}`)
}

const deleteCustomer = (id: number) => {
  if (confirm('确定要删除这个客户吗？')) {
    customers.value = customers.value.filter(customer => customer.id !== id)
  }
}

const exportCustomers = () => {
  alert('客户数据导出功能开发中...')
}

// 监听搜索关键词变化
watch(searchKeyword, () => {
  currentPage.value = 1
})
</script>

<style scoped>
.customers-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
  min-height: 100vh;
  background-color: #f9fafb;
}

/* 主要内容区域 */
.main-content {
  grid-column: 1;
}

/* 侧边栏 */
.sidebar {
  grid-column: 2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sidebar-card {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 16px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.sidebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.sidebar-content {
  font-size: 13px;
}

/* 统计项 */
.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  color: #606266;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.stat-value.vip {
  color: #f56c6c;
}

.stat-value.active {
  color: #67c23a;
}

/* 分布列表 */
.distribution-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.distribution-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.distribution-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.distribution-name {
  font-weight: 500;
  color: #303133;
}

.distribution-count {
  font-size: 12px;
  color: #909399;
}

.distribution-bar {
  height: 6px;
  background-color: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
}

.distribution-fill {
  height: 100%;
  background-color: #409eff;
  border-radius: 3px;
  transition: width 0.3s ease;
}

/* 分析项 */
.analysis-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.analysis-item:last-child {
  border-bottom: none;
}

.analysis-label {
  color: #606266;
}

.analysis-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.customers-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  grid-column: 1 / -1;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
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
  display: flex;
  align-items: center;
  gap: 8px;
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
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  padding: 20px;
  margin-bottom: 24px;
}

.search-box {
  position: relative;
  margin-bottom: 16px;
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

.filter-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.filter-select {
  padding: 8px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
  min-width: 120px;
}

/* 客户统计 */
.customer-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 24px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #F3F4F6;
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #1F2937;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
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

.form-input, .form-select, .form-textarea {
  padding: 10px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

/* 客户列表 */
.customers-list {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.customers-table {
  width: 100%;
  border-collapse: collapse;
}

.customers-table th,
.customers-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.customers-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.customers-table tr:hover {
  background-color: #F9FAFB;
}

/* 类型徽章 */
.type-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.type-retail {
  background-color: #D1FAE5;
  color: #065F46;
}

.type-wholesale {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.type-vip {
  background-color: #FDE68A;
  color: #92400E;
}

.type-corporate {
  background-color: #EDE9FE;
  color: #5B21B6;
}

/* 等级徽章 */
.level-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.level-level1 {
  background-color: #FEE2E2;
  color: #991B1B;
}

.level-level2 {
  background-color: #FEF3C7;
  color: #92400E;
}

.level-level3 {
  background-color: #D1FAE5;
  color: #065F46;
}

.level-level4 {
  background-color: #DBEAFE;
  color: #1E40AF;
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

/* 详情弹窗 */
.detail-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  max-width: 600px;
  width: 90%;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.modal-body {
  padding: 24px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-label {
  font-size: 14px;
  font-weight: 500;
  color: #6B7280;
}

.detail-value {
  font-size: 14px;
  color: #374151;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  padding: 20px 24px;
  border-top: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .customers-container {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    grid-column: 1;
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .sidebar-card {
    flex: 1 1 calc(33.333% - 13.333px);
    min-width: 250px;
  }
}

@media (max-width: 768px) {
  .sidebar-card {
    flex: 1 1 100%;
  }
  
  .customers-container {
    padding: 16px;
  }
  
  .search-filter {
    padding: 16px;
  }
  
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .customers-table {
    font-size: 13px;
  }
  
  .customers-table th,
  .customers-table td {
    padding: 8px 12px;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>