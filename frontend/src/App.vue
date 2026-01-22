<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

interface User {
  id: number;
  username: string;
  realName: string;
  role: string;
}

const currentUser = ref<User | null>(null)
const router = useRouter()
const route = useRoute()
const showUserMenu = ref(false)
const sidebarCollapsed = ref(false)
const expandedMenus = ref<Set<string>>(new Set(['dashboard']))

// 获取当前用户信息
const fetchCurrentUser = async () => {
  const token = localStorage.getItem('token')

  if (!token) {
    currentUser.value = null
    return
  }

  try {
    const response = await fetch('http://localhost:8081/api/auth/me', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const userData = await response.json()
      currentUser.value = userData
    } else {
      // Token无效，清除本地存储并跳转到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      currentUser.value = null
      router.push('/login')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    currentUser.value = null
    router.push('/login')
  }
}

// 登出功能
const handleLogout = async () => {
  try {
    await fetch('http://localhost:8081/api/auth/logout', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
        'Content-Type': 'application/json'
      }
    })
  } catch (error) {
    console.error('登出请求失败:', error)
  } finally {
    // 清除本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    currentUser.value = null

    // 跳转到登录页
    router.push('/login')
  }
}

// 检查用户是否已登录
const checkAuth = async () => {
  const token = localStorage.getItem('token')
  if (token) {
    await fetchCurrentUser()
  } else {
    // 如果访问受保护页面但未登录，跳转到登录页
    if (!['/login'].includes(router.currentRoute.value.path)) {
      router.push('/login')
    }
  }
}

// 切换用户菜单
const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value
}

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

// 切换菜单展开/收起
const toggleMenu = (menuKey: string) => {
  if (expandedMenus.value.has(menuKey)) {
    expandedMenus.value.delete(menuKey)
  } else {
    expandedMenus.value.add(menuKey)
  }
}

// 检查菜单是否激活
const isMenuActive = (menuPath: string) => {
  return route.path === menuPath
}

// 检查子菜单是否有激活项
const hasActiveSubMenu = (parentPath: string) => {
  return route.path.startsWith(parentPath)
}

onMounted(() => {
  checkAuth()
})
</script>

