<template>
  <div class="employee-list-container">
    <!-- 顶部操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1>员工列表</h1>
        <p>管理所有员工信息，支持批量操作</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-sm btn-gray" @click="handleRefresh">
          <i class="icon-refresh"></i> 刷新
        </button>
        <button class="btn btn-sm btn-primary" @click="handleAddEmployee">
          <i class="icon-add"></i> 新增员工
        </button>
      </div>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="search-filter-bar">
      <div class="filter-item">
        <input
          type="text"
          v-model="searchForm.keyword"
          placeholder="请输入姓名、工号或手机号"
          class="form-input"
          style="width: 300px"
        />
      </div>
      <div class="filter-item">
        <select v-model="searchForm.department" class="form-select">
          <option value="">全部</option>
          <option value="收银台">收银台</option>
          <option value="理货员">理货员</option>
          <option value="主管">主管</option>
          <option value="店长">店长</option>
        </select>
      </div>
      <div class="filter-item">
        <select v-model="searchForm.status" class="form-select">
          <option value="">全部</option>
          <option value="在职">在职</option>
          <option value="离职">离职</option>
          <option value="待入职">待入职</option>
        </select>
      </div>
      <div class="filter-item">
        <button class="btn btn-sm btn-primary" @click="handleSearch">
          <i class="icon-search"></i> 搜索
        </button>
        <button class="btn btn-sm btn-gray" @click="resetForm">
          重置
        </button>
      </div>
    </div>

    <!-- 批量操作 -->
    <div class="batch-actions" v-if="selectedEmployees.length > 0">
      <span>已选择 {{ selectedEmployees.length }} 项</span>
      <button class="btn btn-sm btn-warning" @click="handleBatchSetLeave">
        批量设置为离职
      </button>
      <button class="btn btn-sm btn-gray" @click="handleBatchExport">
        批量导出 Excel
      </button>
      <button class="btn btn-sm btn-danger" @click="handleBatchDelete">
        批量删除
      </button>
    </div>

    <!-- 员工列表表格 -->
    <div class="table-container">
      <table class="employee-table">
        <thead>
          <tr>
            <th>
              <input
                type="checkbox"
                v-model="selectAll"
                @change="handleSelectAll"
              />
            </th>
            <th>员工编号</th>
            <th>姓名</th>
            <th>工号</th>
            <th>职位</th>
            <th>手机号</th>
            <th>部门</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="employee in employees" :key="employee.id" class="employee-row">
            <td>
              <input
                type="checkbox"
                v-model="selectedEmployees"
                :value="employee.id"
                @change="handleSelectChange"
              />
            </td>
            <td class="employee-id">{{ employee.employeeId }}</td>
            <td class="employee-name">
              <a href="#" @click.prevent="handleViewEmployee(employee.id)">
                {{ employee.name }}
              </a>
            </td>
            <td class="employee-job-number">{{ employee.jobNumber }}</td>
            <td class="employee-position">
              <span :class="['position-tag', getPositionClass(employee.position)]">
                {{ employee.position }}
              </span>
            </td>
            <td class="employee-phone">{{ employee.phone }}</td>
            <td class="employee-department">{{ employee.department }}</td>
            <td class="employee-status">
              <span :class="['status-tag', getStatusClass(employee.status)]">
                {{ employee.status }}
              </span>
            </td>
            <td class="employee-actions">
              <button
                class="btn btn-sm btn-primary"
                @click="handleEditEmployee(employee.id)"
              >
                编辑
              </button>
              <button
                class="btn btn-sm btn-danger"
                @click="handleDeleteEmployee(employee.id)"
              >
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div class="empty-state" v-if="employees.length === 0">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
            <circle cx="9" cy="7" r="4"></circle>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
          </svg>
        </div>
        <h3>暂无员工数据</h3>
        <p>当前没有员工记录</p>
      </div>
    </div>

    <!-- 分页控件 -->
    <div class="pagination-container" v-if="employees.length > 0">
      <div class="pagination-info">
        共 {{ totalElements }} 条，每页 {{ pageSize }} 条
      </div>
      <div class="pagination-controls">
        <button
          class="btn btn-sm btn-gray"
          @click="handlePageChange(currentPage - 1)"
          :disabled="currentPage === 1"
        >
          <i class="icon-prev"></i>
        </button>
        <span class="page-info">
          {{ currentPage }} / {{ totalPages }}
        </span>
        <button
          class="btn btn-sm btn-gray"
          @click="handlePageChange(currentPage + 1)"
          :disabled="currentPage === totalPages"
        >
          <i class="icon-next"></i>
        </button>
      </div>
    </div>

    <!-- 新增/编辑员工弹窗 -->
    <div v-if="showEmployeeDialog" class="dialog-overlay" @click="closeEmployeeDialog">
      <div class="dialog-content" @click.stop>
        <div class="dialog-header">
          <h3>{{ isEditing ? '编辑员工' : '新增员工' }}</h3>
          <button class="btn-close" @click="closeEmployeeDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form class="employee-form">
            <div class="form-group">
              <label for="name">姓名</label>
              <input type="text" id="name" v-model="employeeForm.name" class="form-input" placeholder="请输入姓名" />
            </div>
            <div class="form-group">
              <label for="employeeId">员工编号</label>
              <input type="text" id="employeeId" v-model="employeeForm.employeeId" class="form-input" placeholder="请输入员工编号" />
            </div>
            <div class="form-group">
              <label for="jobNumber">工号</label>
              <input type="text" id="jobNumber" v-model="employeeForm.jobNumber" class="form-input" placeholder="请输入工号" />
            </div>
            <div class="form-group">
              <label for="position">职位</label>
              <select id="position" v-model="employeeForm.position" class="form-select">
                <option value="收银员">收银员</option>
                <option value="理货员">理货员</option>
                <option value="主管">主管</option>
                <option value="店长">店长</option>
              </select>
            </div>
            <div class="form-group">
              <label for="phone">手机号</label>
              <input type="text" id="phone" v-model="employeeForm.phone" class="form-input" placeholder="请输入手机号" />
            </div>
            <div class="form-group">
              <label for="department">部门</label>
              <select id="department" v-model="employeeForm.department" class="form-select">
                <option value="收银台">收银台</option>
                <option value="理货员">理货员</option>
                <option value="主管">主管</option>
                <option value="店长">店长</option>
              </select>
            </div>
            <div class="form-group">
              <label for="status">状态</label>
              <select id="status" v-model="employeeForm.status" class="form-select">
                <option value="在职">在职</option>
                <option value="离职">离职</option>
                <option value="待入职">待入职</option>
              </select>
            </div>
          </form>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-sm btn-gray" @click="closeEmployeeDialog">
            取消
          </button>
          <button class="btn btn-sm btn-primary" @click="handleSaveEmployee">
            保存
          </button>
        </div>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click="closeDeleteDialog">
      <div class="dialog-content dialog-sm" @click.stop>
        <div class="dialog-header">
          <h3>确认删除</h3>
          <button class="btn-close" @click="closeDeleteDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <p>确定要删除该员工吗？</p>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-sm btn-gray" @click="closeDeleteDialog">
            取消
          </button>
          <button class="btn btn-sm btn-danger" @click="confirmDelete">
            确定
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';

