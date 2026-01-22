<template>
  <div class="settings-container">
    <div class="settings-header">
      <h1 class="page-title">系统设置</h1>
    </div>

    <!-- 设置标签页 -->
    <div class="settings-tabs">
      <button 
        v-for="tab in settingsTabs" 
        :key="tab.id"
        :class="['tab-btn', { active: activeTab === tab.id }]"
        @click="activeTab = tab.id"
      >
        {{ tab.name }}
      </button>
    </div>

    <!-- 基本设置 -->
    <div v-if="activeTab === 'basic'" class="settings-content">
      <div class="setting-section">
        <h3>基本信息</h3>
        <div class="setting-form">
          <div class="form-grid">
            <div class="form-group">
              <label>系统名称</label>
              <input type="text" v-model="basicSettings.systemName" class="form-input">
            </div>
            <div class="form-group">
              <label>系统版本</label>
              <input type="text" v-model="basicSettings.systemVersion" disabled class="form-input disabled">
            </div>
            <div class="form-group">
              <label>公司名称</label>
              <input type="text" v-model="basicSettings.companyName" class="form-input">
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input type="tel" v-model="basicSettings.contactPhone" class="form-input">
            </div>
            <div class="form-group">
              <label>电子邮箱</label>
              <input type="email" v-model="basicSettings.contactEmail" class="form-input">
            </div>
            <div class="form-group">
              <label>地址</label>
              <input type="text" v-model="basicSettings.address" class="form-input">
            </div>
          </div>
          <div class="form-actions">
            <button class="btn btn-primary" @click="saveBasicSettings">保存设置</button>
          </div>
        </div>
      </div>

      <div class="setting-section">
        <h3>业务设置</h3>
        <div class="setting-form">
          <div class="form-grid">
            <div class="form-group">
              <label>默认销售税率</label>
              <input type="number" v-model="basicSettings.taxRate" min="0" max="100" step="0.1" class="form-input">
              <span class="form-hint">%</span>
            </div>
            <div class="form-group">
              <label>库存预警阈值</label>
              <input type="number" v-model="basicSettings.stockAlertThreshold" min="0" class="form-input">
            </div>
            <div class="form-group">
              <label>默认分页大小</label>
              <select v-model="basicSettings.pageSize" class="form-select">
                <option value="10">10条/页</option>
                <option value="20">20条/页</option>
                <option value="50">50条/页</option>
                <option value="100">100条/页</option>
              </select>
            </div>
            <div class="form-group">
              <label>销售单前缀</label>
              <input type="text" v-model="basicSettings.orderPrefix" class="form-input">
            </div>
          </div>
          <div class="form-actions">
            <button class="btn btn-primary" @click="saveBasicSettings">保存设置</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户管理 -->
    <div v-if="activeTab === 'users'" class="settings-content">
      <div class="users-header">
        <h3>用户管理</h3>
        <button class="btn btn-primary" @click="showAddUserForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增用户
        </button>
      </div>

      <!-- 搜索 -->
      <div class="user-search">
        <input type="text" v-model="userSearchKeyword" placeholder="搜索用户名或真实姓名" class="search-input">
      </div>

      <!-- 用户列表 -->
      <div class="users-list">
        <table class="users-table">
          <thead>
            <tr>
              <th>用户ID</th>
              <th>用户名</th>
              <th>真实姓名</th>
              <th>角色</th>
              <th>状态</th>
              <th>最后登录</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in filteredUsers" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.realName }}</td>
              <td>
                <span :class="`role-badge role-${user.role}`">
                  {{ getRoleName(user.role) }}
                </span>
              </td>
              <td>
                <span :class="`status-badge status-${user.status}`">
                  {{ getStatusName(user.status) }}
                </span>
              </td>
              <td>{{ user.lastLogin || '从未登录' }}</td>
              <td>
                <button class="btn btn-sm btn-primary" @click="editUser(user)">编辑</button>
                <button class="btn btn-sm btn-secondary" @click="resetPassword(user)">重置密码</button>
                <button class="btn btn-sm btn-danger" @click="deleteUser(user.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 新增用户表单 -->
      <div v-if="showAddUserForm" class="add-user-form">
        <div class="form-header">
          <h3>新增用户</h3>
          <button class="close-btn" @click="showAddUserForm = false">×</button>
        </div>
        <form @submit.prevent="addUser">
          <div class="form-grid">
            <div class="form-group">
              <label>用户名</label>
              <input type="text" v-model="newUser.username" required class="form-input">
            </div>
            <div class="form-group">
              <label>真实姓名</label>
              <input type="text" v-model="newUser.realName" required class="form-input">
            </div>
            <div class="form-group">
              <label>密码</label>
              <input type="password" v-model="newUser.password" required class="form-input">
            </div>
            <div class="form-group">
              <label>确认密码</label>
              <input type="password" v-model="newUser.confirmPassword" required class="form-input">
            </div>
            <div class="form-group">
              <label>角色</label>
              <select v-model="newUser.role" required class="form-select">
                <option value="admin">管理员</option>
                <option value="manager">经理</option>
                <option value="staff">普通员工</option>
              </select>
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="newUser.status" required class="form-select">
                <option value="active">启用</option>
                <option value="inactive">禁用</option>
              </select>
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showAddUserForm = false">取消</button>
            <button type="submit" class="btn btn-primary">确认添加</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 权限设置 -->
    <div v-if="activeTab === 'permissions'" class="settings-content">
      <div class="permissions-section">
        <h3>角色权限</h3>
        <div class="role-permissions">
          <div v-for="role in roles" :key="role.id" class="role-section">
            <div class="role-header">
              <h4>{{ getRoleName(role.role) }}</h4>
              <button class="btn btn-sm btn-primary" @click="saveRolePermissions(role.role)">保存权限</button>
            </div>
            <div class="permission-grid">
              <div v-for="permission in permissions" :key="permission.id" class="permission-item">
                <label class="permission-label">
                  <input 
                    type="checkbox" 
                    :checked="role.permissions.includes(permission.key)"
                    @change="togglePermission(role.role, permission.key)"
                  >
                  <span>{{ permission.name }}</span>
                  <small>{{ permission.description }}</small>
                </label>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 系统日志 -->
    <div v-if="activeTab === 'logs'" class="settings-content">
      <div class="logs-section">
        <h3>系统日志</h3>
        <div class="logs-filter">
          <div class="filter-row">
            <div class="filter-group">
              <label>日志类型</label>
              <select v-model="logFilter.type" class="filter-select">
                <option value="">全部类型</option>
                <option value="login">登录日志</option>
                <option value="operation">操作日志</option>
                <option value="error">错误日志</option>
              </select>
            </div>
            <div class="filter-group">
              <label>时间范围</label>
              <input type="date" v-model="logFilter.startDate" class="date-input">
              <span>至</span>
              <input type="date" v-model="logFilter.endDate" class="date-input">
            </div>
            <button class="btn btn-primary" @click="filterLogs">查询</button>
            <button class="btn btn-secondary" @click="clearLogs">清空日志</button>
          </div>
        </div>
        <div class="logs-list">
          <table class="logs-table">
            <thead>
              <tr>
                <th>时间</th>
                <th>类型</th>
                <th>用户</th>
                <th>IP地址</th>
                <th>操作内容</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="log in logs" :key="log.id">
                <td>{{ log.timestamp }}</td>
                <td>
                  <span :class="`log-type-badge type-${log.type}`">
                    {{ getLogTypeName(log.type) }}
                  </span>
                </td>
                <td>{{ log.username }}</td>
                <td>{{ log.ip }}</td>
                <td>{{ log.content }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- 数据备份 -->
    <div v-if="activeTab === 'backup'" class="settings-content">
      <div class="backup-section">
        <h3>数据备份</h3>
        <div class="backup-info">
          <div class="info-item">
            <span class="info-label">数据库大小：</span>
            <span class="info-value">{{ backupInfo.dbSize }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">上次备份：</span>
            <span class="info-value">{{ backupInfo.lastBackup || '从未备份' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">备份文件数：</span>
            <span class="info-value">{{ backupInfo.backupCount }}个</span>
          </div>
        </div>
        <div class="backup-actions">
          <button class="btn btn-primary" @click="createBackup">立即备份</button>
          <button class="btn btn-secondary" @click="downloadBackup">下载备份</button>
          <button class="btn btn-danger" @click="restoreBackup">恢复备份</button>
        </div>
        <div class="backup-schedule">
          <h4>自动备份设置</h4>
          <div class="form-grid">
            <div class="form-group">
              <label>备份频率</label>
              <select v-model="backupSettings.frequency" class="form-select">
                <option value="daily">每天</option>
                <option value="weekly">每周</option>
                <option value="monthly">每月</option>
                <option value="manual">手动备份</option>
              </select>
            </div>
            <div class="form-group">
              <label>备份时间</label>
              <input type="time" v-model="backupSettings.time" class="form-input">
            </div>
            <div class="form-group">
              <label>保留备份数</label>
              <input type="number" v-model="backupSettings.retentionCount" min="1" max="100" class="form-input">
            </div>
          </div>
          <div class="form-actions">
            <button class="btn btn-primary" @click="saveBackupSettings">保存设置</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

// 状态管理
const activeTab = ref('basic')
const settingsTabs = ref([
  { id: 'basic', name: '基本设置' },
  { id: 'users', name: '用户管理' },
  { id: 'permissions', name: '权限设置' },
  { id: 'logs', name: '系统日志' },
  { id: 'backup', name: '数据备份' }
])

// 基本设置
const basicSettings = ref({
  systemName: '超市管理系统',
  systemVersion: '1.0.0',
  companyName: '示例公司',
  contactPhone: '13800138000',
  contactEmail: 'contact@example.com',
  address: '北京市朝阳区',
  taxRate: 13,
  stockAlertThreshold: 20,
  pageSize: 20,
  orderPrefix: 'ORD'
})

// 用户管理
const userSearchKeyword = ref('')
const showAddUserForm = ref(false)
const newUser = ref({
  username: '',
  realName: '',
  password: '',
  confirmPassword: '',
  role: 'staff',
  status: 'active'
})

// 模拟用户数据
const users = ref([
  { id: 1, username: 'admin', realName: '系统管理员', role: 'admin', status: 'active', lastLogin: '2024-01-20 10:00:00' },
  { id: 2, username: 'manager', realName: '经理', role: 'manager', status: 'active', lastLogin: '2024-01-19 15:30:00' },
  { id: 3, username: 'staff1', realName: '员工1', role: 'staff', status: 'active', lastLogin: '2024-01-18 09:15:00' },
  { id: 4, username: 'staff2', realName: '员工2', role: 'staff', status: 'inactive', lastLogin: '2024-01-15 14:20:00' }
])

// 权限管理
const roles = ref([
  { id: 1, role: 'admin', permissions: ['dashboard', 'inventory', 'orders', 'employees', 'reports', 'customers', 'suppliers', 'settings'] },
  { id: 2, role: 'manager', permissions: ['dashboard', 'inventory', 'orders', 'employees', 'reports', 'customers', 'suppliers'] },
  { id: 3, role: 'staff', permissions: ['dashboard', 'inventory', 'orders'] }
])

const permissions = ref([
  { id: 1, key: 'dashboard', name: '仪表盘', description: '查看系统仪表盘' },
  { id: 2, key: 'inventory', name: '库存管理', description: '管理商品库存' },
  { id: 3, key: 'orders', name: '订单管理', description: '管理销售订单' },
  { id: 4, key: 'employees', name: '员工管理', description: '管理员工信息' },
  { id: 5, key: 'reports', name: '报表查看', description: '查看系统报表' },
  { id: 6, key: 'customers', name: '客户管理', description: '管理客户信息' },
  { id: 7, key: 'suppliers', name: '供应商管理', description: '管理供应商信息' },
  { id: 8, key: 'settings', name: '系统设置', description: '修改系统设置' }
])

// 系统日志
const logFilter = ref({
  type: '',
  startDate: '',
  endDate: ''
})

const logs = ref([
  { id: 1, timestamp: '2024-01-20 10:00:00', type: 'login', username: 'admin', ip: '192.168.1.1', content: '管理员登录系统' },
  { id: 2, timestamp: '2024-01-20 09:30:00', type: 'operation', username: 'manager', ip: '192.168.1.2', content: '修改了商品价格' },
  { id: 3, timestamp: '2024-01-19 15:45:00', type: 'error', username: 'staff1', ip: '192.168.1.3', content: '操作失败：权限不足' },
  { id: 4, timestamp: '2024-01-19 14:20:00', type: 'operation', username: 'admin', ip: '192.168.1.1', content: '新增了供应商' }
])

// 数据备份
const backupInfo = ref({
  dbSize: '25.6 MB',
  lastBackup: '2024-01-19 02:00:00',
  backupCount: 5
})

const backupSettings = ref({
  frequency: 'daily',
  time: '02:00',
  retentionCount: 7
})

// 计算属性
const filteredUsers = computed(() => {
  if (!userSearchKeyword.value) return users.value
  const keyword = userSearchKeyword.value.toLowerCase()
  return users.value.filter(user => 
    user.username.toLowerCase().includes(keyword) || 
    user.realName.toLowerCase().includes(keyword)
  )
})

// 方法
const saveBasicSettings = () => {
  alert('基本设置已保存')
}

const getRoleName = (role: string) => {
  const roleMap: Record<string, string> = {
    admin: '管理员',
    manager: '经理',
    staff: '普通员工'
  }
  return roleMap[role] || role
}

const getStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    active: '启用',
    inactive: '禁用'
  }
  return statusMap[status] || status
}

const addUser = () => {
  if (newUser.value.password !== newUser.value.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }
  
  const newUserItem = {
    id: users.value.length + 1,
    username: newUser.value.username,
    realName: newUser.value.realName,
    role: newUser.value.role,
    status: newUser.value.status,
    lastLogin: ''
  }
  
  users.value.push(newUserItem)
  showAddUserForm.value = false
  
  // 重置表单
  newUser.value = {
    username: '',
    realName: '',
    password: '',
    confirmPassword: '',
    role: 'staff',
    status: 'active'
  }
}

const editUser = (user: any) => {
  alert(`编辑用户: ${user.username}`)
}

const resetPassword = (user: any) => {
  if (confirm(`确定要重置 ${user.username} 的密码吗？`)) {
    alert(`${user.username} 的密码已重置为: 123456`)
  }
}

const deleteUser = (id: number) => {
  if (confirm('确定要删除这个用户吗？')) {
    users.value = users.value.filter(user => user.id !== id)
  }
}

const togglePermission = (role: string, permissionKey: string) => {
  const roleItem = roles.value.find(r => r.role === role)
  if (roleItem) {
    const index = roleItem.permissions.indexOf(permissionKey)
    if (index > -1) {
      roleItem.permissions.splice(index, 1)
    } else {
      roleItem.permissions.push(permissionKey)
    }
  }
}

const saveRolePermissions = (role: string) => {
  alert(`${getRoleName(role)} 的权限已保存`)
}

const filterLogs = () => {
  alert('日志查询功能开发中...')
}

const clearLogs = () => {
  if (confirm('确定要清空所有系统日志吗？')) {
    logs.value = []
    alert('系统日志已清空')
  }
}

const getLogTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    login: '登录',
    operation: '操作',
    error: '错误'
  }
  return typeMap[type] || type
}

