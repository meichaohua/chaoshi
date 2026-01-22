<template>
  <div class="operation-logs-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1>操作日志</h1>
        <p>记录所有管理员操作行为，支持审计追踪</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-primary" @click="exportExcel">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
          导出 Excel
        </button>
        <button class="btn btn-secondary" @click="refreshData">
          刷新
        </button>
      </div>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="filter-section">
      <div class="filter-form">
        <div class="filter-group">
          <div class="search-box">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="11" cy="11" r="8"></circle>
              <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
            </svg>
            <input 
              type="text" 
              v-model="searchKeyword" 
              placeholder="请输入用户名、操作类型或IP"
              class="search-input"
            >
            <button v-if="searchKeyword" class="clear-search" @click="clearSearch">
              ×
            </button>
          </div>
        </div>
        <div class="filter-group">
          <label for="operationType">操作类型</label>
          <select id="operationType" v-model="selectedOperationType" class="form-select">
            <option value="all">全部</option>
            <option value="login">登录</option>
            <option value="add_product">新增商品</option>
            <option value="update_order">修改订单</option>
            <option value="delete_employee">删除员工</option>
            <option value="update_permission">修改权限</option>
          </select>
        </div>
        <div class="filter-group">
          <label for="timeRange">时间范围</label>
          <select id="timeRange" v-model="selectedTimeRange" class="form-select">
            <option value="today">今日</option>
            <option value="yesterday">昨日</option>
            <option value="this_week">本周</option>
            <option value="this_month">本月</option>
            <option value="custom">自定义</option>
          </select>
        </div>
        <div class="filter-group">
          <button class="btn btn-primary" @click="applyFilters">
            查询
          </button>
        </div>
      </div>
    </div>

    <!-- 日志列表表格 -->
    <div class="logs-table-container">
      <div class="table-header">
        <span>共 {{ filteredLogs.length }} 条记录</span>
        <div class="table-actions">
          <button class="btn btn-sm btn-secondary" @click="toggleAutoRefresh">
            {{ autoRefresh ? '关闭自动刷新' : '开启自动刷新' }}
          </button>
        </div>
      </div>
      <table class="logs-table">
        <thead>
          <tr>
            <th>操作人</th>
            <th>操作类型</th>
            <th>操作详情</th>
            <th>IP地址</th>
            <th>时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in paginatedLogs" :key="log.id" class="log-row">
            <td>
              <div class="operator-info">
                <span class="operator-name">{{ log.operator }}</span>
                <span class="operator-role">{{ log.role }}</span>
              </div>
            </td>
            <td>
              <span :class="['operation-type-tag', getOperationTypeClass(log.operationType)]">
                {{ getOperationTypeText(log.operationType) }}
              </span>
            </td>
            <td class="operation-detail">
              {{ log.detail }}
            </td>
            <td class="ip-address">{{ log.ipAddress }}</td>
            <td class="operation-time">{{ log.time }}</td>
            <td>
              <button class="btn btn-sm btn-secondary" @click="viewLogDetail(log.id)">
                查看详情
              </button>
            </td>
          </tr>
          <tr v-if="paginatedLogs.length === 0">
            <td colspan="6" class="empty-state">
              暂无日志记录
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页控件 -->
    <div class="pagination" v-if="totalPages > 1">
      <button 
        class="btn btn-sm btn-secondary" 
        @click="currentPage = 1" 
        :disabled="currentPage === 1"
      >
        首页
      </button>
      <button 
        class="btn btn-sm btn-secondary" 
        @click="currentPage--" 
        :disabled="currentPage === 1"
      >
        上一页
      </button>
      <span class="page-info">
        第 {{ currentPage }} / {{ totalPages }} 页
      </span>
      <button 
        class="btn btn-sm btn-secondary" 
        @click="currentPage++" 
        :disabled="currentPage === totalPages"
      >
        下一页
      </button>
      <button 
        class="btn btn-sm btn-secondary" 
        @click="currentPage = totalPages" 
        :disabled="currentPage === totalPages"
      >
        末页
      </button>
      <div class="page-size-selector">
        <label for="pageSize">每页显示：</label>
        <select id="pageSize" v-model="pageSize" @change="currentPage = 1" class="form-select-sm">
          <option value="10">10条</option>
          <option value="20">20条</option>
          <option value="50">50条</option>
          <option value="100">100条</option>
        </select>
      </div>
    </div>

    <!-- 日志详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>日志详情</h3>
          <button class="modal-close" @click="closeDetailModal">
            ×
          </button>
        </div>
        <div class="modal-body">
          <div class="detail-item">
            <label>操作人：</label>
            <span>{{ selectedLog?.operator }} ({{ selectedLog?.role }})</span>
          </div>
          <div class="detail-item">
            <label>操作类型：</label>
            <span>{{ selectedLog ? getOperationTypeText(selectedLog.operationType) : '' }}</span>
          </div>
          <div class="detail-item">
            <label>操作详情：</label>
            <span>{{ selectedLog?.detail }}</span>
          </div>
          <div class="detail-item">
            <label>IP地址：</label>
            <span>{{ selectedLog?.ipAddress }}</span>
          </div>
          <div class="detail-item">
            <label>用户代理：</label>
            <span>{{ selectedLog?.userAgent }}</span>
          </div>
          <div class="detail-item">
            <label>操作时间：</label>
            <span>{{ selectedLog?.time }}</span>
          </div>
          <div class="detail-item">
            <label>状态：</label>
            <span :class="['status-tag', selectedLog?.status]">
              {{ selectedLog?.status === 'success' ? '成功' : '失败' }}
            </span>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeDetailModal">
            关闭
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';