// 状态管理
const employees = ref<any[]>([
  {
    id: 1,
    employeeId: 'EMP001',
    name: '张三',
    jobNumber: '1001',
    position: '收银员',
    phone: '1381234',
    department: '收银台',
    status: '在职',
  },
  {
    id: 2,
    employeeId: 'EMP002',
    name: '李四',
    jobNumber: '1002',
    position: '理货员',
    phone: '1395678',
    department: '理货员',
    status: '在职',
  },
  {
    id: 3,
    employeeId: 'EMP003',
    name: '王五',
    jobNumber: '1003',
    position: '主管',
    phone: '1379876',
    department: '主管',
    status: '在职',
  },
  {
    id: 4,
    employeeId: 'EMP004',
    name: '赵六',
    jobNumber: '1004',
    position: '店长',
    phone: '1365432',
    department: '店长',
    status: '在职',
  },
  {
    id: 5,
    employeeId: 'EMP005',
    name: '孙七',
    jobNumber: '1005',
    position: '收银员',
    phone: '1358765',
    department: '收银台',
    status: '离职',
  },
]);
const totalElements = ref(5);
const currentPage = ref(1);
const pageSize = ref(10);
const totalPages = computed(() => Math.ceil(totalElements.value / pageSize.value));

// 搜索表单
const searchForm = ref({
  keyword: '',
  department: '',
  status: '',
});