const createBackup = () => {
  alert('备份创建中...')
  setTimeout(() => {
    backupInfo.value.lastBackup = new Date().toLocaleString('zh-CN')
    backupInfo.value.backupCount++
    alert('备份创建成功')
  }, 1000)
}

const downloadBackup = () => {
  alert('备份下载功能开发中...')
}

const restoreBackup = () => {
  if (confirm('确定要恢复备份吗？这将覆盖当前系统数据！')) {
    alert('备份恢复功能开发中...')
  }
}

const saveBackupSettings = () => {
  alert('备份设置已保存')
}
</script>

<style scoped>
.settings-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.settings-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

/* 设置标签页 */
.settings-tabs {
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

/* 设置内容 */
.settings-content {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  padding: 24px;
}

/* 设置区块 */
.setting-section {
  margin-bottom: 32px;
}

.setting-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

/* 表单样式 */
.setting-form {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 20px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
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

.form-input.disabled {
  background-color: #F3F4F6;
  cursor: not-allowed;
}

.form-hint {
  font-size: 12px;
  color: #6B7280;
  margin-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

/* 按钮样式 */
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

/* 用户管理 */
.users-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.users-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.user-search {
  margin-bottom: 16px;
}

.search-input {
  width: 100%;
  padding: 10px 16px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
}

.users-list {
  margin-bottom: 24px;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
}

.users-table th,
.users-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.users-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.users-table tr:hover {
  background-color: #F9FAFB;
}

/* 角色和状态徽章 */
.role-badge, .status-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.role-admin {
  background-color: #D1FAE5;
  color: #065F46;
}

.role-manager {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.role-staff {
  background-color: #FDE68A;
  color: #92400E;
}

.status-active {
  background-color: #D1FAE5;
  color: #065F46;
}

.status-inactive {
  background-color: #FEE2E2;
  color: #991B1B;
}

/* 新增用户表单 */
.add-user-form {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  margin-top: 24px;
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

/* 权限设置 */
.role-section {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
}

.role-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.role-header h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
}

.permission-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
}

.permission-item {
  background-color: white;
  border-radius: 6px;
  padding: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.permission-label {
  display: flex;
  flex-direction: column;
  gap: 4px;
  cursor: pointer;
}

.permission-label input[type="checkbox"] {
  margin-bottom: 4px;
}

.permission-label span {
  font-size: 14px;
  font-weight: 500;
}

.permission-label small {
  font-size: 12px;
  color: #6B7280;
}

/* 系统日志 */
.logs-filter {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 24px;
}

.filter-row {
  display: flex;
  gap: 16px;
  align-items: center;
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

.filter-select, .date-input {
  padding: 8px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  font-size: 14px;
}

.logs-table {
  width: 100%;
  border-collapse: collapse;
}

.logs-table th,
.logs-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.logs-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.logs-table tr:hover {
  background-color: #F9FAFB;
}

.log-type-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.type-login {
  background-color: #D1FAE5;
  color: #065F46;
}

.type-operation {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.type-error {
  background-color: #FEE2E2;
  color: #991B1B;
}

/* 数据备份 */
.backup-info {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 14px;
  color: #6B7280;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.backup-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
}

.backup-schedule {
  background-color: #F9FAFB;
  border-radius: 8px;
  padding: 20px;
}

.backup-schedule h4 {
  margin: 0 0 16px 0;
  font-size: 14px;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .settings-container {
    padding: 16px;
  }
  
  .settings-tabs {
    flex-wrap: wrap;
  }
  
  .tab-btn {
    padding: 8px 16px;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .users-table, .logs-table {
    font-size: 13px;
  }
  
  .users-table th, .users-table td,
  .logs-table th, .logs-table td {
    padding: 8px 12px;
  }
  
  .permission-grid {
    grid-template-columns: 1fr;
  }
  
  .backup-actions {
    flex-direction: column;
  }
  
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>