<template>
  <div v-if="currentUser" class="app-container">
    <!-- 顶部导航栏 -->
    <header class="top-bar">
      <div class="logo-section" @click="toggleSidebar">
        <div class="logo-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="9" cy="21" r="1"></circle>
            <circle cx="20" cy="21" r="1"></circle>
            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
          </svg>
        </div>
        <h1 class="platform-title">超市管理平台</h1>
      </div>
      <div class="user-actions">
        <!-- 消息通知 -->
        <div class="notification-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
          </svg>
          <span class="notification-badge"></span>
        </div>
        
        <!-- 用户头像 -->
        <div class="user-profile" @click="toggleUserMenu">
          <div class="user-avatar">
            {{ (currentUser?.realName || currentUser?.username || 'U').charAt(0).toUpperCase() }}
          </div>
          <div v-if="showUserMenu" class="user-dropdown">
                <RouterLink to="/profile" class="dropdown-item">个人中心</RouterLink>
                <RouterLink to="/profile/change-password" class="dropdown-item">修改密码</RouterLink>
                <a href="#" class="dropdown-item" @click.prevent="handleLogout">退出登录</a>
              </div>
        </div>
      </div>
    </header>

    <div class="main-content">
      <!-- 侧边栏 -->
      <aside :class="['sidebar', { 'collapsed': sidebarCollapsed }]">
        <nav class="sidebar-nav">
          <!-- 首页 -->
          <div class="nav-item">
            <RouterLink to="/" class="nav-link" :class="{ 'active': isMenuActive('/') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="3" width="7" height="7"></rect>
                  <rect x="14" y="3" width="7" height="7"></rect>
                  <rect x="14" y="14" width="7" height="7"></rect>
                  <rect x="3" y="14" width="7" height="7"></rect>
                </svg>
              </div>
              <span class="nav-text">首页</span>
            </RouterLink>
          </div>

          <!-- 商品管理 -->
          <div class="nav-item">
            <div class="nav-link parent" @click="toggleMenu('products')" :class="{ 'active': hasActiveSubMenu('/products') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20 7h-4V4c0-1.1-.9-2-2-2h-4a2 2 0 0 0-2 2v3H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V9c0-1.1-.9-2-2-2z"></path>
                  <polyline points="16 17 12 13 8 17"></polyline>
                </svg>
              </div>
              <span class="nav-text">商品管理</span>
              <div class="nav-arrow" :class="{ 'rotated': expandedMenus.has('products') }">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              </div>
            </div>
            <div v-if="expandedMenus.has('products')" class="sub-nav">
              <RouterLink to="/products/list" class="sub-nav-item" :class="{ 'active': isMenuActive('/products/list') }">商品列表</RouterLink>
              <RouterLink to="/products/categories" class="sub-nav-item" :class="{ 'active': isMenuActive('/products/categories') }">分类管理</RouterLink>
              <RouterLink to="/products/inventory" class="sub-nav-item" :class="{ 'active': isMenuActive('/products/inventory') }">库存预警</RouterLink>
            </div>
          </div>

          <!-- 订单管理 -->
          <div class="nav-item">
            <div class="nav-link parent" @click="toggleMenu('orders')" :class="{ 'active': hasActiveSubMenu('/orders') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                  <polyline points="14 2 14 8 20 8"></polyline>
                  <line x1="16" y1="13" x2="8" y2="13"></line>
                  <line x1="16" y1="17" x2="8" y2="17"></line>
                  <polyline points="10 9 9 9 8 9"></polyline>
                </svg>
              </div>
              <span class="nav-text">订单管理</span>
              <div class="nav-arrow" :class="{ 'rotated': expandedMenus.has('orders') }">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              </div>
            </div>
            <div v-if="expandedMenus.has('orders')" class="sub-nav">
              <RouterLink to="/orders" class="sub-nav-item" :class="{ 'active': isMenuActive('/orders') }">销售订单</RouterLink>
              <RouterLink to="/orders/returns" class="sub-nav-item" :class="{ 'active': isMenuActive('/orders/returns') }">退货记录</RouterLink>
            </div>
          </div>

          <!-- 员工管理 -->
          <div class="nav-item">
            <div class="nav-link parent" @click="toggleMenu('employees')" :class="{ 'active': hasActiveSubMenu('/employees') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                  <circle cx="9" cy="7" r="4"></circle>
                  <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                  <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                </svg>
              </div>
              <span class="nav-text">员工管理</span>
              <div class="nav-arrow" :class="{ 'rotated': expandedMenus.has('employees') }">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              </div>
            </div>
            <div v-if="expandedMenus.has('employees')" class="sub-nav">
              <RouterLink to="/employees" class="sub-nav-item" :class="{ 'active': isMenuActive('/employees') }">员工列表</RouterLink>
              <RouterLink to="/employees/roles" class="sub-nav-item" :class="{ 'active': isMenuActive('/employees/roles') }">角色权限</RouterLink>
            </div>
          </div>

          <!-- 数据统计 -->
          <div class="nav-item">
            <div class="nav-link parent" @click="toggleMenu('analytics')" :class="{ 'active': hasActiveSubMenu('/analytics') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M18 20V10"></path>
                  <path d="M12 20V4"></path>
                  <path d="M6 20v-6"></path>
                </svg>
              </div>
              <span class="nav-text">数据统计</span>
              <div class="nav-arrow" :class="{ 'rotated': expandedMenus.has('analytics') }">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              </div>
            </div>
            <div v-if="expandedMenus.has('analytics')" class="sub-nav">
              <RouterLink to="/analytics/sales-daily" class="sub-nav-item" :class="{ 'active': isMenuActive('/analytics/sales-daily') }">销售日报</RouterLink>
              <RouterLink to="/analytics/top-selling" class="sub-nav-item" :class="{ 'active': isMenuActive('/analytics/top-selling') }">热销排行</RouterLink>
              <RouterLink to="/analytics/inventory" class="sub-nav-item" :class="{ 'active': isMenuActive('/analytics/inventory') }">库存分析</RouterLink>
            </div>
          </div>

          <!-- 系统设置 -->
          <div class="nav-item">
            <div class="nav-link parent" @click="toggleMenu('settings')" :class="{ 'active': hasActiveSubMenu('/settings') }">
              <div class="nav-icon">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="3"></circle>
                  <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"></path>
                </svg>
              </div>
              <span class="nav-text">系统设置</span>
              <div class="nav-arrow" :class="{ 'rotated': expandedMenus.has('settings') }">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              </div>
            </div>
            <div v-if="expandedMenus.has('settings')" class="sub-nav">
              <RouterLink to="/settings/store" class="sub-nav-item" :class="{ 'active': isMenuActive('/settings/store') }">门店信息</RouterLink>
              <RouterLink to="/settings/payment" class="sub-nav-item" :class="{ 'active': isMenuActive('/settings/payment') }">支付配置</RouterLink>
              <RouterLink to="/settings/logs" class="sub-nav-item" :class="{ 'active': isMenuActive('/settings/logs') }">操作日志</RouterLink>
            </div>
          </div>
        </nav>
      </aside>

      <!-- 主体内容区 -->
      <main class="content" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
        <RouterView @auth-change="checkAuth" />
      </main>
    </div>
  </div>

  <!-- 未登录时显示登录页 -->
  <RouterView v-else @auth-change="checkAuth" />
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  font-family: 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 顶部导航栏 */
.top-bar {
  height: 60px;
  background-color: #FFFFFF;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.logo-icon {
  color: #3B82F6;
}