// 响应式数据
const searchKeyword = ref('');
const selectedOperationType = ref('all');
const selectedTimeRange = ref('today');
const currentPage = ref(1);
const pageSize = ref(10);
const autoRefresh = ref(false);
const showDetailModal = ref(false);
const selectedLog = ref<any>(null);

// 日志数据
const logs = ref([
  {
    id: 1,
    operator: '张三',
    role: '管理员',
    operationType: 'login',
    detail: '用户登录成功',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:30:45',
    status: 'success'
  },
  {
    id: 2,
    operator: '李四',
    role: '运营',
    operationType: 'add_product',
    detail: '商品编号 SP001234 添加成功',
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:25:30',
    status: 'success'
  },
  {
    id: 3,
    operator: '王五',
    role: '客服',
    operationType: 'update_order',
    detail: '订单编号 OD004567 状态更新为已发货',
    ipAddress: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:20:15',
    status: 'success'
  },
  {
    id: 4,
    operator: '张三',
    role: '管理员',
    operationType: 'delete_employee',
    detail: '删除员工 ID: 10086 成功',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:15:00',
    status: 'success'
  },
  {
    id: 5,
    operator: '张三',
    role: '管理员',
    operationType: 'update_permission',
    detail: '更新角色权限：运营角色添加商品管理权限',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:10:45',
    status: 'success'
  },
  {
    id: 6,
    operator: '赵六',
    role: '测试',
    operationType: 'login',
    detail: '用户登录失败：密码错误',
    ipAddress: '192.168.1.103',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:05:30',
    status: 'failed'
  },
  {
    id: 7,
    operator: '李四',
    role: '运营',
    operationType: 'add_product',
    detail: '商品编号 SP001235 添加成功',
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 11:00:15',
    status: 'success'
  },
  {
    id: 8,
    operator: '王五',
    role: '客服',
    operationType: 'update_order',
    detail: '订单编号 OD004568 状态更新为已完成',
    ipAddress: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 10:55:00',
    status: 'success'
  },
  {
    id: 9,
    operator: '张三',
    role: '管理员',
    operationType: 'login',
    detail: '用户登录成功',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 10:50:45',
    status: 'success'
  },
  {
    id: 10,
    operator: '李四',
    role: '运营',
    operationType: 'add_product',
    detail: '商品编号 SP001236 添加成功',
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 10:45:30',
    status: 'success'
  },
  {
    id: 11,
    operator: '王五',
    role: '客服',
    operationType: 'update_order',
    detail: '订单编号 OD004569 状态更新为已退款',
    ipAddress: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 10:40:15',
    status: 'success'
  },
  {
    id: 12,
    operator: '张三',
    role: '管理员',
    operationType: 'update_permission',
    detail: '更新角色权限：客服角色添加订单管理权限',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    time: '2026-01-20 10:35:00',
    status: 'success'
  }
]);

