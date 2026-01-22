<template>
  <div class="dashboard">
    <!-- 页面标题 -->
    <div class="dashboard-header">
      <div class="title-section">
        <h1 class="welcome-title">欢迎回来，{{ username }}！</h1>
        <p class="subtitle">今日营业概览</p>
      </div>
      <div class="header-actions">
          <button class="refresh-btn" @click="refreshData" :disabled="isRefreshing">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" :class="{ 'rotating': isRefreshing }">
              <path d="M21.5 2v6h-6M2.5 22v-6h6"></path>
              <path d="M2 12a10 10 0 0 0 18.8-4.3M22 12a10 10 0 0 0-18.8 4.2"></path>
            </svg>
            {{ isRefreshing ? '刷新中...' : '刷新' }}
          </button>
          <div class="date-filter">
            <select v-model="selectedTimeRange" @change="handleTimeRangeChange" class="time-range-select">
              <option value="today">今日</option>
              <option value="week">一周</option>
              <option value="month">一月</option>
              <option value="year">一年</option>
            </select>
          </div>
        </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 核心数据卡片 -->
      <div class="stats-cards">
        <!-- 今日销售额 -->
        <div class="stat-card">
          <div class="card-header">
            <h3 class="card-title">今日销售额</h3>
            <div class="card-icon sales-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
                <polyline points="7 10 12 15 17 10"></polyline>
                <line x1="12" y1="15" x2="12" y2="3"></line>
              </svg>
            </div>
          </div>
          <div class="card-content">
            <div class="stat-value">¥{{ salesAmount.toLocaleString() }}</div>
            <div class="stat-trend positive">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
              </svg>
              {{ salesGrowth }}% vs 昨日
            </div>
          </div>
        </div>

        <!-- 待处理订单 -->
        <div class="stat-card">
          <div class="card-header">
            <h3 class="card-title">待处理订单</h3>
            <div class="card-icon order-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
            </div>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ pendingOrders }} 笔</div>
            <div class="stat-trend warning">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"></circle>
                <line x1="12" y1="8" x2="12" y2="12"></line>
                <line x1="12" y1="16" x2="12.01" y2="16"></line>
              </svg>
              {{ overdueOrders }} 笔超时
            </div>
          </div>
        </div>

        <!-- 库存预警 -->
        <div class="stat-card warning-card">
          <div class="card-header">
            <h3 class="card-title">库存预警</h3>
            <div class="card-icon inventory-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 7h-4V4c0-1.1-.9-2-2-2h-4a2 2 0 0 0-2 2v3H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V9c0-1.1-.9-2-2-2z"></path>
                <polyline points="16 17 12 13 8 17"></polyline>
              </svg>
            </div>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ lowStockItems }} 个商品</div>
            <div class="stat-trend warning">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"></circle>
                <line x1="12" y1="8" x2="12" y2="12"></line>
                <line x1="12" y1="16" x2="12.01" y2="16"></line>
              </svg>
              低于安全库存
            </div>
          </div>
        </div>

        <!-- 在线员工 -->
        <div class="stat-card">
          <div class="card-header">
            <h3 class="card-title">在线员工</h3>
            <div class="card-icon employee-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
            </div>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ onlineEmployees }} 人</div>
            <div class="stat-trend normal">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"></circle>
                <line x1="12" y1="16" x2="12" y2="12"></line>
                <line x1="12" y1="8" x2="12.01" y2="8"></line>
              </svg>
              收银台 ×{{ cashiers }}, 理货 ×{{ stockers }}, 主管 ×{{ managers }}
            </div>
          </div>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-section">
        <!-- 近7天销售趋势图 -->
        <div class="chart-card sales-trend">
          <div class="chart-header">
            <h3 class="chart-title">近7天销售趋势</h3>
          </div>
          <div class="chart-content">
            <div class="trend-chart">
              <!-- 模拟图表数据 -->
              <div class="chart-placeholder">
                <div class="chart-bars">
                  <div v-for="(day, index) in last7Days" :key="index" class="bar" :class="{ 'today': day.isToday }" :style="{ height: day.height + '%' }">
                    <div class="bar-value">¥{{ day.value.toLocaleString() }}</div>
                    <div class="bar-label">{{ day.label }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 热销商品 Top 5 -->
        <div class="chart-card hot-products">
          <div class="chart-header">
            <h3 class="chart-title">热销商品 Top 5</h3>
          </div>
          <div class="chart-content">
            <div class="hot-products-list">
              <div v-for="(product, index) in hotProducts" :key="index" class="product-item" :class="`top${index + 1}`">
                <div class="product-rank">{{ product.rank }}</div>
                <div class="product-info">
                  <div class="product-name">{{ product.name }}</div>
                </div>
                <div class="product-sales">{{ product.sales }} 件</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 快捷入口 -->
      <div class="quick-actions">
        <h3 class="actions-title">常用操作</h3>
        <div class="actions-grid">
          <div class="action-item" @click="navigateTo('inventory')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 7h-4V4c0-1.1-.9-2-2-2h-4a2 2 0 0 0-2 2v3H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V9c0-1.1-.9-2-2-2z"></path>
                <polyline points="16 17 12 13 8 17"></polyline>
              </svg>
            </div>
            <div class="action-label">快速入库</div>
          </div>
          <div class="action-item" @click="navigateTo('orders')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
            </div>
            <div class="action-label">新建订单</div>
          </div>
          <div class="action-item" @click="navigateTo('employees')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
            </div>
            <div class="action-label">添加员工</div>
          </div>
          <div class="action-item" @click="navigateTo('reports')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 20V10"></path>
                <path d="M12 20V4"></path>
                <path d="M6 20v-6"></path>
              </svg>
            </div>
            <div class="action-label">查看报表</div>
          </div>
          <div class="action-item" @click="navigateTo('inventory-query')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="9" cy="9" r="7"></circle>
                <path d="M21 21l-8-8"></path>
              </svg>
            </div>
            <div class="action-label">库存查询</div>
          </div>
          <div class="action-item" @click="navigateTo('customers')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"></path>
                <circle cx="12" cy="10" r="3"></circle>
              </svg>
            </div>
            <div class="action-label">客户管理</div>
          </div>
          <div class="action-item" @click="navigateTo('suppliers')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 2v20"></path>
                <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
              </svg>
            </div>
            <div class="action-label">供应商管理</div>
          </div>
          <div class="action-item" @click="navigateTo('settings')">
            <div class="action-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
              </svg>
            </div>
            <div class="action-label">系统设置</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧边栏 -->
    <div class="sidebar">
      <!-- 系统通知 -->
      <div class="sidebar-card notifications">
        <div class="sidebar-header">
          <h3 class="sidebar-title">系统通知</h3>
          <span class="notification-badge">{{ notifications.length }}</span>
        </div>
        <div class="sidebar-content">
          <div class="notification-list">
            <div v-for="(notification, index) in notifications" :key="index" class="notification-item" :class="{ 'unread': notification.unread }">
              <div class="notification-icon" :class="notification.type">
                <svg v-if="notification.type === 'warning'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="10"></circle>
                  <line x1="12" y1="8" x2="12" y2="12"></line>
                  <line x1="12" y1="16" x2="12.01" y2="16"></line>
                </svg>
                <svg v-else-if="notification.type === 'info'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="10"></circle>
                  <line x1="12" y1="16" x2="12" y2="12"></line>
                  <line x1="12" y1="8" x2="12.01" y2="8"></line>
                </svg>
                <svg v-else-if="notification.type === 'success'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                  <polyline points="22 4 12 14.01 9 11.01"></polyline>
                </svg>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ notification.title }}</div>
                <div class="notification-time">{{ notification.time }}</div>
              </div>
            </div>
          </div>
          <button class="view-all-btn">查看全部</button>
        </div>
      </div>

      <!-- 快速操作指南 -->
      <div class="sidebar-card quick-guide">
        <div class="sidebar-header">
          <h3 class="sidebar-title">快速操作指南</h3>
        </div>
        <div class="sidebar-content">
          <div class="guide-list">
            <div class="guide-item">
              <div class="guide-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                </svg>
              </div>
              <div class="guide-content">
                <div class="guide-title">系统设置</div>
                <div class="guide-desc">管理用户权限和系统配置</div>
              </div>
            </div>
            <div class="guide-item">
              <div class="guide-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20 7h-4V4c0-1.1-.9-2-2-2h-4a2 2 0 0 0-2 2v3H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V9c0-1.1-.9-2-2-2z"></path>
                  <polyline points="16 17 12 13 8 17"></polyline>
                </svg>
              </div>
              <div class="guide-content">
                <div class="guide-title">库存管理</div>
                <div class="guide-desc">添加、编辑和查询库存商品</div>
              </div>
            </div>
            <div class="guide-item">
              <div class="guide-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14 2 14 8 20 8"></polyline>
                  <line x1="16" y1="13" x2="8" y2="13"></line>
                  <line x1="16" y1="17" x2="8" y2="17"></line>
                  <polyline points="10 9 9 9 8 9"></polyline>
                </svg>
              </div>
              <div class="guide-content">
                <div class="guide-title">订单管理</div>
                <div class="guide-desc">处理客户订单和退货</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统状态 -->
      <div class="sidebar-card system-status">
        <div class="sidebar-header">
          <h3 class="sidebar-title">系统状态</h3>
        </div>
        <div class="sidebar-content">
          <div class="status-item">
            <div class="status-label">系统版本</div>
            <div class="status-value">v1.0.0</div>
          </div>
          <div class="status-item">
            <div class="status-label">数据库状态</div>
            <div class="status-value online">正常</div>
          </div>
          <div class="status-item">
            <div class="status-label">服务器状态</div>
            <div class="status-value online">正常</div>
          </div>
          <div class="status-item">
            <div class="status-label">上次备份</div>
            <div class="status-value">{{ lastBackup }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('管理员')
const isRefreshing = ref(false)

// 时间范围选择
const selectedTimeRange = ref('today')

// 核心数据
const salesAmount = ref(12850)
const salesGrowth = ref(12)
const pendingOrders = ref(8)
const overdueOrders = ref(2)
const lowStockItems = ref(15)
const onlineEmployees = ref(6)
const cashiers = ref(3)
const stockers = ref(2)
const managers = ref(1)

// 系统通知
const notifications = ref([
  { title: '库存预警：15个商品库存不足', time: '10分钟前', type: 'warning', unread: true },
  { title: '系统已完成自动备份', time: '1小时前', type: 'success', unread: true },
  { title: '新员工已添加：张三', time: '2小时前', type: 'info', unread: false },
  { title: '订单超时提醒：1笔订单未处理', time: '3小时前', type: 'warning', unread: false }
])

// 上次备份时间
const lastBackup = ref('2024-01-20 02:00')

// 近7天销售数据
const last7Days = ref([
  { label: '1/13', value: 8500, height: 60, isToday: false },
  { label: '1/14', value: 10200, height: 75, isToday: false },
  { label: '1/15', value: 9100, height: 65, isToday: false },
  { label: '1/16', value: 11000, height: 80, isToday: false },
  { label: '1/17', value: 9800, height: 70, isToday: false },
  { label: '1/18', value: 11800, height: 85, isToday: false },
  { label: '今日', value: 12850, height: 95, isToday: true }
])

// 热销商品
const hotProducts = ref([
  { rank: '🥇', name: '金龙鱼食用油', sales: 86 },
  { rank: '🥈', name: '伊利纯牛奶', sales: 72 },
  { rank: '🥉', name: '海天酱油', sales: 65 },
  { rank: '4', name: '可口可乐', sales: 58 },
  { rank: '5', name: '康师傅方便面', sales: 45 }
])

// 模拟获取用户信息
const fetchUserInfo = () => {
  // 实际项目中这里会从后端获取用户信息
  const user = localStorage.getItem('user')
  if (user) {
    try {
      const userData = JSON.parse(user)
      username.value = userData.realName || userData.username || '管理员'
    } catch (error) {
      console.error('解析用户信息失败:', error)
    }
  }
}

// 生成随机数据
const generateRandomData = () => {
  // 根据时间范围调整数据规模
  let baseMultiplier = 1
  switch (selectedTimeRange.value) {
    case 'week':
      baseMultiplier = 7
      break
    case 'month':
      baseMultiplier = 30
      break
    case 'year':
      baseMultiplier = 365
      break
  }

  // 销售额：基础值 * 时间范围倍数
  const baseSales = Math.floor(Math.random() * 5000) + 10000
  salesAmount.value = Math.floor(baseSales * baseMultiplier)
  // 销售增长率：5-20%之间
  salesGrowth.value = Math.floor(Math.random() * 16) + 5
  // 待处理订单：基础值 * 时间范围倍数
  pendingOrders.value = Math.floor((Math.random() * 8) + 5) * baseMultiplier
  // 超时订单：0-3之间 * 时间范围倍数
  overdueOrders.value = Math.floor(Math.random() * 4) * Math.max(1, Math.floor(baseMultiplier / 7))
  // 库存预警：10-20之间
  lowStockItems.value = Math.floor(Math.random() * 11) + 10
  // 在线员工：4-8之间
onlineEmployees.value = Math.floor(Math.random() * 5) + 4
// 人员分布
cashiers.value = Math.floor(Math.random() * 3) + 2
stockers.value = Math.floor(Math.random() * 2) + 1
managers.value = Math.floor(Math.random() * 2) + 1

// 生成近7天销售数据
const baseValue = Math.floor(Math.random() * 2000) + 8000
  last7Days.value = last7Days.value.map((day, index) => {
    if (day.isToday) {
      return {
        ...day,
        value: salesAmount.value,
        height: Math.min(100, Math.floor((salesAmount.value / (baseValue * baseMultiplier + 5000)) * 100))
      }
    }
    const randomValue = baseValue * baseMultiplier + Math.floor(Math.random() * 3000) - 1500
    return {
      ...day,
      value: Math.max(7000 * baseMultiplier, randomValue),
      height: Math.min(100, Math.floor((randomValue / (baseValue * baseMultiplier + 5000)) * 100))
    }
  })

  // 生成热销商品数据
  const products = [
    '金龙鱼食用油', '伊利纯牛奶', '海天酱油', '可口可乐', '康师傅方便面',
    '宝洁洗衣液', '农夫山泉', '双汇火腿肠', '统一冰红茶', '娃哈哈矿泉水'
  ]
  const shuffledProducts = [...products].sort(() => Math.random() - 0.5)
  hotProducts.value = shuffledProducts.slice(0, 5).map((product, index) => {
    const baseSales = 80 - (index * 10)
    const randomSales = Math.floor(Math.random() * 10) + baseSales
    return {
      rank: index < 3 ? ['🥇', '🥈', '🥉'][index] || '' : (index + 1).toString() || '',
      name: product,
      sales: Math.floor(randomSales * baseMultiplier)
    }
  })
}

// 导航到指定页面
const navigateTo = (page: string) => {
  const routes: Record<string, string> = {
    inventory: '/inventory',
    orders: '/new-orders',
    employees: '/new-employees',
    reports: '/reports',
    'inventory-query': '/inventory-query',
    customers: '/customers',
    suppliers: '/suppliers',
    settings: '/new-settings'
  }
  const routePath = routes[page] || '/'
  router.push(routePath)
}

// 处理时间范围变化
const handleTimeRangeChange = () => {
  refreshData()
}

// 刷新数据
const refreshData = async () => {
  isRefreshing.value = true
  // 模拟网络请求延迟
  await new Promise(resolve => setTimeout(resolve, 800))
  generateRandomData()
  isRefreshing.value = false
}

onMounted(() => {
  fetchUserInfo()
  generateRandomData()
})
</script>

<style scoped>
.dashboard {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面标题 */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.title-section h1 {
  font-size: 24px;
  font-weight: 600;
  color: #1F2937;
  margin: 0 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #6B7280;
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background-color: #F3F4F6;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  font-size: 14px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-btn:hover {
  background-color: #E5E7EB;
  color: #3B82F6;
}

.refresh-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.refresh-btn:disabled:hover {
  background-color: #F3F4F6;
  color: #374151;
}

/* 刷新旋转动画 */
@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.rotating {
  animation: rotate 1s linear infinite;
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background-color: #FFFFFF;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  font-size: 14px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
}

.date-filter:hover {
  border-color: #3B82F6;
  color: #3B82F6;
}

/* 时间范围选择器 */
.time-range-select {
  border: none;
  background: transparent;
  color: inherit;
  font-size: 14px;
  cursor: pointer;
  outline: none;
  padding: 4px 0;
  min-width: 80px;
}

.time-range-select option {
  background-color: #FFFFFF;
  color: #374151;
  padding: 8px;
}

/* 核心数据卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background-color: #F8FAFC;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  transition: all 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.warning-card {
  border: 1px solid rgba(245, 158, 11, 0.3);
  background-color: rgba(254, 243, 199, 0.3);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-title {
  font-size: 14px;
  font-weight: 500;
  color: #6B7280;
  margin: 0;
}

.card-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.sales-icon {
  background-color: #3B82F6;
}

.order-icon {
  background-color: #10B981;
}

.inventory-icon {
  background-color: #F59E0B;
}

.employee-icon {
  background-color: #8B5CF6;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1F2937;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.stat-trend.positive {
  color: #10B981;
}

.stat-trend.warning {
  color: #F59E0B;
}

.stat-trend.normal {
  color: #6B7280;
}

/* 图表区域 */
.charts-section {
  display: grid;
  grid-template-columns: 60% 40%;
  gap: 24px;
  margin-bottom: 32px;
}

@media (max-width: 1200px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
}

.chart-card {
  background-color: #FFFFFF;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.chart-header {
  margin-bottom: 20px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

/* 销售趋势图 */
.trend-chart {
  height: 300px;
  position: relative;
}

.chart-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding-bottom: 30px;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  width: 100%;
  height: 100%;
  gap: 16px;
}

.bar {
  flex: 1;
  background-color: rgba(59, 130, 246, 0.2);
  border-radius: 4px 4px 0 0;
  position: relative;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  padding-top: 8px;
}

.bar:hover {
  background-color: rgba(59, 130, 246, 0.4);
}

.bar.today {
  background-color: #3B82F6;
}

.bar-value {
  font-size: 12px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.bar.today .bar-value {
  color: white;
}

.bar-label {
  font-size: 11px;
  color: #9CA3AF;
  position: absolute;
  bottom: -24px;
}

/* 热销商品 */
.hot-products-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background-color: #F8FAFC;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.product-item:hover {
  background-color: #F3F4F6;
}

.product-rank {
  font-size: 16px;
  font-weight: 600;
  width: 24px;
  text-align: center;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.product-sales {
  font-size: 14px;
  font-weight: 600;
  color: #3B82F6;
}

/* 快捷入口 */
.quick-actions {
  margin-top: 32px;
}

.actions-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0 0 16px 0;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px;
  background-color: #FFFFFF;
  border: 1px solid #E5E7EB;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  border-color: #3B82F6;
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #F3F4F6;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #3B82F6;
  transition: all 0.2s ease;
}

.action-item:hover .action-icon {
  background-color: #3B82F6;
  color: white;
}

.action-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard {
    padding: 16px;
  }
  
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 主要内容和侧边栏布局 */
.dashboard {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 32px;
  max-width: 1400px;
}

.main-content {
  grid-column: 1;
}

.sidebar {
  grid-column: 2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 侧边栏卡片 */
.sidebar-card {
  background-color: #FFFFFF;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  transition: all 0.2s ease;
}

.sidebar-card:hover {
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.sidebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin: 0;
}

.notification-badge {
  background-color: #EF4444;
  color: white;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 20px;
  text-align: center;
}

/* 通知列表 */
.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.2s ease;
  border-left: 3px solid transparent;
}

.notification-item:hover {
  background-color: #F3F4F6;
}

.notification-item.unread {
  background-color: #EFF6FF;
  border-left-color: #3B82F6;
}

.notification-icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.notification-icon.warning {
  background-color: #FEF3C7;
  color: #F59E0B;
}

.notification-icon.info {
  background-color: #EFF6FF;
  color: #3B82F6;
}

.notification-icon.success {
  background-color: #D1FAE5;
  color: #10B981;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.notification-time {
  font-size: 12px;
  color: #9CA3AF;
  margin: 0;
}

.view-all-btn {
  width: 100%;
  padding: 8px 16px;
  background-color: #F3F4F6;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  font-size: 14px;
  color: #3B82F6;
  cursor: pointer;
  transition: all 0.2s ease;
}

.view-all-btn:hover {
  background-color: #E5E7EB;
  color: #2563EB;
}

/* 快速操作指南 */
.guide-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.guide-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.guide-item:hover {
  background-color: #F3F4F6;
}

.guide-icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #F3F4F6;
  color: #3B82F6;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.guide-content {
  flex: 1;
  min-width: 0;
}

.guide-title {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin: 0 0 2px 0;
}

.guide-desc {
  font-size: 12px;
  color: #6B7280;
  margin: 0;
  line-height: 1.4;
}

/* 系统状态 */
.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #F3F4F6;
}

.status-item:last-child {
  border-bottom: none;
}

.status-label {
  font-size: 13px;
  color: #6B7280;
}

.status-value {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.status-value.online {
  color: #10B981;
}

/* 响应式布局调整 */
@media (max-width: 1200px) {
  .dashboard {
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
  .sidebar {
    flex-direction: column;
  }
  
  .sidebar-card {
    min-width: 100%;
  }
}
</style>