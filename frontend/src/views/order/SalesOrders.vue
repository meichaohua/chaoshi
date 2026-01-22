<template>
  <div class="sales-orders-container">
    <!-- 顶部操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1>销售订单</h1>
        <p>查看所有已生成的销售订单，支持筛选与导出</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-sm btn-gray" @click="handleRefresh">
          <i class="icon-refresh"></i> 刷新
        </button>
        <button class="btn btn-sm btn-primary" @click="handleExport">
          <i class="icon-export"></i> 导出 Excel
        </button>
      </div>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="search-filter-bar">
      <div class="filter-item">
        <input
          type="text"
          v-model="searchForm.keyword"
          placeholder="请输入订单号、客户姓名或手机号"
          class="form-input"
          style="width: 300px"
        />
      </div>
      <div class="filter-item">
        <select v-model="searchForm.status" class="form-select">
          <option value="">全部</option>
          <option value="待付款">待付款</option>
          <option value="已付款">已付款</option>
          <option value="已发货">已发货</option>
          <option value="已完成">已完成</option>
          <option value="已取消">已取消</option>
        </select>
      </div>
      <div class="filter-item">
        <input
          type="date"
          v-model="searchForm.startDate"
          class="form-input date-input"
          placeholder="开始日期"
        />
        <span class="date-separator">-</span>
        <input
          type="date"
          v-model="searchForm.endDate"
          class="form-input date-input"
          placeholder="结束日期"
        />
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
    <div class="batch-actions" v-if="selectedOrders.length > 0">
      <span>已选择 {{ selectedOrders.length }} 项</span>
      <button class="btn btn-sm btn-primary" @click="handleBatchShip">
        批量发货
      </button>
      <button class="btn btn-sm btn-gray" @click="handleBatchPrint">
        批量打印
      </button>
      <button class="btn btn-sm btn-danger" @click="handleBatchDelete">
        批量删除
      </button>
    </div>

    <!-- 订单列表表格 -->
    <div class="table-container">
      <table class="order-table">
        <thead>
          <tr>
            <th>
              <input
                type="checkbox"
                v-model="selectAll"
                @change="handleSelectAll"
              />
            </th>
            <th>订单编号</th>
            <th>客户信息</th>
            <th>金额</th>
            <th>数量</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id" class="order-row">
            <td>
              <input
                type="checkbox"
                v-model="selectedOrders"
                :value="order.id"
                @change="handleSelectChange"
              />
            </td>
            <td class="order-number">
              <a href="#" @click.prevent="handleViewOrder(order.id)">
                {{ order.orderNumber }}
              </a>
            </td>
            <td class="customer-info">
              {{ order.customerName }}（{{ order.customerPhone }}）
            </td>
            <td class="order-amount" style="text-align: right">
              ¥{{ order.totalAmount.toFixed(2) }}
            </td>
            <td class="order-quantity" style="text-align: center">
              <span class="quantity-text">{{ order.itemCount }} 件</span>
            </td>
            <td class="order-status" style="text-align: center">
              <span :class="['status-tag', getStatusClass(order.status)]">
                {{ order.status }}
              </span>
            </td>
            <td class="order-time">{{ order.createTime }}</td>
            <td class="order-actions" style="text-align: center">
              <button
                class="btn btn-sm btn-primary"
                @click="handleViewOrder(order.id)"
              >
                查看
              </button>
              <button
                class="btn btn-sm btn-gray"
                @click="handlePrintOrder(order.id)"
              >
                打印
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div class="empty-state" v-if="orders.length === 0">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
            <line x1="8" y1="21" x2="16" y2="21"></line>
            <line x1="12" y1="17" x2="12" y2="21"></line>
            <path d="M12 9v4"></path>
            <path d="M12 5h.01"></path>
          </svg>
        </div>
        <h3>暂无订单数据</h3>
        <p>当前没有销售订单记录</p>
      </div>
    </div>

    <!-- 分页控件 -->
    <div class="pagination-container" v-if="orders.length > 0">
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';