// 计算属性
const filteredLogs = computed(() => {
  return logs.value.filter(log => {
    const matchesKeyword = !searchKeyword.value || 
      log.operator.includes(searchKeyword.value) || 
      log.detail.includes(searchKeyword.value) || 
      log.ipAddress.includes(searchKeyword.value);
    
    const matchesType = selectedOperationType.value === 'all' || 
      log.operationType === selectedOperationType.value;
    
    return matchesKeyword && matchesType;
  });
});

const totalPages = computed(() => {
  return Math.ceil(filteredLogs.value.length / pageSize.value);
});

const paginatedLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredLogs.value.slice(start, end);
});

// 方法
const applyFilters = () => {
  currentPage.value = 1;
  console.log('应用筛选条件:', {
    searchKeyword: searchKeyword.value,
    operationType: selectedOperationType.value,
    timeRange: selectedTimeRange.value
  });
};

const clearSearch = () => {
  searchKeyword.value = '';
};

const exportExcel = () => {
  console.log('导出Excel');
  alert('导出Excel功能');
};

const refreshData = () => {
  console.log('刷新数据');
  // 模拟刷新数据
  setTimeout(() => {
    alert('数据已刷新');
  }, 300);
};

const toggleAutoRefresh = () => {
  autoRefresh.value = !autoRefresh.value;
  console.log('自动刷新:', autoRefresh.value);
};

const viewLogDetail = (logId: number) => {
  selectedLog.value = logs.value.find(log => log.id === logId);
  showDetailModal.value = true;
};

const closeDetailModal = () => {
  showDetailModal.value = false;
  selectedLog.value = null;
};

const getOperationTypeClass = (type: string) => {
  switch (type) {
    case 'login': return 'login';
    case 'add_product': return 'add';
    case 'update_order': return 'update';
    case 'delete_employee': return 'delete';
    case 'update_permission': return 'permission';
    default: return '';
  }
};

const getOperationTypeText = (type: string) => {
  switch (type) {
    case 'login': return '登录';
    case 'add_product': return '新增商品';
    case 'update_order': return '修改订单';
    case 'delete_employee': return '删除员工';
    case 'update_permission': return '修改权限';
    default: return type;
  }
};

// 自动刷新定时器
let autoRefreshTimer: number | null = null;

// 生命周期
onMounted(() => {
  console.log('操作日志页面加载');
});

onUnmounted(() => {
  if (autoRefreshTimer) {
    clearInterval(autoRefreshTimer);
  }
});
</script>

<style scoped lang="scss">
.operation-logs-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;

  .header-content {
    h1 {
      font-size: 28px;
      font-weight: 600;
      color: #1f2937;
      margin: 0 0 8px 0;
    }

    p {
      font-size: 16px;
      color: #6b7280;
      margin: 0;
    }
  }

  .header-actions {
    display: flex;
    gap: 12px;

    button {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
}

/* 筛选栏 */
.filter-section {
  margin-bottom: 24px;

  .filter-form {
    display: flex;
    gap: 16px;
    align-items: flex-end;
    background-color: #f3f4f6;
    padding: 20px;
    border-radius: 12px;

    .filter-group {
      display: flex;
      flex-direction: column;
      gap: 4px;

      label {
        font-size: 14px;
        font-weight: 500;
        color: #374151;
      }

      .form-select {
        padding: 8px 12px;
        border: 1px solid #d1d5db;
        border-radius: 4px;
        font-size: 14px;
        min-width: 160px;
      }

      .search-box {
        position: relative;
        min-width: 300px;

        .search-input {
          width: 100%;
          padding: 8px 12px 8px 40px;
          border: 1px solid #d1d5db;
          border-radius: 4px;
          font-size: 14px;
        }

        svg {
          position: absolute;
          left: 12px;
          top: 50%;
          transform: translateY(-50%);
          color: #9ca3af;
        }

        .clear-search {
          position: absolute;
          right: 12px;
          top: 50%;
          transform: translateY(-50%);
          background: none;
          border: none;
          cursor: pointer;
          color: #9ca3af;
          font-size: 16px;
        }
      }
    }
  }
}

/* 表格容器 */
.logs-table-container {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;

  .table-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid #e5e7eb;

    span {
      color: #6b7280;
      font-size: 14px;
    }

    .table-actions {
      display: flex;
      gap: 8px;
    }
  }

  .logs-table {
    width: 100%;
    border-collapse: collapse;

    th, td {
      padding: 12px 20px;
      text-align: left;
      border-bottom: 1px solid #e5e7eb;
      font-size: 14px;
    }

    th {
      background-color: #f3f4f6;
      font-weight: 600;
      color: #374151;
    }

    .log-row:hover {
      background-color: #f9fafb;
    }

    .operator-info {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .operator-name {
        font-weight: 500;
        color: #374151;
      }

      .operator-role {
        font-size: 12px;
        color: #6b7280;
      }
    }

    .operation-type-tag {
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 500;

      &.login {
        background-color: #dbeafe;
        color: #1e40af;
      }

      &.add {
        background-color: #d1fae5;
        color: #065f46;
      }

      &.update {
        background-color: #fef3c7;
        color: #92400e;
      }

      &.delete {
        background-color: #fef2f2;
        color: #991b1b;
      }

      &.permission {
        background-color: #ede9fe;
        color: #5b21b6;
      }
    }

    .operation-detail {
      max-width: 300px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      color: #6b7280;
    }

    .ip-address {
      color: #6b7280;
    }

    .operation-time {
      color: #6b7280;
    }

    .empty-state {
      text-align: center;
      padding: 40px 0;
      color: #6b7280;
    }
  }
}

