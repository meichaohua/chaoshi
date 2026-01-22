<template>
  <div class="suppliers-container">
    <div class="suppliers-header">
      <h1 class="page-title">供应商管理</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showAddForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增供应商
        </button>
        <button class="btn btn-secondary" @click="exportSuppliers">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出供应商
        </button>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <div class="search-box">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"></circle>
          <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
        </svg>
        <input type="text" v-model="searchKeyword" placeholder="搜索供应商名称或联系人" @input="handleSearch" class="search-input">
      </div>
      <div class="filter-row">
        <div class="filter-group">
          <label>供应商类型</label>
          <select v-model="filters.supplierType" @change="filterSuppliers" class="filter-select">
            <option value="">全部类型</option>
            <option value="food">食品供应商</option>
            <option value="daily">日用品供应商</option>
            <option value="electronics">电子产品供应商</option>
            <option value="clothing">服装供应商</option>
          </select>
        </div>
        <div class="filter-group">
          <label>合作状态</label>
          <select v-model="filters.status" @change="filterSuppliers" class="filter-select">
            <option value="">全部状态</option>
            <option value="active">合作中</option>
            <option value="pending">待审核</option>
            <option value="inactive">已终止</option>
          </select>
        </div>
        <div class="filter-group">
          <label>排序方式</label>
          <select v-model="filters.sortBy" @change="sortSuppliers" class="filter-select">
            <option value="name-asc">名称升序</option>
            <option value="cooperation-desc">合作次数降序</option>
            <option value="join-date-desc">加入时间降序</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 供应商统计 -->
    <div class="supplier-stats">
      <div class="stat-card">
        <div class="stat-icon total-icon">🏢</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalSuppliers }}</div>
          <div class="stat-label">供应商总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ activeSuppliers }}</div>
          <div class="stat-label">合作中供应商</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon pending-icon">⏳</div>
        <div class="stat-content">
          <div class="stat-value">{{ pendingSuppliers }}</div>
          <div class="stat-label">待审核供应商</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon cooperation-icon">🤝</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalCooperations }}</div>
          <div class="stat-label">总合作次数</div>
        </div>
      </div>
    </div>

    <!-- 供应商表单 -->
    <div v-if="showAddForm" class="add-form">
      <div class="form-header">
        <h3>新增供应商</h3>
        <button class="close-btn" @click="showAddForm = false">×</button>
      </div>
      <form @submit.prevent="addSupplier">
        <div class="form-grid">
          <div class="form-group">
            <label>供应商名称</label>
            <input type="text" v-model="newSupplier.name" required class="form-input">
          </div>
          <div class="form-group">
            <label>联系人</label>
            <input type="text" v-model="newSupplier.contactPerson" required class="form-input">
          </div>
          <div class="form-group">
            <label>联系电话</label>
            <input type="tel" v-model="newSupplier.contactPhone" required class="form-input">
          </div>
          <div class="form-group">
            <label>电子邮箱</label>
            <input type="email" v-model="newSupplier.email" class="form-input">
          </div>
          <div class="form-group">
            <label>供应商类型</label>
            <select v-model="newSupplier.supplierType" required class="form-select">
              <option value="food">食品供应商</option>
              <option value="daily">日用品供应商</option>
              <option value="electronics">电子产品供应商</option>
              <option value="clothing">服装供应商</option>
            </select>
          </div>
          <div class="form-group">
            <label>地址</label>
            <input type="text" v-model="newSupplier.address" class="form-input">
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="newSupplier.notes" class="form-textarea"></textarea>
          </div>
        </div>
        <div class="form-actions">
          <button type="button" class="btn btn-secondary" @click="showAddForm = false">取消</button>
          <button type="submit" class="btn btn-primary">确认添加</button>
        </div>
      </form>
    </div>

    <!-- 供应商列表 -->
    <div class="suppliers-list">
      <table class="suppliers-table">
        <thead>
          <tr>
            <th>供应商ID</th>
            <th>供应商名称</th>
            <th>联系人</th>
            <th>联系电话</th>
            <th>供应商类型</th>
            <th>合作状态</th>
            <th>合作次数</th>
            <th>加入时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="supplier in filteredSuppliers" :key="supplier.id">
            <td>{{ supplier.supplierId }}</td>
            <td>{{ supplier.name }}</td>
            <td>{{ supplier.contactPerson }}</td>
            <td>{{ supplier.contactPhone }}</td>
            <td>
              <span :class="`type-badge type-${supplier.supplierType}`">
                {{ getSupplierTypeName(supplier.supplierType) }}
              </span>
            </td>
            <td>
              <span :class="`status-badge status-${supplier.status}`">
                {{ getStatusName(supplier.status) }}
              </span>
            </td>
            <td>{{ supplier.cooperationCount }}</td>
            <td>{{ supplier.joinDate }}</td>
            <td>
              <button class="btn btn-sm btn-primary" @click="viewSupplierDetail(supplier)">详情</button>
              <button class="btn btn-sm btn-secondary" @click="editSupplier(supplier)">编辑</button>
              <button class="btn btn-sm btn-danger" @click="deleteSupplier(supplier.id)">删除</button>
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

    <!-- 供应商详情弹窗 -->
    <div v-if="showDetail" class="detail-modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>供应商详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">供应商ID：</span>
              <span class="detail-value">{{ selectedSupplier.supplierId }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">供应商名称：</span>
              <span class="detail-value">{{ selectedSupplier.name }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系人：</span>
              <span class="detail-value">{{ selectedSupplier.contactPerson }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系电话：</span>
              <span class="detail-value">{{ selectedSupplier.contactPhone }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">电子邮箱：</span>
              <span class="detail-value">{{ selectedSupplier.email || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">供应商类型：</span>
              <span class="detail-value">{{ getSupplierTypeName(selectedSupplier.supplierType) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">合作状态：</span>
              <span class="detail-value">{{ getStatusName(selectedSupplier.status) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">合作次数：</span>
              <span class="detail-value">{{ selectedSupplier.cooperationCount }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">加入时间：</span>
              <span class="detail-value">{{ selectedSupplier.joinDate }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">地址：</span>
              <span class="detail-value">{{ selectedSupplier.address || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">备注：</span>
              <span class="detail-value">{{ selectedSupplier.notes || '无' }}</span>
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
const selectedSupplier = ref<any>({})

// 过滤条件
const filters = ref({
  supplierType: '',
  status: '',
  sortBy: 'name-asc'
})

// 新增供应商数据
const newSupplier = ref({
  name: '',
  contactPerson: '',
  contactPhone: '',
  email: '',
  supplierType: 'food',
  address: '',
  notes: ''
})

// 模拟供应商数据
const suppliers = ref([
  { id: 1, supplierId: 'S001', name: '益海嘉里', contactPerson: '张明', contactPhone: '13800138001', email: 'zhangming@example.com', supplierType: 'food', status: 'active', cooperationCount: 45, joinDate: '2023-06-15', address: '上海市浦东新区', notes: '主要供应食用油、大米等' },
  { id: 2, supplierId: 'S002', name: '伊利集团', contactPerson: '李华', contactPhone: '13800138002', email: 'lihua@example.com', supplierType: 'food', status: 'active', cooperationCount: 38, joinDate: '2023-07-20', address: '内蒙古呼和浩特', notes: '主要供应乳制品' },
  { id: 3, supplierId: 'S003', name: '宝洁公司', contactPerson: '王芳', contactPhone: '13800138003', email: 'wangfang@example.com', supplierType: 'daily', status: 'active', cooperationCount: 25, joinDate: '2023-08-05', address: '广州市天河区', notes: '主要供应日用品' },
  { id: 4, supplierId: 'S004', name: '可口可乐', contactPerson: '赵强', contactPhone: '13800138004', email: 'zhaoqiang@example.com', supplierType: 'food', status: 'active', cooperationCount: 32, joinDate: '2023-09-10', address: '上海市闵行区', notes: '主要供应饮料' },
  { id: 5, supplierId: 'S005', name: '小米科技', contactPerson: '钱伟', contactPhone: '13800138005', email: 'qianwei@example.com', supplierType: 'electronics', status: 'active', cooperationCount: 18, joinDate: '2023-10-15', address: '北京市海淀区', notes: '主要供应电子产品' },
  { id: 6, supplierId: 'S006', name: '耐克', contactPerson: '孙丽', contactPhone: '13800138006', email: 'sunli@example.com', supplierType: 'clothing', status: 'pending', cooperationCount: 0, joinDate: '2023-11-20', address: '上海市静安区', notes: '服装供应商，待审核' },
  { id: 7, supplierId: 'S007', name: '海天味业', contactPerson: '周明', contactPhone: '13800138007', email: 'zhouming@example.com', supplierType: 'food', status: 'active', cooperationCount: 28, joinDate: '2023-12-05', address: '佛山市顺德区', notes: '主要供应调味品' },
  { id: 8, supplierId: 'S008', name: '蓝月亮', contactPerson: '吴婷', contactPhone: '13800138008', email: 'wuting@example.com', supplierType: 'daily', status: 'inactive', cooperationCount: 15, joinDate: '2024-01-10', address: '广州市黄埔区', notes: '已终止合作' }
])

// 计算属性
const filteredSuppliers = computed(() => {
  let items = [...suppliers.value]
  
  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    items = items.filter(item => 
      item.name.toLowerCase().includes(keyword) || 
      item.contactPerson.toLowerCase().includes(keyword)
    )
  }
  
  // 供应商类型过滤
  if (filters.value.supplierType) {
    items = items.filter(item => item.supplierType === filters.value.supplierType)
  }
  
  // 状态过滤
  if (filters.value.status) {
    items = items.filter(item => item.status === filters.value.status)
  }
  
  // 排序
  items = sortSuppliersItems(items, filters.value.sortBy)
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return items.slice(start, end)
})

const totalSuppliers = computed(() => suppliers.value.length)

const activeSuppliers = computed(() => {
  return suppliers.value.filter(supplier => supplier.status === 'active').length
})

const pendingSuppliers = computed(() => {
  return suppliers.value.filter(supplier => supplier.status === 'pending').length
})

const totalCooperations = computed(() => {
  return suppliers.value.reduce((total, supplier) => {
    return total + supplier.cooperationCount
  }, 0)
})

const totalPages = computed(() => {
  const filteredCount = filteredSuppliers.value.length
  return Math.ceil(filteredCount / pageSize.value)
})

// 方法
const getSupplierTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    food: '食品供应商',
    daily: '日用品供应商',
    electronics: '电子产品供应商',
    clothing: '服装供应商'
  }
  return typeMap[type] || type
}

const getStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    active: '合作中',
    pending: '待审核',
    inactive: '已终止'
  }
  return statusMap[status] || status
}

const sortSuppliersItems = (items: any[], sortBy: string) => {
  return [...items].sort((a, b) => {
    switch (sortBy) {
      case 'name-asc':
        return a.name.localeCompare(b.name)
      case 'cooperation-desc':
        return b.cooperationCount - a.cooperationCount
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

const filterSuppliers = () => {
  currentPage.value = 1
}

const sortSuppliers = () => {
  currentPage.value = 1
}

const addSupplier = () => {
  const newSupplierItem = {
    id: suppliers.value.length + 1,
    supplierId: `S${String(suppliers.value.length + 1).padStart(3, '0')}`,
    name: newSupplier.value.name,
    contactPerson: newSupplier.value.contactPerson,
    contactPhone: newSupplier.value.contactPhone,
    email: newSupplier.value.email,
    supplierType: newSupplier.value.supplierType,
    status: 'pending',
    cooperationCount: 0,
    joinDate: new Date().toISOString().split('T')[0] || '',
    address: newSupplier.value.address,
    notes: newSupplier.value.notes
  }
  
  suppliers.value.unshift(newSupplierItem)
  showAddForm.value = false
  
  // 重置表单
  newSupplier.value = {
    name: '',
    contactPerson: '',
    contactPhone: '',
    email: '',
    supplierType: 'food',
    address: '',
    notes: ''
  }
}

const viewSupplierDetail = (supplier: any) => {
  selectedSupplier.value = supplier
  showDetail.value = true
}

const editSupplier = (supplier: any) => {
  alert(`编辑供应商: ${supplier.name}`)
}

const deleteSupplier = (id: number) => {
  if (confirm('确定要删除这个供应商吗？')) {
    suppliers.value = suppliers.value.filter(supplier => supplier.id !== id)
  }
}

const exportSuppliers = () => {
  alert('供应商数据导出功能开发中...')
}

// 监听搜索关键词变化
watch(searchKeyword, () => {
  currentPage.value = 1
})
</script>

<style scoped>
.suppliers-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.suppliers-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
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

/* 供应商统计 */
.supplier-stats {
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

/* 供应商列表 */
.suppliers-list {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.suppliers-table {
  width: 100%;
  border-collapse: collapse;
}

.suppliers-table th,
.suppliers-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.suppliers-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.suppliers-table tr:hover {
  background-color: #F9FAFB;
}

/* 类型徽章 */
.type-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.type-food {
  background-color: #D1FAE5;
  color: #065F46;
}

.type-daily {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.type-electronics {
  background-color: #FDE68A;
  color: #92400E;
}

.type-clothing {
  background-color: #EDE9FE;
  color: #5B21B6;
}

/* 状态徽章 */
.status-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.status-active {
  background-color: #D1FAE5;
  color: #065F46;
}

.status-pending {
  background-color: #FEF3C7;
  color: #92400E;
}

.status-inactive {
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
@media (max-width: 768px) {
  .suppliers-container {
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
  
  .suppliers-table {
    font-size: 13px;
  }
  
  .suppliers-table th,
  .suppliers-table td {
    padding: 8px 12px;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>