// 状态管理
const orders = ref<any[]>([
  {
    id: 1,
    orderNumber: 'OD20250401001',
    customerName: '张三',
    customerPhone: '1381234',
    totalAmount: 238.50,
    itemCount: 3,
    status: '已完成',
    createTime: '2025-04-01 14:23',
  },
  {
    id: 2,
    orderNumber: 'OD20250401002',
    customerName: '李四',
    customerPhone: '1395678',
    totalAmount: 156.00,
    itemCount: 2,
    status: '已发货',
    createTime: '2025-04-01 13:45',
  },
  {
    id: 3,
    orderNumber: 'OD20250401003',
    customerName: '王五',
    customerPhone: '1379876',
    totalAmount: 89.90,
    itemCount: 1,
    status: '待付款',
    createTime: '2025-04-01 12:30',
  },
  {
    id: 4,
    orderNumber: 'OD20250401004',
    customerName: '赵六',
    customerPhone: '1365432',
    totalAmount: 328.00,
    itemCount: 4,
    status: '已付款',
    createTime: '2025-04-01 11:15',
  },
  {
    id: 5,
    orderNumber: 'OD20250401005',
    customerName: '孙七',
    customerPhone: '1358765',
    totalAmount: 199.50,
    itemCount: 2,
    status: '已取消',
    createTime: '2025-04-01 10:00',
  },
]);
const totalElements = ref(5);
const currentPage = ref(1);
const pageSize = ref(10);
const totalPages = computed(() => Math.ceil(totalElements.value / pageSize.value));

// 搜索表单
const searchForm = ref({
  keyword: '',
  status: '',
  startDate: '',
  endDate: '',
});

// 批量选择
const selectedOrders = ref<number[]>([]);
const selectAll = ref(false);

// 路由
const router = useRouter();

// 生命周期
onMounted(() => {
  fetchOrders();
});

// 方法
const fetchOrders = () => {
  // 这里应该调用API获取订单数据
  console.log('Fetching orders...');
};

const handleRefresh = () => {
  // 刷新数据
  fetchOrders();
};

const handleExport = () => {
  // 导出Excel
  console.log('Exporting orders...');
};

const handleSearch = () => {
  // 搜索订单
  console.log('Searching orders:', searchForm.value);
  fetchOrders();
};

const resetForm = () => {
  // 重置表单
  searchForm.value = {
    keyword: '',
    status: '',
    startDate: '',
    endDate: '',
  };
  fetchOrders();
};

const handleViewOrder = (orderId: number) => {
  // 查看订单详情
  console.log('Viewing order:', orderId);
};

const handlePrintOrder = (orderId: number) => {
  // 打印订单
  console.log('Printing order:', orderId);
};

const handleBatchShip = () => {
  // 批量发货
  console.log('Batch shipping orders:', selectedOrders.value);
};

const handleBatchPrint = () => {
  // 批量打印
  console.log('Batch printing orders:', selectedOrders.value);
};

const handleBatchDelete = () => {
  // 批量删除
  console.log('Batch deleting orders:', selectedOrders.value);
};

const handlePageChange = (page: number) => {
  // 页码变化
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchOrders();
  }
};

const handleSelectAll = () => {
  // 全选/取消全选
  if (selectAll.value) {
    selectedOrders.value = orders.value.map(order => order.id);
  } else {
    selectedOrders.value = [];
  }
};

const handleSelectChange = () => {
  // 选择变化
  selectAll.value = selectedOrders.value.length === orders.value.length;
};

const getStatusClass = (status: string) => {
  // 根据状态获取样式类
  switch (status) {
    case '待付款':
      return 'status-warning';
    case '已付款':
      return 'status-info';
    case '已发货':
      return 'status-success';
    case '已完成':
      return 'status-success';
    case '已取消':
      return 'status-danger';
    default:
      return '';
  }
};
</script>

<style scoped lang="scss">
.sales-orders-container {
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

  .order-table {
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

    .order-row:hover {
      background-color: #e6f4ff;
    }

    .order-number a {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }

    .customer-info {
      font-weight: 500;
    }

    .order-amount {
      font-weight: 600;
      color: #10b981;
    }

    .quantity-text {
      font-size: 12px;
      color: #909399;
    }

    .status-tag {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;

      &.status-warning {
        background-color: #fef3cd;
        color: #f59e0b;
      }

      &.status-info {
        background-color: #dbeafe;
        color: #3b82f6;
      }

      &.status-success {
        background-color: #d1fae5;
        color: #10b981;
      }

      &.status-danger {
        background-color: #fee2e2;
        color: #ef4444;
      }
    }

    .order-actions {
      display: flex;
      gap: 8px;
      justify-content: center;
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

.date-input {
  width: 140px;
}

.date-separator {
  margin: 0 4px;
  color: #909399;
}

/* 图标样式 */
.icon-refresh::before {
  content: "🔄";
  margin-right: 4px;
}

.icon-export::before {
  content: "📤";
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
