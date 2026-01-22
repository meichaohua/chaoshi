<template>
  <div class="employees-container">
    <div class="employees-header">
      <h1 class="page-title">添加员工</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showAddForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          新增员工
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
          <input type="text" v-model="searchKeyword" placeholder="搜索员工姓名或工号" class="search-input">
        </div>
        <div class="filter-box">
          <select v-model="departmentFilter" class="filter-select">
            <option value="">全部部门</option>
            <option value="sales">销售部</option>
            <option value="finance">财务部</option>
            <option value="inventory">库存部</option>
            <option value="management">管理部</option>
          </select>
        </div>
      </div>

      <!-- 员工表单 -->
      <div v-if="showAddForm" class="add-form">
        <div class="form-header">
          <h3>新增员工</h3>
          <button class="close-btn" @click="showAddForm = false">×</button>
        </div>
        <form @submit.prevent="addEmployee">
          <div class="form-grid">
            <div class="form-group">
              <label>员工姓名</label>
              <input type="text" v-model="newEmployee.name" required class="form-input">
            </div>
            <div class="form-group">
              <label>工号</label>
              <input type="text" v-model="newEmployee.employeeId" required class="form-input">
            </div>
            <div class="form-group">
              <label>部门</label>
              <select v-model="newEmployee.department" required class="form-select">
                <option value="sales">销售部</option>
                <option value="finance">财务部</option>
                <option value="inventory">库存部</option>
                <option value="management">管理部</option>
              </select>
            </div>
            <div class="form-group">
              <label>职位</label>
              <select v-model="newEmployee.position" required class="form-select">
                <option value="cashier">收银员</option>
                <option value="stocker">库管员</option>
                <option value="sales">销售员</option>
                <option value="manager">管理员</option>
              </select>
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input type="tel" v-model="newEmployee.phone" required class="form-input">
            </div>
            <div class="form-group">
              <label>入职日期</label>
              <input type="date" v-model="newEmployee.hireDate" required class="form-input">
            </div>
            <div class="form-group">
              <label>基本工资</label>
              <input type="number" v-model="newEmployee.salary" required min="0" step="100" class="form-input">
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="newEmployee.status" required class="form-select">
                <option value="active">在职</option>
                <option value="probation">试用期</option>
                <option value="leave">休假</option>
                <option value="resigned">离职</option>
              </select>
            </div>
          </div>
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="showAddForm = false">取消</button>
            <button type="submit" class="btn btn-primary">确认添加</button>
          </div>
        </form>
      </div>

      <!-- 员工列表 -->
      <div class="employees-list">
        <table class="employees-table">
          <thead>
            <tr>
              <th>工号</th>
              <th>姓名</th>
              <th>部门</th>
              <th>职位</th>
              <th>联系电话</th>
              <th>入职日期</th>
              <th>基本工资</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="employee in filteredEmployees" :key="employee.id">
              <td>{{ employee.employeeId }}</td>
              <td>{{ employee.name }}</td>
              <td>{{ getDepartmentName(employee.department) }}</td>
              <td>{{ getPositionName(employee.position) }}</td>
              <td>{{ employee.phone }}</td>
              <td>{{ employee.hireDate }}</td>
              <td>¥{{ employee.salary.toLocaleString() }}</td>
              <td>
                <span :class="`status-badge status-${employee.status}`">
                  {{ getStatusName(employee.status) }}
                </span>
              </td>
              <td>
                <button class="btn btn-sm btn-primary" @click="editEmployee(employee)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="deleteEmployee(employee.id)">删除</button>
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
      <!-- 员工统计 -->
      <div class="sidebar-card employee-stats">
        <div class="sidebar-header">
          <h3 class="sidebar-title">员工统计</h3>
        </div>
        <div class="sidebar-content">
          <div class="stat-item">
            <div class="stat-label">员工总数</div>
            <div class="stat-value">{{ totalEmployees }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">在职员工</div>
            <div class="stat-value active">{{ activeEmployeesCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">试用期员工</div>
            <div class="stat-value probation">{{ probationEmployeesCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">平均工资</div>
            <div class="stat-value">¥{{ averageSalary.toFixed(2) }}</div>
          </div>
        </div>
      </div>

      <!-- 部门分布 -->
      <div class="sidebar-card department-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">部门分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="distribution-list">
            <div v-for="(dept, index) in departmentDistribution" :key="index" class="distribution-item">
              <div class="distribution-info">
                <div class="distribution-name">{{ getDepartmentName(dept.name) }}</div>
                <div class="distribution-count">{{ dept.count }} 人</div>
              </div>
              <div class="distribution-bar">
                <div class="distribution-fill" :style="{ width: dept.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 职位分布 -->
      <div class="sidebar-card position-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">职位分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="distribution-list">
            <div v-for="(pos, index) in positionDistribution" :key="index" class="distribution-item">
              <div class="distribution-info">
                <div class="distribution-name">{{ getPositionName(pos.name) }}</div>
                <div class="distribution-count">{{ pos.count }} 人</div>
              </div>
              <div class="distribution-bar">
                <div class="distribution-fill" :style="{ width: pos.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 员工状态概览 -->
      <div class="sidebar-card employee-status">
        <div class="sidebar-header">
          <h3 class="sidebar-title">员工状态概览</h3>
        </div>
        <div class="sidebar-content">
          <div class="status-list">
            <div v-for="(status, index) in employeeStatusOverview" :key="index" class="status-item">
              <div class="status-info">
                <div class="status-name">{{ getStatusName(status.name) }}</div>
                <div class="status-count">{{ status.count }} 人</div>
              </div>
              <div class="status-bar">
                <div :class="`status-fill status-${status.name}`" :style="{ width: status.percentage + '%' }"></div>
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
const departmentFilter = ref('')
const showAddForm = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 新增员工数据
const newEmployee = ref({
  name: '',
  employeeId: '',
  department: 'sales',
  position: 'cashier',
  phone: '',
  hireDate: new Date().toISOString().split('T')[0],
  salary: 3000,
  status: 'active'
})

// 模拟员工数据
const employees = ref([
  { id: 1, employeeId: 'EMP001', name: '张三', department: 'sales', position: 'cashier', phone: '13800138001', hireDate: '2023-06-15', salary: 3500, status: 'active' },
  { id: 2, employeeId: 'EMP002', name: '李四', department: 'inventory', position: 'stocker', phone: '13800138002', hireDate: '2023-07-20', salary: 3200, status: 'active' },
  { id: 3, employeeId: 'EMP003', name: '王五', department: 'sales', position: 'sales', phone: '13800138003', hireDate: '2023-08-05', salary: 4000, status: 'probation' },
  { id: 4, employeeId: 'EMP004', name: '赵六', department: 'finance', position: 'cashier', phone: '13800138004', hireDate: '2023-09-10', salary: 3800, status: 'active' },
  { id: 5, employeeId: 'EMP005', name: '钱七', department: 'management', position: 'manager', phone: '13800138005', hireDate: '2023-05-01', salary: 6000, status: 'active' },
  { id: 6, employeeId: 'EMP006', name: '孙八', department: 'inventory', position: 'stocker', phone: '13800138006', hireDate: '2023-10-15', salary: 3200, status: 'probation' },
  { id: 7, employeeId: 'EMP007', name: '周九', department: 'sales', position: 'cashier', phone: '13800138007', hireDate: '2023-11-20', salary: 3500, status: 'active' },
  { id: 8, employeeId: 'EMP008', name: '吴十', department: 'sales', position: 'sales', phone: '13800138008', hireDate: '2023-12-05', salary: 4000, status: 'leave' }
])

// 计算属性
const filteredEmployees = computed(() => {
  let filtered = employees.value.filter(employee => {
    const matchesKeyword = employee.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          employee.employeeId.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesDepartment = !departmentFilter.value || employee.department === departmentFilter.value
    return matchesKeyword && matchesDepartment
  })
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filtered.slice(start, end)
})

const totalPages = computed(() => {
  const filteredCount = employees.value.filter(employee => {
    const matchesKeyword = employee.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) || 
                          employee.employeeId.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesDepartment = !departmentFilter.value || employee.department === departmentFilter.value
    return matchesKeyword && matchesDepartment
  }).length
  return Math.ceil(filteredCount / pageSize.value)
})

// 方法
const getDepartmentName = (department: string) => {
  const departmentMap: Record<string, string> = {
    sales: '销售部',
    finance: '财务部',
    inventory: '库存部',
    management: '管理部'
  }
  return departmentMap[department] || department
}

const getPositionName = (position: string) => {
  const positionMap: Record<string, string> = {
    cashier: '收银员',
    stocker: '库管员',
    sales: '销售员',
    manager: '管理员'
  }
  return positionMap[position] || position
}

const getStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    active: '在职',
    probation: '试用期',
    leave: '休假',
    resigned: '离职'
  }
  return statusMap[status] || status
}

const addEmployee = () => {
  const newEmployeeItem = {
    id: employees.value.length + 1,
    employeeId: newEmployee.value.employeeId,
    name: newEmployee.value.name,
    department: newEmployee.value.department,
    position: newEmployee.value.position,
    phone: newEmployee.value.phone,
    hireDate: newEmployee.value.hireDate || '',
    salary: newEmployee.value.salary,
    status: newEmployee.value.status
  }
  
  employees.value.unshift(newEmployeeItem)
  showAddForm.value = false
  
  // 重置表单
  newEmployee.value = {
    name: '',
    employeeId: '',
    department: 'sales',
    position: 'cashier',
    phone: '',
    hireDate: new Date().toISOString().split('T')[0],
    salary: 3000,
    status: 'active'
  }
}

const editEmployee = (employee: any) => {
  alert(`编辑员工: ${employee.name}`)
}

const deleteEmployee = (id: number) => {
  if (confirm('确定要删除这个员工吗？')) {
    employees.value = employees.value.filter(employee => employee.id !== id)
  }
}

// 计算属性 - 员工统计
const totalEmployees = computed(() => {
  return employees.value.length
})

const activeEmployeesCount = computed(() => {
  return employees.value.filter(employee => employee.status === 'active').length
})

const probationEmployeesCount = computed(() => {
  return employees.value.filter(employee => employee.status === 'probation').length
})

const averageSalary = computed(() => {
  if (employees.value.length === 0) return 0
  const totalSalary = employees.value.reduce((total, employee) => {
    return total + employee.salary
  }, 0)
  return totalSalary / employees.value.length
})

// 部门分布
const departmentDistribution = computed(() => {
  const deptMap = new Map<string, number>()
  
  // 计算每个部门的员工数量
  employees.value.forEach(employee => {
    if (deptMap.has(employee.department)) {
      deptMap.set(employee.department, deptMap.get(employee.department)! + 1)
    } else {
      deptMap.set(employee.department, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = employees.value.length
  return Array.from(deptMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})

// 职位分布
const positionDistribution = computed(() => {
  const posMap = new Map<string, number>()
  
  // 计算每个职位的员工数量
  employees.value.forEach(employee => {
    if (posMap.has(employee.position)) {
      posMap.set(employee.position, posMap.get(employee.position)! + 1)
    } else {
      posMap.set(employee.position, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = employees.value.length
  return Array.from(posMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})

// 员工状态概览
const employeeStatusOverview = computed(() => {
  const statusMap = new Map<string, number>()
  
  // 计算每种状态的员工数量
  employees.value.forEach(employee => {
    if (statusMap.has(employee.status)) {
      statusMap.set(employee.status, statusMap.get(employee.status)! + 1)
    } else {
      statusMap.set(employee.status, 1)
    }
  })
  
  // 转换为数组并计算百分比
  const total = employees.value.length
  return Array.from(statusMap.entries()).map(([name, count]) => {
    return {
      name,
      count,
      percentage: total > 0 ? Math.round((count / total) * 100) : 0
    }
  }).sort((a, b) => b.count - a.count)
})
</script>

<style scoped>
.employees-container {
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

.employees-header {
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
.employees-list {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  overflow: hidden;
  margin-bottom: 24px;
}

.employees-table {
  width: 100%;
  border-collapse: collapse;
}

.employees-table th,
.employees-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
}

.employees-table th {
  background-color: #F9FAFB;
  font-weight: 600;
  font-size: 14px;
  color: #374151;
}

.employees-table tr:hover {
  background-color: #F9FAFB;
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

.status-probation {
  background-color: #FEF3C7;
  color: #92400E;
}

.status-leave {
  background-color: #DBEAFE;
  color: #1E40AF;
}

.status-resigned {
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

/* 员工统计样式 */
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

.stat-value.active {
  color: #065F46;
}

.stat-value.probation {
  color: #92400E;
}

/* 分布样式 */
.distribution-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.distribution-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.distribution-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  background-color: #6366F1;
  border-radius: 4px;
  transition: width 0.3s ease;
}

/* 状态概览样式 */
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

.status-fill.status-active {
  background-color: #10B981;
}

.status-fill.status-probation {
  background-color: #F59E0B;
}

.status-fill.status-leave {
  background-color: #3B82F6;
}

.status-fill.status-resigned {
  background-color: #EF4444;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .employees-container {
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
  .employees-container {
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
  
  .employees-table {
    font-size: 13px;
  }
  
  .employees-table th,
  .employees-table td {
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