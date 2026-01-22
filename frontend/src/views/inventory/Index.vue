<template>
  <div class="inventory-container">
    <div class="inventory-header">
      <h1 class="page-title">快速入库</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showAddForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增入库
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
          <input type="text" v-model="searchKeyword" placeholder="搜索商品名称或编码" class="search-input">
        </div>
        <div class="filter-box">
          <select v-model="categoryFilter" class="filter-select">
            <option value="">全部分类</option>
            <option value="food">食品饮料</option>
            <option value="daily">日用百货</option>
            <option value="electronics">电子产品</option>
            <option value="clothing">服装鞋帽</option>
          </select>
        </div>
      </div>

      <!-- 入库表单 -->
      <div v-if="showAddForm" class="add-form">
        <div class="form-header">
          <h3>新增入库</h3>
          <button class="close-btn" @click="showAddForm = false">×</button>
        </div>
        <form @submit.prevent="addInventory">
          <div class="form-grid">
            <div class="form-group">
              <label>商品名称</label>
              <input type="text" v-model="newItem.name" required class="form-input">
            </div>
            <div class="form-group">
              <label>商品编码</label>
              <input type="text" v-model="newItem.code" required class="form-input">
            </div>
            <div class="form-group">
              <label>分类</label>
              <select v-model="newItem.category" required class="form-select">
                <option value="food">食品饮料</option>
                <option value="daily">日用百货</option>
                <option value="electronics">电子产品</option>
                <option value="clothing">服装鞋帽</option>
              </select>
            </div>
            <div class="form-group">
              <label>入库数量</label>
              <input type="number" v-model="newItem.quantity" required min="1" class="form-input">
            </div>
            <div class="form-group">
              <label>单价</label>
              <input type="number" v-model="newItem.price" required min="0" step="0.01" class="form-input">
            </div>
            <div class="form-group">
              <label>供应商</label>
              <input type="text" v-model="newItem.supplier" required class="form-input">
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showAddForm = false">取消</button>
            <button type="submit" class="btn btn-primary">确认入库</button>
          </div>
        </form>
      </div>

      <!-- 库存列表 -->
      <div class="inventory-list">
        <table class="inventory-table">
          <thead>
            <tr>
              <th>商品编码</th>
              <th>商品名称</th>
              <th>分类</th>
              <th>当前库存</th>
              <th>单位</th>
              <th>单价</th>
              <th>供应商</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredItems" :key="item.id">
              <td>{{ item.code }}</td>
              <td>{{ item.name }}</td>
              <td>{{ getCategoryName(item.category) }}</td>
              <td :class="{ 'low-stock': item.quantity < 50 }">{{ item.quantity }}</td>
              <td>{{ item.unit }}</td>
              <td>¥{{ item.price.toFixed(2) }}</td>
              <td>{{ item.supplier }}</td>
              <td>
                <button class="btn btn-sm btn-primary" @click="editItem(item)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="deleteItem(item.id)">删除</button>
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
      <!-- 库存统计 -->
      <div class="sidebar-card inventory-stats">
        <div class="sidebar-header">
          <h3 class="sidebar-title">库存统计</h3>
        </div>
        <div class="sidebar-content">
          <div class="stat-item">
            <div class="stat-label">商品总数</div>
            <div class="stat-value">{{ totalItems }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">总库存价值</div>
            <div class="stat-value">¥{{ totalValue.toFixed(2) }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">低库存商品</div>
            <div class="stat-value low-stock">{{ lowStockCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">分类数量</div>
            <div class="stat-value">{{ categoryCount }}</div>
          </div>
        </div>
      </div>

      <!-- 低库存预警 -->
      <div class="sidebar-card low-stock-warning">
        <div class="sidebar-header">
          <h3 class="sidebar-title">低库存预警</h3>
          <span class="warning-badge">{{ lowStockItems.length }}</span>
        </div>
        <div class="sidebar-content">
          <div class="warning-list">
            <div v-for="(item, index) in lowStockItems" :key="index" class="warning-item">
              <div class="warning-info">
                <div class="warning-name">{{ item.name }}</div>
                <div class="warning-stock">库存: {{ item.quantity }} {{ item.unit }}</div>
              </div>
              <button class="btn btn-sm btn-primary restock-btn">补货</button>
            </div>
          </div>
          <button v-if="lowStockItems.length > 3" class="view-all-btn">查看全部</button>
        </div>
      </div>

      <!-- 库存分类分布 -->
      <div class="sidebar-card category-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">分类分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="distribution-list">
            <div v-for="(category, index) in categoryDistribution" :key="index" class="distribution-item">
              <div class="distribution-info">
                <div class="distribution-name">{{ getCategoryName(category.name) }}</div>
                <div class="distribution-count">{{ category.count }} 件商品</div>
              </div>
              <div class="distribution-bar">
                <div class="distribution-fill" :style="{ width: category.percentage + '%' }"></div>
              </div>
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
const categoryFilter = ref('')
const showAddForm = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 新增商品数据
const newItem = ref({
  name: '',
  code: '',
  category: 'food',
  quantity: 1,
  price: 0,
  supplier: '',
  unit: '件'
})

// 模拟库存数据
const inventoryItems = ref([
  { id: 1, code: 'SP001', name: '金龙鱼食用油', category: 'food', quantity: 120, price: 59.9, supplier: '益海嘉里', unit: '桶' },
  { id: 2, code: 'SP002', name: '伊利纯牛奶', category: 'food', quantity: 200, price: 69.9, supplier: '伊利集团', unit: '箱' },
  { id: 3, code: 'SP003', name: '海天酱油', category: 'food', quantity: 80, price: 19.9, supplier: '海天味业', unit: '瓶' },
  { id: 4, code: 'SP004', name: '可口可乐', category: 'food', quantity: 300, price: 2.5, supplier: '可口可乐', unit: '瓶' },
  { id: 5, code: 'SP005', name: '康师傅方便面', category: 'food', quantity: 150, price: 4.5, supplier: '康师傅', unit: '袋' },
  { id: 6, code: 'SP006', name: '宝洁洗衣液', category: 'daily', quantity: 90, price: 39.9, supplier: '宝洁公司', unit: '瓶' },
  { id: 7, code: 'SP007', name: '农夫山泉', category: 'food', quantity: 400, price: 1.5, supplier: '农夫山泉', unit: '瓶' },
  { id: 8, code: 'SP008', name: '双汇火腿肠', category: 'food', quantity: 120, price: 15.9, supplier: '双汇集团', unit: '袋' },
  { id: 9, code: 'SP009', name: '统一冰红茶', category: 'food', quantity: 250, price: 3.5, supplier: '统一企业', unit: '瓶' },
  { id: 10, code: 'SP010', name: '娃哈哈矿泉水', category: 'food', quantity: 500, price: 1.2, supplier: '娃哈哈', unit: '瓶' },
  { id: 11, code: 'SP011', name: '蓝月亮洗手液', category: 'daily', quantity: 80, price: 12.9, supplier: '蓝月亮', unit: '瓶' },
  { id: 12, code: 'SP012', name: '清风纸巾', category: 'daily', quantity: 150, price: 29.9, supplier: '清风纸业', unit: '提' }
])

// 计算属性
const filteredItems = computed(() => {
  let items = inventoryItems.value.filter(item => {
    const matchesKeyword = item.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          item.code.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesCategory = !categoryFilter.value || item.category === categoryFilter.value
    return matchesKeyword && matchesCategory
  })
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return items.slice(start, end)
})

const totalPages = computed(() => {
  const filteredCount = inventoryItems.value.filter(item => {
    const matchesKeyword = item.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          item.code.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesCategory = !categoryFilter.value || item.category === categoryFilter.value
    return matchesKeyword && matchesCategory
  }).length
  return Math.ceil(filteredCount / pageSize.value)
})

// 方法
const getCategoryName = (category: string) => {
  const categoryMap: Record<string, string> = {
    food: '食品饮料',
    daily: '日用百货',
    electronics: '电子产品',
    clothing: '服装鞋帽'
  }
  return categoryMap[category] || category
}

const addInventory = () => {
  const newInventoryItem = {
    id: inventoryItems.value.length + 1,
    code: newItem.value.code,
    name: newItem.value.name,
    category: newItem.value.category,
    quantity: newItem.value.quantity,
    price: newItem.value.price,
    supplier: newItem.value.supplier,
    unit: newItem.value.unit
  }
  
  inventoryItems.value.unshift(newInventoryItem)
  showAddForm.value = false
  
  // 重置表单
  newItem.value = {
    name: '',
    code: '',
    category: 'food',
    quantity: 1,
    price: 0,
    supplier: '',
    unit: '件'
  }
}

const editItem = (item: any) => {
  // 这里可以实现编辑功能
  alert(`编辑商品: ${item.name}`)
}

const deleteItem = (id: number) => {
  if (confirm('确定要删除这个商品吗？')) {
    inventoryItems.value = inventoryItems.value.filter(item => item.id !== id)
  }
}

// 计算属性 - 库存统计
const totalItems = computed(() => {
  return inventoryItems.value.length
})

const totalValue = computed(() => {
  return inventoryItems.value.reduce((total, item) => {
    return total + (item.price * item.quantity)
  }, 0)
})

const lowStockCount = computed(() => {
  return inventoryItems.value.filter(item => item.quantity < 50).length
})

const categoryCount = computed(() => {
  const categories = new Set(inventoryItems.value.map(item => item.category))
  return categories.size
})

const lowStockItems = computed(() => {
  return inventoryItems.value.filter(item => item.quantity < 50).slice(0, 3)
})

const categoryDistribution = computed(() => {
  const categoryMap = new Map<string, number>()
  
  // 计算每个分类的商品数量
  inventoryItems.value.forEach(item => {
    if (categoryMap.has(item.category)) {
      categoryMap.set(item.category, categoryMap.get(item.category)! + 1)
    } else {
      categoryMap.set(item.category, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = inventoryItems.value.length
  return Array.from(categoryMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})
</script>

<style scoped>
.inventory-container {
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

.inventory-header {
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

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #E5E7EB;
  background-color: #F9FAFB;
}

/* 表格样式 */
.inventory-list {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.inventory-table {
  width: 100%;
  border-collapse: collapse;
}

.inventory-table th,
.inventory-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.inventory-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.inventory-table tr:hover {
  background-color: #F9FAFB;
}

.low-stock {
  color: #EF4444;
  font-weight: 600;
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

/* 库存统计样式 */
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

/* 低库存预警样式 */
.warning-badge {
  background-color: #EF4444;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.warning-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #F3F4F6;
}

.warning-item:last-child {
  border-bottom: none;
}

.warning-info {
  flex: 1;
}

.warning-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 4px;
}

.warning-stock {
  font-size: 12px;
  color: #6B7280;
}

.restock-btn {
  white-space: nowrap;
}

.view-all-btn {
  width: 100%;
  padding: 10px;
  margin-top: 16px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  background-color: white;
  color: #3B82F6;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.view-all-btn:hover {
  background-color: #EFF6FF;
}

/* 分类分布样式 */
.distribution-item {
  margin-bottom: 16px;
}

.distribution-item:last-child {
  margin-bottom: 0;
}

.distribution-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.distribution-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.distribution-count {
  font-size: 12px;
  color: #6B7280;
}

.distribution-bar {
  height: 8px;
  background-color: #F3F4F6;
  border-radius: 4px;
  overflow: hidden;
}

.distribution-fill {
  height: 100%;
  background-color: #3B82F6;
  border-radius: 4px;
  transition: width 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .inventory-container {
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
  .inventory-container {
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
  
  .inventory-table {
    font-size: 13px;
  }
  
  .inventory-table th,
  .inventory-table td {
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