// 批量选择
const selectedEmployees = ref<number[]>([]);
const selectAll = ref(false);

// 弹窗状态
const showEmployeeDialog = ref(false);
const showDeleteDialog = ref(false);
const isEditing = ref(false);
const currentEmployeeId = ref<number | null>(null);

// 员工表单
const employeeForm = ref({
  name: '',
  employeeId: '',
  jobNumber: '',
  position: '收银员',
  phone: '',
  department: '收银台',
  status: '在职',
});

// 路由
const router = useRouter();

// 生命周期
onMounted(() => {
  fetchEmployees();
});

// 方法
const fetchEmployees = () => {
  // 这里应该调用API获取员工数据
  console.log('Fetching employees...');
};

const handleRefresh = () => {
  // 刷新数据
  fetchEmployees();
};

const handleAddEmployee = () => {
  // 新增员工
  isEditing.value = false;
  currentEmployeeId.value = null;
  employeeForm.value = {
    name: '',
    employeeId: '',
    jobNumber: '',
    position: '收银员',
    phone: '',
    department: '收银台',
    status: '在职',
  };
  showEmployeeDialog.value = true;
};

const handleEditEmployee = (employeeId: number) => {
  // 编辑员工
  isEditing.value = true;
  currentEmployeeId.value = employeeId;
  const employee = employees.value.find(e => e.id === employeeId);
  if (employee) {
    employeeForm.value = { ...employee };
  }
  showEmployeeDialog.value = true;
};

const handleDeleteEmployee = (employeeId: number) => {
  // 删除员工
  currentEmployeeId.value = employeeId;
  showDeleteDialog.value = true;
};

const handleSearch = () => {
  // 搜索员工
  console.log('Searching employees:', searchForm.value);
  fetchEmployees();
};

const resetForm = () => {
  // 重置表单
  searchForm.value = {
    keyword: '',
    department: '',
    status: '',
  };
  fetchEmployees();
};

const handleViewEmployee = (employeeId: number) => {
  // 查看员工详情
  console.log('Viewing employee:', employeeId);
};

const handleSaveEmployee = () => {
  // 保存员工
  console.log('Saving employee:', employeeForm.value);
  showEmployeeDialog.value = false;
  // 这里应该调用API保存员工数据
};

const confirmDelete = () => {
  // 确认删除
  console.log('Deleting employee:', currentEmployeeId.value);
  showDeleteDialog.value = false;
  // 这里应该调用API删除员工数据
};

const closeEmployeeDialog = () => {
  // 关闭员工弹窗
  showEmployeeDialog.value = false;
  currentEmployeeId.value = null;
};

const closeDeleteDialog = () => {
  // 关闭删除弹窗
  showDeleteDialog.value = false;
  currentEmployeeId.value = null;
};

const handleBatchSetLeave = () => {
  // 批量设置为离职
  console.log('Batch setting employees to leave:', selectedEmployees.value);
};

const handleBatchExport = () => {
  // 批量导出Excel
  console.log('Batch exporting employees:', selectedEmployees.value);
};

const handleBatchDelete = () => {
  // 批量删除
  console.log('Batch deleting employees:', selectedEmployees.value);
};

const handlePageChange = (page: number) => {
  // 页码变化
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchEmployees();
  }
};

const handleSelectAll = () => {
  // 全选/取消全选
  if (selectAll.value) {
    selectedEmployees.value = employees.value.map(e => e.id);
  } else {
    selectedEmployees.value = [];
  }
};

const handleSelectChange = () => {
  // 选择变化
  selectAll.value = selectedEmployees.value.length === employees.value.length;
};

const getPositionClass = (position: string) => {
  // 根据职位获取样式类
  switch (position) {
    case '收银员':
      return 'position-cashier';
    case '理货员':
      return 'position-stocker';
    case '主管':
      return 'position-supervisor';
    case '店长':
      return 'position-manager';
    default:
      return '';
  }
};

const getStatusClass = (status: string) => {
  // 根据状态获取样式类
  switch (status) {
    case '在职':
      return 'status-active';
    case '离职':
      return 'status-resigned';
    case '待入职':
      return 'status-pending';
    default:
      return '';
  }
};
</script>