/* 分页控件 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-top: 1px solid #e5e7eb;

  .page-info {
    margin: 0 16px;
    color: #6b7280;
    font-size: 14px;
  }

  .page-size-selector {
    display: flex;
    align-items: center;
    gap: 8px;

    label {
      font-size: 14px;
      color: #6b7280;
    }

    .form-select-sm {
      padding: 4px 8px;
      border: 1px solid #d1d5db;
      border-radius: 4px;
      font-size: 12px;
    }
  }
}

/* 详情弹窗 */
.modal-overlay {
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

.modal-content {
  background-color: #ffffff;
  border-radius: 12px;
  width: 80%;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;

  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    border-bottom: 1px solid #e5e7eb;

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #374151;
      margin: 0;
    }

    .modal-close {
      background: none;
      border: none;
      cursor: pointer;
      font-size: 20px;
      color: #6b7280;
    }
  }

  .modal-body {
    padding: 20px;

    .detail-item {
      display: flex;
      margin-bottom: 16px;

      label {
        width: 100px;
        font-weight: 600;
        color: #374151;
      }

      span {
        flex: 1;
        color: #6b7280;
      }

      .status-tag {
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 12px;
        font-weight: 500;

        &.success {
          background-color: #d1fae5;
          color: #065f46;
        }

        &.failed {
          background-color: #fef2f2;
          color: #991b1b;
        }
      }
    }
  }

  .modal-footer {
    display: flex;
    justify-content: flex-end;
    padding: 20px;
    border-top: 1px solid #e5e7eb;
  }
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;

  &.btn-sm {
    padding: 6px 12px;
    font-size: 12px;
  }

  &.btn-primary {
    background-color: #3b82f6;
    color: #ffffff;

    &:hover {
      background-color: #2563eb;
    }
  }

  &.btn-secondary {
    background-color: #6b7280;
    color: #ffffff;

    &:hover {
      background-color: #4b5563;
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .operation-logs-container {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;

    .header-actions {
      width: 100%;
      justify-content: flex-end;
    }
  }

  .filter-form {
    flex-direction: column;
    align-items: stretch !important;
    gap: 12px !important;

    .filter-group {
      width: 100%;

      .search-box {
        min-width: 100% !important;
      }

      .form-select {
        min-width: 100% !important;
      }
    }
  }

  .logs-table {
    th, td {
      padding: 8px 12px !important;
      font-size: 12px !important;
    }

    .operation-detail {
      max-width: 100px !important;
    }
  }

  .pagination {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;

    .page-size-selector {
      width: 100%;
      justify-content: space-between;
    }
  }

  .modal-content {
    width: 95% !important;
    margin: 16px;
  }
}
</style>