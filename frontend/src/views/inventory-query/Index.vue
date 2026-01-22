<template>
  <div class="inventory-query-container">
    <div class="inventory-query-header">
      <h1 class="page-title">库存查询</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="exportInventory">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出库存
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
        <input type="text" v-model="searchKeyword" placeholder="搜索商品名称或编码" @input="handleSearch" class="search-input">
      </div>
      <div class="filter-row">
        <div class="filter-group">
          <label>分类</label>
          <select v-model="filters.category" @change="filterInventory" class="filter-select">
            <option value="">全部分类</option>
            <option value="food">食品饮料</option>
            <option value="daily">日用百货</option>
            <option value="electronics">电子产品</option>
            <option value="clothing">服装鞋帽</option>
          </select>
        </div>
        <div class="filter-group">
          <label>库存状态</label>
          <select v-model="filters.stockStatus" @change="filterInventory" class="filter-select">
            <option value="">全部状态</option>
            <option value="normal">库存正常</option>
            <option value="low">库存不足</option>
            <option value="excess">库存过剩</option>
          </select>
        </div>
        <div class="filter-group">
          <label>排序方式</label>
          <select v-model="filters.sortBy" @change="sortInventory" class="filter-select">
            <option value="quantity-asc">库存升序</option>
            <option value="quantity-desc">库存降序</option>
            <option value="price-asc">价格升序</option>
            <option value="price-desc">价格降序</option>
            <option value="name-asc">名称升序</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 库存统计 -->
    <div class="inventory-stats">
      <div class="stat-card">
        <div class="stat-icon total-icon">📦</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalItems }}</div>
          <div class="stat-label">商品总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon low-icon">⚠️</div>
        <div class="stat-content">
          <div class="stat-value">{{ lowStockItems }}</div>
          <div class="stat-label">库存不足</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon excess-icon">📊</div>
        <div class="stat-content">
          <div class="stat-value">{{ excessStockItems }}</div>
          <div class="stat-label">库存过剩</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon value-icon">💰</div>
        <div class="stat-content">
          <div class="stat-value">¥{{ totalValue.toLocaleString() }}</div>
          <div class="stat-label">库存总值</div>
        </div>
      </div>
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
            <th>安全库存</th>
            <th>单位</th>
            <th>单价</th>
            <th>库存价值</th>
            <th>库存状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredInventory" :key="item.id">
            <td>{{ item.code }}</td>
            <td>{{ item.name }}</td>
            <td>{{ getCategoryName(item.category) }}</td>
            <td :class="{ 'low-stock': item.quantity < item.safetyStock, 'excess-stock': item.quantity > item.safetyStock * 3 }">
              {{ item.quantity }}
            </td>
            <td>{{ item.safetyStock }}</td>
            <td>{{ item.unit }}</td>
            <td>¥{{ item.price.toFixed(2) }}</td>
            <td>¥{{ (item.quantity * item.price).toFixed(2) }}</td>
            <td>
              <span :class="`status-badge status-${getStockStatus(item)}`">
                {{ getStockStatusText(item) }}
              </span>
            </td>
            <td>
              <button class="btn btn-sm btn-primary" @click="viewItemDetail(item)">详情</button>
              <button class="btn btn-sm btn-secondary" @click="editItem(item)">编辑</button>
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

    <!-- 商品详情弹窗 -->
    <div v-if="showDetail" class="detail-modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>商品详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">商品编码：</span>
              <span class="detail-value">{{ selectedItem.code }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">商品名称：</span>
              <span class="detail-value">{{ selectedItem.name }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">分类：</span>
              <span class="detail-value">{{ getCategoryName(selectedItem.category) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">当前库存：</span>
              <span class="detail-value">{{ selectedItem.quantity }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">安全库存：</span>
              <span class="detail-value">{{ selectedItem.safetyStock }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">单位：</span>
              <span class="detail-value">{{ selectedItem.unit }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">单价：</span>
              <span class="detail-value">¥{{ selectedItem.price.toFixed(2) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">库存价值：</span>
              <span class="detail-value">¥{{ (selectedItem.quantity * selectedItem.price).toFixed(2) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">供应商：</span>
              <span class="detail-value">{{ selectedItem.supplier }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">上次入库：</span>
              <span class="detail-value">{{ selectedItem.lastInStockDate }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">库存状态：</span>
              <span class="detail-value">
                <span :class="`status-badge status-${getStockStatus(selectedItem)}`">
                  {{ getStockStatusText(selectedItem) }}
                </span>
              </span>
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
const showDetail = ref(false)
const selectedItem = ref<any>({})

// 过滤条件
const filters = ref({
  category: '',
  stockStatus: '',
  sortBy: 'quantity-desc'
})

// 模拟库存数据
const inventoryItems = ref([
  { id: 1, code: 'SP001', name: '金龙鱼食用油', category: 'food', quantity: 120, safetyStock: 50, unit: '桶', price: 59.9, supplier: '益海嘉里', lastInStockDate: '2024-01-15' },
  { id: 2, code: 'SP002', name: '伊利纯牛奶', category: 'food', quantity: 200, safetyStock: 80, unit: '箱', price: 69.9, supplier: '伊利集团', lastInStockDate: '2024-01-18' },
  { id: 3, code: 'SP003', name: '海天酱油', category: 'food', quantity: 80, safetyStock: 40, unit: '瓶', price: 19.9, supplier: '海天味业', lastInStockDate: '2024-01-10' },
  { id: 4, code: 'SP004', name: '可口可乐', category: 'food', quantity: 300, safetyStock: 100, unit: '瓶', price: 2.5, supplier: '可口可乐', lastInStockDate: '2024-01-20' },
  { id: 5, code: 'SP005', name: '康师傅方便面', category: 'food', quantity: 150, safetyStock: 60, unit: '袋', price: 4.5, supplier: '康师傅', lastInStockDate: '2024-01-12' },
  { id: 6, code: 'SP006', name: '宝洁洗衣液', category: 'daily', quantity: 90, safetyStock: 30, unit: '瓶', price: 39.9, supplier: '宝洁公司', lastInStockDate: '2024-01-08' },
  { id: 7, code: 'SP007', name: '农夫山泉', category: 'food', quantity: 400, safetyStock: 150, unit: '瓶', price: 1.5, supplier: '农夫山泉', lastInStockDate: '2024-01-19' },
  { id: 8, code: 'SP008', name: '双汇火腿肠', category: 'food', quantity: 120, safetyStock: 50, unit: '袋', price: 15.9, supplier: '双汇集团', lastInStockDate: '2024-01-14' },
  { id: 9, code: 'SP009', name: '统一冰红茶', category: 'food', quantity: 250, safetyStock: 80, unit: '瓶', price: 3.5, supplier: '统一企业', lastInStockDate: '2024-01-16' },
  { id: 10, code: 'SP010', name: '娃哈哈矿泉水', category: 'food', quantity: 500, safetyStock: 200, unit: '瓶', price: 1.2, supplier: '娃哈哈', lastInStockDate: '2024-01-17' },
  { id: 11, code: 'SP011', name: '蓝月亮洗手液', category: 'daily', quantity: 80, safetyStock: 30, unit: '瓶', price: 12.9, supplier: '蓝月亮', lastInStockDate: '2024-01-09' },
  { id: 12, code: 'SP012', name: '清风纸巾', category: 'daily', quantity: 150, safetyStock: 60, unit: '提', price: 29.9, supplier: '清风纸业', lastInStockDate: '2024-01-11' },
  { id: 13, code: 'SP013', name: '苹果手机', category: 'electronics', quantity: 10, safetyStock: 15, unit: '台', price: 5999, supplier: '苹果公司', lastInStockDate: '2024-01-05' },
  { id: 14, code: 'SP014', name: '小米充电宝', category: 'electronics', quantity: 50, safetyStock: 20, unit: '个', price: 99, supplier: '小米科技', lastInStockDate: '2024-01-13' },
  { id: 15, code: 'SP015', name: '耐克运动鞋', category: 'clothing', quantity: 30, safetyStock: 25, unit: '双', price: 599, supplier: '耐克', lastInStockDate: '2024-01-07' }
])

// 计算属性
const filteredInventory = computed(() => {
  let items = [...inventoryItems.value]
  
  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    items = items.filter(item => 
      item.name.toLowerCase().includes(keyword) || 
      item.code.toLowerCase().includes(keyword)
    )
  }
  
  // 分类过滤
  if (filters.value.category) {
    items = items.filter(item => item.category === filters.value.category)
  }
  
  // 库存状态过滤
  if (filters.value.stockStatus) {
    items = items.filter(item => {
      const status = getStockStatus(item)
      return status === filters.value.stockStatus
    })
  }
  
  // 排序
  items = sortInventoryItems(items, filters.value.sortBy)
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return items.slice(start, end)
})

const totalItems = computed(() => inventoryItems.value.length)

const lowStockItems = computed(() => {
  return inventoryItems.value.filter(item => item.quantity < item.safetyStock).length
})

const excessStockItems = computed(() => {
  return inventoryItems.value.filter(item => item.quantity > item.safetyStock * 3).length
})

const totalValue = computed(() => {
  return inventoryItems.value.reduce((total, item) => {
    return total + (item.quantity * item.price)
  }, 0)
})

const totalPages = computed(() => {
  const filteredCount = filteredInventory.value.length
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

const getStockStatus = (item: any) => {
  if (item.quantity < item.safetyStock) return 'low'
  if (item.quantity > item.safetyStock * 3) return 'excess'
  return 'normal'
}

const getStockStatusText = (item: any) => {
  const status = getStockStatus(item)
  const statusMap: Record<string, string> = {
    normal: '库存正常',
    low: '库存不足',
    excess: '库存过剩'
  }
  return statusMap[status] || status
}

const sortInventoryItems = (items: any[], sortBy: string) => {
  return [...items].sort((a, b) => {
    switch (sortBy) {
      case 'quantity-asc':
        return a.quantity - b.quantity
      case 'quantity-desc':
        return b.quantity - a.quantity
      case 'price-asc':
        return a.price - b.price
      case 'price-desc':
        return b.price - a.price
      case 'name-asc':
        return a.name.localeCompare(b.name)
      default:
        return 0
    }
  })
}

const handleSearch = () => {
  currentPage.value = 1
}

const filterInventory = () => {
  currentPage.value = 1
}

const sortInventory = () => {
  currentPage.value = 1
}

const viewItemDetail = (item: any) => {
  selectedItem.value = item
  showDetail.value = true
}

const editItem = (item: any) => {
  alert(`编辑商品: ${item.name}`)
}

const exportInventory = () => {
  alert('库存导出功能开发中...')
}

// 监听搜索关键词变化
watch(searchKeyword, () => {
  currentPage.value = 1
})
</script>

<style scoped>
.inventory-query-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.inventory-query-header {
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

/* 库存统计 */
.inventory-stats {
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

/* 库存列表 */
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

.excess-stock {
  color: #10B981;
  font-weight: 600;
}

/* 状态徽章 */
.status-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.status-normal {
  background-color: #D1FAE5;
  color: #065F46;
}

.status-low {
  background-color: #FEF3C7;
  color: #92400E;
}

.status-excess {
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

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #6B7280;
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
  .inventory-query-container {
    padding: 16px;
  }
  
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .inventory-table {
    font-size: 13px;
  }
  
  .inventory-table th,
  .inventory-table td {
    padding: 8px 12px;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>