.platform-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-icon {
  position: relative;
  cursor: pointer;
  color: #6B7280;
  transition: color 0.2s ease;
}

.notification-icon:hover {
  color: #3B82F6;
}

.notification-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 8px;
  height: 8px;
  background-color: #EF4444;
  border-radius: 50%;
}

.user-profile {
  position: relative;
  cursor: pointer;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #3B82F6;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  min-width: 160px;
  z-index: 1001;
}

.dropdown-item {
  display: block;
  padding: 10px 16px;
  color: #374151;
  text-decoration: none;
  font-size: 14px;
  transition: background-color 0.2s ease;
}

.dropdown-item:hover {
  background-color: #F3F4F6;
}

/* 主内容区 */
.main-content {
  display: flex;
  flex: 1;
  margin-top: 60px;
  height: calc(100vh - 60px);
}

/* 侧边栏 */
.sidebar {
  width: 220px;
  background-color: #1E293B;
  color: #94A3B8;
  transition: width 0.3s ease;
  position: fixed;
  left: 0;
  top: 60px;
  bottom: 0;
  overflow-y: auto;
  z-index: 999;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-nav {
  padding: 20px 0;
}

.nav-item {
  margin-bottom: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  padding: 12px 24px;
  color: #94A3B8;
  text-decoration: none;
  transition: all 0.2s ease;
  cursor: pointer;
}

.nav-link:hover {
  color: #FFFFFF;
  background-color: rgba(51, 65, 85, 0.5);
}

.nav-link.active {
  color: #FFFFFF;
  background-color: #334155;
}

.nav-icon {
  margin-right: 12px;
  flex-shrink: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-text {
  flex: 1;
  font-size: 14px;
}

.nav-arrow {
  transition: transform 0.2s ease;
}

.nav-arrow.rotated {
  transform: rotate(180deg);
}

.sub-nav {
  background-color: rgba(51, 65, 85, 0.3);
  padding-left: 56px;
}

.sub-nav-item {
  display: block;
  padding: 10px 0;
  color: #94A3B8;
  text-decoration: none;
  font-size: 13px;
  transition: all 0.2s ease;
}

.sub-nav-item:hover {
  color: #FFFFFF;
}

.sub-nav-item.active {
  color: #FFFFFF;
  font-weight: 500;
}

/* 内容区域 */
.content {
  flex: 1;
  margin-left: 220px;
  transition: margin-left 0.3s ease;
  background-color: #F9FAFB;
  padding: 24px;
  overflow-y: auto;
}

.content.sidebar-collapsed {
  margin-left: 64px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .sidebar {
    width: 180px;
  }
  
  .sidebar.collapsed {
    width: 64px;
  }
  
  .content {
    margin-left: 180px;
  }
  
  .content.sidebar-collapsed {
    margin-left: 64px;
  }
  
  .sub-nav {
    padding-left: 48px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
    width: 220px;
  }
  
  .sidebar.collapsed {
    transform: translateX(0);
    width: 220px;
  }
  
  .content {
    margin-left: 0;
  }
  
  .content.sidebar-collapsed {
    margin-left: 220px;
  }
  
  .platform-title {
    font-size: 14px;
  }
  
  .user-actions {
    gap: 12px;
  }
}
</style>








