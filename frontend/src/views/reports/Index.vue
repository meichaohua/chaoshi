<template>
  <div class="reports-container">
    <div class="reports-header">
      <h1 class="page-title">查看报表</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="exportReport">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出报表
        </button>
      </div>
    </div>

    <!-- 报表类型选择 -->
    <div class="report-tabs">
      <button 
        v-for="tab in reportTabs" 
        :key="tab.id"
        :class="['tab-btn', { active: activeTab === tab.id }]"
        @click="activeTab = tab.id"
      >
        {{ tab.name }}
      </button>
    </div>

    <!-- 销售报表 -->
    <div v-if="activeTab === 'sales'" class="report-content">
      <div class="report-filters">
        <div class="filter-group">
          <label>时间范围</label>
          <select v-model="salesFilter.timeRange" @change="generateSalesReport" class="filter-select">
            <option value="today">今日</option>
            <option value="week">本周</option>
            <option value="month">本月</option>
            <option value="year">本年</option>
          </select>
        </div>
        <div class="filter-group">
          <label>销售类型</label>
          <select v-model="salesFilter.salesType" @change="generateSalesReport" class="filter-select">
            <option value="all">全部类型</option>
            <option value="retail">零售</option>
            <option value="wholesale">批发</option>
            <option value="online">线上</option>
          </select>
        </div>
      </div>

      <div class="sales-overview">
        <div class="stat-card">
          <div class="stat-icon sales-icon">💰</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ salesOverview.totalSales.toLocaleString() }}</div>
            <div class="stat-label">总销售额</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon orders-icon">📦</div>
          <div class="stat-content">
            <div class="stat-value">{{ salesOverview.totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon growth-icon">📈</div>
          <div class="stat-content">
            <div class="stat-value">{{ salesOverview.growthRate }}%</div>
            <div class="stat-label">同比增长</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon avg-icon">🎯</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ salesOverview.avgOrderValue.toLocaleString() }}</div>
            <div class="stat-label">平均客单价</div>
          </div>
        </div>
      </div>

      <!-- 销售趋势图表 -->
      <div class="chart-section">
        <h3>销售趋势</h3>
        <div class="sales-chart">
          <div v-for="(data, index) in salesTrend" :key="index" class="chart-bar">
            <div class="bar-container">
              <div 
                class="bar" 
                :style="{ height: `${(data.value / Math.max(...salesTrend.map(d => d.value))) * 100}%` }"
              ></div>
            </div>
            <div class="bar-label">{{ data.label }}</div>
            <div class="bar-value">¥{{ data.value.toLocaleString() }}</div>
          </div>
        </div>
      </div>

      <!-- 热销商品 -->
      <div class="hot-products-section">
        <h3>热销商品</h3>
        <div class="hot-products-list">
          <div v-for="(product, index) in hotProducts" :key="index" class="hot-product-item">
            <div class="product-rank">{{ index + 1 }}</div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-sales">销量: {{ product.sales }}件</div>
            </div>
            <div class="product-amount">¥{{ product.amount.toLocaleString() }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 库存报表 -->
    <div v-if="activeTab === 'inventory'" class="report-content">
      <div class="report-filters">
        <div class="filter-group">
          <label>库存状态</label>
          <select v-model="inventoryFilter.status" @change="generateInventoryReport" class="filter-select">
            <option value="all">全部状态</option>
            <option value="normal">正常</option>
            <option value="low">库存不足</option>
            <option value="excess">库存过剩</option>
          </select>
        </div>
        <div class="filter-group">
          <label>分类</label>
          <select v-model="inventoryFilter.category" @change="generateInventoryReport" class="filter-select">
            <option value="all">全部分类</option>
            <option value="food">食品饮料</option>
            <option value="daily">日用百货</option>
            <option value="electronics">电子产品</option>
            <option value="clothing">服装鞋帽</option>
          </select>
        </div>
      </div>

      <div class="inventory-overview">
        <div class="stat-card">
          <div class="stat-icon total-icon">📦</div>
          <div class="stat-content">
            <div class="stat-value">{{ inventoryOverview.totalItems }}</div>
            <div class="stat-label">商品种类</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon low-icon">⚠️</div>
          <div class="stat-content">
            <div class="stat-value">{{ inventoryOverview.lowStockItems }}</div>
            <div class="stat-label">库存不足</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon excess-icon">📊</div>
          <div class="stat-content">
            <div class="stat-value">{{ inventoryOverview.excessStockItems }}</div>
            <div class="stat-label">库存过剩</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon value-icon">💎</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ inventoryOverview.totalValue.toLocaleString() }}</div>
            <div class="stat-label">库存总值</div>
          </div>
        </div>
      </div>

      <!-- 库存列表 -->
      <div class="inventory-list">
        <table class="inventory-table">
          <thead>
            <tr>
              <th>商品名称</th>
              <th>分类</th>
              <th>当前库存</th>
              <th>安全库存</th>
              <th>库存状态</th>
              <th>库存价值</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in inventoryItems" :key="index">
              <td>{{ item.name }}</td>
              <td>{{ item.categoryName }}</td>
              <td>{{ item.quantity }}</td>
              <td>{{ item.safetyStock }}</td>
              <td>
                <span :class="['status-badge', `status-${item.status}`]">
                  {{ item.statusText }}
                </span>
              </td>
              <td>¥{{ item.value.toLocaleString() }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 员工报表 -->
    <div v-if="activeTab === 'employees'" class="report-content">
      <div class="report-filters">
        <div class="filter-group">
          <label>部门</label>
          <select v-model="employeeFilter.department" @change="generateEmployeeReport" class="filter-select">
            <option value="all">全部部门</option>
            <option value="sales">销售部</option>
            <option value="finance">财务部</option>
            <option value="inventory">库存部</option>
            <option value="management">管理部</option>
          </select>
        </div>
        <div class="filter-group">
          <label>职位</label>
          <select v-model="employeeFilter.position" @change="generateEmployeeReport" class="filter-select">
            <option value="all">全部职位</option>
            <option value="cashier">收银员</option>
            <option value="stocker">库管员</option>
            <option value="sales">销售员</option>
            <option value="manager">管理员</option>
          </select>
        </div>
      </div>

      <div class="employee-overview">
        <div class="stat-card">
          <div class="stat-icon total-icon">👥</div>
          <div class="stat-content">
            <div class="stat-value">{{ employeeOverview.totalEmployees }}</div>
            <div class="stat-label">总员工数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon active-icon">✅</div>
          <div class="stat-content">
            <div class="stat-value">{{ employeeOverview.activeEmployees }}</div>
            <div class="stat-label">在职员工</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon salary-icon">💰</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ employeeOverview.totalSalary.toLocaleString() }}</div>
            <div class="stat-label">月工资总额</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon avg-icon">🎯</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ employeeOverview.avgSalary.toLocaleString() }}</div>
            <div class="stat-label">平均工资</div>
          </div>
        </div>
      </div>

      <!-- 部门分布 -->
      <div class="department-distribution">
        <h3>部门分布</h3>
        <div class="distribution-chart">
          <div v-for="(dept, index) in departmentDistribution" :key="index" class="dept-item">
            <div class="dept-name">{{ dept.name }}</div>
            <div class="dept-bar">
              <div 
                class="dept-fill" 
                :style="{ width: `${(dept.count / employeeOverview.totalEmployees) * 100}%` }"
              ></div>
            </div>
            <div class="dept-count">{{ dept.count }}人</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 财务报表 -->
    <div v-if="activeTab === 'finance'" class="report-content">
      <div class="report-filters">
        <div class="filter-group">
          <label>时间范围</label>
          <select v-model="financeFilter.timeRange" @change="generateFinanceReport" class="filter-select">
            <option value="month">本月</option>
            <option value="quarter">本季度</option>
            <option value="year">本年</option>
          </select>
        </div>
      </div>

      <div class="finance-overview">
        <div class="stat-card">
          <div class="stat-icon revenue-icon">📈</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ financeOverview.revenue.toLocaleString() }}</div>
            <div class="stat-label">总收入</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon expense-icon">📉</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ financeOverview.expense.toLocaleString() }}</div>
            <div class="stat-label">总支出</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon profit-icon">💰</div>
          <div class="stat-content">
            <div class="stat-value">¥{{ financeOverview.profit.toLocaleString() }}</div>
            <div class="stat-label">净利润</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon profit-rate-icon">📊</div>
          <div class="stat-content">
            <div class="stat-value">{{ financeOverview.profitRate }}%</div>
            <div class="stat-label">利润率</div>
          </div>
        </div>
      </div>

      <!-- 收支明细 -->
      <div class="finance-details">
        <h3>收支明细</h3>
        <div class="finance-table-container">
          <table class="finance-table">
            <thead>
              <tr>
                <th>日期</th>
                <th>类型</th>
                <th>项目</th>
                <th>金额</th>
                <th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in financeDetails" :key="index">
                <td>{{ item.date }}</td>
                <td>
                  <span :class="['type-badge', `type-${item.type}`]">
                    {{ item.typeText }}
                  </span>
                </td>
                <td>{{ item.item }}</td>
                <td :class="['amount', item.type === 'income' ? 'income' : 'expense']">
                  {{ item.type === 'income' ? '+' : '-' }}¥{{ item.amount.toLocaleString() }}
                </td>
                <td>
                  <span :class="['status-badge', `status-${item.status}`]">
                    {{ item.statusText }}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

// 状态管理
const activeTab = ref('sales')
const reportTabs = ref([
  { id: 'sales', name: '销售报表' },
  { id: 'inventory', name: '库存报表' },
  { id: 'employees', name: '员工报表' },
  { id: 'finance', name: '财务报表' }
])

// 销售报表过滤条件
const salesFilter = ref({
  timeRange: 'month',
  salesType: 'all'
})

// 销售概览数据
const salesOverview = ref({
  totalSales: 258000,
  totalOrders: 1250,
  growthRate: 15,
  avgOrderValue: 206.4
})

// 销售趋势数据
const salesTrend = ref([
  { label: '1月', value: 220000 },
  { label: '2月', value: 198000 },
  { label: '3月', value: 245000 },
  { label: '4月', value: 230000 },
  { label: '5月', value: 268000 },
  { label: '6月', value: 258000 }
])

// 热销商品
const hotProducts = ref([
  { name: '金龙鱼食用油', sales: 1200, amount: 71880 },
  { name: '伊利纯牛奶', sales: 950, amount: 66405 },
  { name: '海天酱油', sales: 820, amount: 16318 },
  { name: '可口可乐', sales: 1500, amount: 37500 },
  { name: '康师傅方便面', sales: 1100, amount: 49500 }
])

// 库存报表过滤条件
const inventoryFilter = ref({
  status: 'all',
  category: 'all'
})

// 库存概览数据
const inventoryOverview = ref({
  totalItems: 120,
  lowStockItems: 15,
  excessStockItems: 8,
  totalValue: 185000
})

// 库存商品列表
const inventoryItems = ref([
  { name: '金龙鱼食用油', categoryName: '食品饮料', quantity: 120, safetyStock: 50, status: 'normal', statusText: '正常', value: 7188 },
  { name: '伊利纯牛奶', categoryName: '食品饮料', quantity: 200, safetyStock: 80, status: 'normal', statusText: '正常', value: 13980 },
  { name: '海天酱油', categoryName: '食品饮料', quantity: 80, safetyStock: 40, status: 'normal', statusText: '正常', value: 1592 },
  { name: '可口可乐', categoryName: '食品饮料', quantity: 300, safetyStock: 100, status: 'normal', statusText: '正常', value: 750 },
  { name: '康师傅方便面', categoryName: '食品饮料', quantity: 45, safetyStock: 50, status: 'low', statusText: '库存不足', value: 202.5 },
  { name: '宝洁洗衣液', categoryName: '日用百货', quantity: 90, safetyStock: 30, status: 'normal', statusText: '正常', value: 3591 },
  { name: '农夫山泉', categoryName: '食品饮料', quantity: 400, safetyStock: 150, status: 'normal', statusText: '正常', value: 600 },
  { name: '双汇火腿肠', categoryName: '食品饮料', quantity: 120, safetyStock: 50, status: 'normal', statusText: '正常', value: 1908 }
])

// 员工报表过滤条件
const employeeFilter = ref({
  department: 'all',
  position: 'all'
})

// 员工概览数据
const employeeOverview = ref({
  totalEmployees: 25,
  activeEmployees: 22,
  totalSalary: 85000,
  avgSalary: 3400
})

// 部门分布
const departmentDistribution = ref([
  { name: '销售部', count: 12 },
  { name: '库存部', count: 6 },
  { name: '财务部', count: 3 },
  { name: '管理部', count: 4 }
])

// 财务报表过滤条件
const financeFilter = ref({
  timeRange: 'month'
})

// 财务概览数据
const financeOverview = ref({
  revenue: 258000,
  expense: 185000,
  profit: 73000,
  profitRate: 28.3
})

// 财务明细
const financeDetails = ref([
  { date: '2024-01-01', type: 'income', typeText: '收入', item: '销售货款', amount: 258000, status: 'completed', statusText: '已完成' },
  { date: '2024-01-02', type: 'expense', typeText: '支出', item: '员工工资', amount: 85000, status: 'completed', statusText: '已完成' },
  { date: '2024-01-03', type: 'expense', typeText: '支出', item: '租金', amount: 25000, status: 'completed', statusText: '已完成' },
  { date: '2024-01-04', type: 'expense', typeText: '支出', item: '水电费', amount: 8000, status: 'completed', statusText: '已完成' },
  { date: '2024-01-05', type: 'expense', typeText: '支出', item: '进货成本', amount: 67000, status: 'completed', statusText: '已完成' }
])

// 生成销售报表
const generateSalesReport = () => {
  // 模拟数据生成逻辑
  const timeRange = salesFilter.value.timeRange
  const salesType = salesFilter.value.salesType
  
  // 根据时间范围调整数据
  let multiplier = 1
  switch (timeRange) {
    case 'today': multiplier = 0.05; break
    case 'week': multiplier = 0.3; break
    case 'month': multiplier = 1; break
    case 'year': multiplier = 12; break
  }
  
  salesOverview.value = {
    totalSales: Math.floor(258000 * multiplier),
    totalOrders: Math.floor(1250 * multiplier),
    growthRate: Math.floor(Math.random() * 10) + 10,
    avgOrderValue: Math.floor(206.4 * (0.9 + Math.random() * 0.2))
  }
}

// 生成库存报表
const generateInventoryReport = () => {
  // 模拟数据生成逻辑
  console.log('生成库存报表')
}

// 生成员工报表
const generateEmployeeReport = () => {
  // 模拟数据生成逻辑
  console.log('生成员工报表')
}

// 生成财务报表
const generateFinanceReport = () => {
  // 模拟数据生成逻辑
  console.log('生成财务报表')
}

// 导出报表
const exportReport = () => {
  alert('报表导出功能开发中...')
}

onMounted(() => {
  generateSalesReport()
})
</script>

<style scoped>
.reports-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.reports-header {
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

/* 报表标签页 */
.report-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  border-bottom: 1px solid #E5E7EB;
}

.tab-btn {
  padding: 12px 24px;
  border: none;
  border-bottom: 2px solid transparent;
  background-color: transparent;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-btn:hover {
  color: #3B82F6;
}

.tab-btn.active {
  color: #3B82F6;
  border-bottom-color: #3B82F6;
}

/* 报表内容 */
.report-content {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  padding: 24px;
}

/* 报表过滤条件 */
.report-filters {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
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
}

/* 统计卡片 */
.sales-overview,
.inventory-overview,
.employee-overview,
.finance-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background-color: #F9FAFB;
  border-radius: 8px;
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
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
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

/* 销售趋势图表 */
.chart-section {
  margin-bottom: 32px;
}

.chart-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.sales-chart {
  display: flex;
  gap: 16px;
  padding: 20px 0;
  height: 300px;
  align-items: flex-end;
}

.chart-bar {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.bar-container {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: flex-end;
}

.bar {
  width: 100%;
  background-color: #3B82F6;
  border-radius: 4px 4px 0 0;
  transition: height 0.5s ease;
}

.bar-label {
  font-size: 12px;
  color: #6B7280;
}

.bar-value {
  font-size: 12px;
  font-weight: 600;
  color: #374151;
}

/* 热销商品 */
.hot-products-section {
  margin-bottom: 24px;
}

.hot-products-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.hot-products-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-product-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background-color: #F9FAFB;
  border-radius: 8px;
}

.product-rank {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #3B82F6;
  color: white;
  border-radius: 50%;
  font-weight: 600;
  font-size: 14px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 4px;
}

.product-sales {
  font-size: 12px;
  color: #6B7280;
}

.product-amount {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

/* 库存表格 */
.inventory-list {
  margin-top: 24px;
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

/* 部门分布 */
.department-distribution {
  margin-top: 24px;
}

.department-distribution h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.distribution-chart {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dept-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dept-name {
  width: 80px;
  font-size: 14px;
  font-weight: 500;
}

.dept-bar {
  flex: 1;
  height: 20px;
  background-color: #E5E7EB;
  border-radius: 10px;
  overflow: hidden;
}

.dept-fill {
  height: 100%;
  background-color: #3B82F6;
  transition: width 0.5s ease;
}

.dept-count {
  width: 60px;
  font-size: 14px;
  font-weight: 500;
  text-align: right;
}

/* 财务表格 */
.finance-details {
  margin-top: 24px;
}

.finance-details h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.finance-table-container {
  overflow-x: auto;
}

.finance-table {
  width: 100%;
  border-collapse: collapse;
}

.finance-table th,
.finance-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.finance-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.finance-table tr:hover {
  background-color: #F9FAFB;
}

.amount.income {
  color: #10B981;
  font-weight: 500;
}

.amount.expense {
  color: #EF4444;
  font-weight: 500;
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

.status-completed {
  background-color: #D1FAE5;
  color: #065F46;
}

.status-pending {
  background-color: #FEF3C7;
  color: #92400E;
}

/* 类型徽章 */
.type-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.type-income {
  background-color: #D1FAE5;
  color: #065F46;
}

.type-expense {
  background-color: #FEE2E2;
  color: #991B1B;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .reports-container {
    padding: 16px;
  }
  
  .report-filters {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .sales-chart {
    gap: 8px;
  }
  
  .hot-product-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .dept-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .dept-bar {
    width: 100%;
  }
}
</style>