<style scoped lang="scss">
.employee-list-container {
  padding: 20px;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 顶部操作区 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;

  .header-info {
    h1 {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 8px 0;
    }

    p {
      font-size: 14px;
      color: #909399;
      margin: 0;
    }
  }

  .header-actions {
    display: flex;
    gap: 12px;
  }
}

/* 搜索筛选栏 */
.search-filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 6px;

  .filter-item {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

/* 批量操作 */
.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background-color: #ecf5ff;
  border-radius: 6px;
  font-size: 14px;
  color: #409eff;
}

/* 表格样式 */
.table-container {
  margin-bottom: 20px;

  .employee-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 14px;

    th,
    td {
      padding: 12px 16px;
      text-align: left;
      border-bottom: 1px solid #ebeef5;
    }

    th {
      background-color: #f8fafc;
      font-weight: 600;
      color: #303133;
    }

    .employee-row:hover {
      background-color: #e6f4ff;
    }

    .employee-name a {
      font-weight: 600;
      color: #303133;
      text-decoration: none;

      &:hover {
        color: #409eff;
        text-decoration: underline;
      }
    }

    .employee-job-number {
      font-size: 12px;
      color: #909399;
    }

    .position-tag {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;

      &.position-cashier {
        background-color: #dbeafe;
        color: #3b82f6;
      }

      &.position-stocker {
        background-color: #d1fae5;
        color: #10b981;
      }

      &.position-supervisor {
        background-color: #fef3cd;
        color: #f59e0b;
      }

      &.position-manager {
        background-color: #fee2e2;
        color: #ef4444;
      }
    }

    .status-tag {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;

      &.status-active {
        background-color: #d1fae5;
        color: #10b981;
      }

      &.status-resigned {
        background-color: #f3f4f6;
        color: #6b7280;
      }

      &.status-pending {
        background-color: #dbeafe;
        color: #3b82f6;
      }
    }

    .employee-actions {
      display: flex;
      gap: 8px;
    }
  }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  text-align: center;

  .empty-icon {
    color: #c0c4cc;
    margin-bottom: 16px;
  }

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 8px 0;
  }

  p {
    font-size: 14px;
    color: #909399;
    margin: 0;
  }
}

/* 分页控件 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;

  .pagination-info {
    font-size: 14px;
    color: #909399;
  }

  .pagination-controls {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-content {
  background-color: #ffffff;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);

  &.dialog-sm {
    width: 300px;
  }

  .dialog-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #e4e7ed;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }

    .btn-close {
      background: none;
      border: none;
      font-size: 20px;
      cursor: pointer;
      color: #909399;

      &:hover {
        color: #303133;
      }
    }
  }

  .dialog-body {
    padding: 16px;

    .employee-form {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }

    .form-group {
      display: flex;
      flex-direction: column;
      gap: 8px;

      label {
        font-weight: 500;
        font-size: 14px;
      }
    }
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding: 16px;
    border-top: 1px solid #e4e7ed;
  }
}

/* 按钮样式 */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    opacity: 0.9;
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  &.btn-sm {
    padding: 4px 8px;
    font-size: 12px;
  }

  &.btn-primary {
    background-color: #409eff;
    border-color: #409eff;
    color: #ffffff;

    &:hover {
      background-color: #66b1ff;
      border-color: #66b1ff;
    }
  }

  &.btn-gray {
    background-color: #f5f7fa;
    border-color: #ebeef5;
    color: #606266;

    &:hover {
      background-color: #ecf5ff;
      border-color: #dcdfe6;
    }
  }

  &.btn-danger {
    background-color: #ef4444;
    border-color: #ef4444;
    color: #ffffff;

    &:hover {
      background-color: #f87171;
      border-color: #f87171;
    }
  }

  &.btn-warning {
    background-color: #f59e0b;
    border-color: #f59e0b;
    color: #ffffff;

    &:hover {
      background-color: #fbbf24;
      border-color: #fbbf24;
    }
  }
}

/* 表单控件样式 */
.form-input,
.form-select {
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s ease;

  &:focus {
    outline: none;
    border-color: #409eff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  }
}

/* 图标样式 */
.icon-refresh::before {
  content: "🔄";
  margin-right: 4px;
}

.icon-add::before {
  content: "+";
  margin-right: 4px;
}

.icon-search::before {
  content: "🔍";
  margin-right: 4px;
}

.icon-prev::before {
  content: "←";
}

.icon-next::before {
  content: "→";
}
</style>
