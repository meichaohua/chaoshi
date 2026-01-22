<template>
  <div class="return-records-container">
    <!-- 顶部操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1>退货记录</h1>
        <p>查看所有退货申请与处理结果</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-sm btn-gray" @click="handleRefresh">
          <i class="icon-refresh"></i> 刷新
        </button>
        <button class="btn btn-sm btn-primary" @click="handleAddReturn">
          <i class="icon-add-return"></i> 新增退货申请
        </button>
      </div>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="search-filter-bar">
      <div class="filter-item">
        <input
          type="text"
          v-model="searchForm.keyword"
          placeholder="请输入退货单号、客户姓名或订单号"
          class="form-input"
          style="width: 300px"
        />
      </div>
      <div class="filter-item">
        <select v-model="searchForm.status" class="form-select">
          <option value="">全部</option>
          <option value="待审核">待审核</option>
          <option value="已通过">已通过</option>
          <option value="已拒绝">已拒绝</option>
          <option value="已完成">已完成</option>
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

    <!-- 退货记录表格 -->
    <div class="table-container">
      <table class="return-table">
        <thead>
          <tr>
            <th>退货单号</th>
            <th>原订单号</th>
            <th>客户信息</th>
            <th>退货原因</th>
            <th>退款金额</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in returnRecords" :key="record.id" class="return-row">
            <td class="return-number">
              <a href="#" @click.prevent="handleViewReturn(record.id)">
                {{ record.returnNumber }}
              </a>
            </td>
            <td class="original-order">
              <a href="#" @click.prevent="handleViewOriginalOrder(record.originalOrderNumber)">
                {{ record.originalOrderNumber }}
              </a>
            </td>
            <td class="customer-info">
              {{ record.customerName }}（{{ record.customerPhone }}）
            </td>
            <td class="return-reason">
              <span class="reason-text">{{ record.returnReason }}</span>
            </td>
            <td class="refund-amount" style="text-align: right">
              ¥{{ record.refundAmount.toFixed(2) }}
            </td>
            <td class="return-status" style="text-align: center">
              <span :class="['status-tag', getStatusClass(record.status)]">
                {{ record.status }}
              </span>
            </td>
            <td class="create-time">{{ record.createTime }}</td>
            <td class="return-actions" style="text-align: center">
              <button
                class="btn btn-sm btn-primary"
                @click="handleViewReturn(record.id)"
              >
                查看
              </button>
              <button
                v-if="record.status === '待审核'"
                class="btn btn-sm btn-warning"
                @click="handleReview(record.id)"
              >
                审核
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div class="empty-state" v-if="returnRecords.length === 0">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2"></path>
          </svg>
        </div>
        <h3>暂无退货记录</h3>
        <p>当前没有退货申请记录</p>
      </div>
    </div>

    <!-- 分页控件 -->
    <div class="pagination-container" v-if="returnRecords.length > 0">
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

    <!-- 审核弹窗 -->
    <div v-if="showReviewDialog" class="dialog-overlay" @click="closeReviewDialog">
      <div class="dialog-content" @click.stop>
        <div class="dialog-header">
          <h3>审核退货申请</h3>
          <button class="btn-close" @click="closeReviewDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div class="review-info">
            <p><strong>退货原因：</strong>{{ currentReturn?.returnReason }}</p>
            <p><strong>退款金额：</strong>¥{{ currentReturn?.refundAmount.toFixed(2) }}</p>
            <p><strong>原订单：</strong>{{ currentReturn?.originalOrderNumber }}</p>
          </div>
          <div class="review-note">
            <label for="reviewNote">备注：</label>
            <textarea
              id="reviewNote"
              v-model="reviewForm.note"
              placeholder="请填写审核理由"
              class="form-textarea"
              rows="3"
            ></textarea>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-sm btn-danger" @click="handleReject">
            拒绝
          </button>
          <button class="btn btn-sm btn-success" @click="handleApprove">
            通过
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
const returnRecords = ref<any[]>([
  {
    id: 1,
    returnNumber: 'RT20250401001',
    originalOrderNumber: 'OD20250401001',
    customerName: '张三',
    customerPhone: '1381234',
    returnReason: '商品破损',
    refundAmount: 58.00,
    status: '已通过',
    createTime: '2025-04-01 15:30',
  },
  {
    id: 2,
    returnNumber: 'RT20250401002',
    originalOrderNumber: 'OD20250401002',
    customerName: '李四',
    customerPhone: '1395678',
    returnReason: '尺寸不合适',
    refundAmount: 156.00,
    status: '待审核',
    createTime: '2025-04-01 14:15',
  },
  {
    id: 3,
    returnNumber: 'RT20250401003',
    originalOrderNumber: 'OD20250401003',
    customerName: '王五',
    customerPhone: '1379876',
    returnReason: '不想要了',
    refundAmount: 89.90,
    status: '已拒绝',
    createTime: '2025-04-01 13:00',
  },
  {
    id: 4,
    returnNumber: 'RT20250401004',
    originalOrderNumber: 'OD20250401004',
    customerName: '赵六',
    customerPhone: '1365432',
    returnReason: '质量问题',
    refundAmount: 328.00,
    status: '已完成',
    createTime: '2025-04-01 11:45',
  },
]);
const totalElements = ref(4);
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

// 审核相关
const showReviewDialog = ref(false);
const currentReturn = ref<any>(null);
const reviewForm = ref({
  note: '',
});

// 路由
const router = useRouter();

// 生命周期
onMounted(() => {
  fetchReturnRecords();
});

// 方法
const fetchReturnRecords = () => {
  // 这里应该调用API获取退货记录数据
  console.log('Fetching return records...');
};

const handleRefresh = () => {
  // 刷新数据
  fetchReturnRecords();
};

const handleAddReturn = () => {
  // 新增退货申请
  console.log('Adding new return record...');
};

const handleSearch = () => {
  // 搜索退货记录
  console.log('Searching return records:', searchForm.value);
  fetchReturnRecords();
};

const resetForm = () => {
  // 重置表单
  searchForm.value = {
    keyword: '',
    status: '',
    startDate: '',
    endDate: '',
  };
  fetchReturnRecords();
};

const handleViewReturn = (returnId: number) => {
  // 查看退货详情
  console.log('Viewing return record:', returnId);
};

const handleViewOriginalOrder = (orderNumber: string) => {
  // 查看原订单
  console.log('Viewing original order:', orderNumber);
};

const handleReview = (returnId: number) => {
  // 打开审核弹窗
  currentReturn.value = returnRecords.value.find(r => r.id === returnId);
  reviewForm.value.note = '';
  showReviewDialog.value = true;
};

const handleApprove = () => {
  // 审核通过
  console.log('Approving return:', currentReturn.value.id);
  console.log('Review note:', reviewForm.value.note);
  showReviewDialog.value = false;
  // 这里应该调用API更新退货状态
};

const handleReject = () => {
  // 审核拒绝
  console.log('Rejecting return:', currentReturn.value.id);
  console.log('Review note:', reviewForm.value.note);
  showReviewDialog.value = false;
  // 这里应该调用API更新退货状态
};

const closeReviewDialog = () => {
  // 关闭审核弹窗
  showReviewDialog.value = false;
  currentReturn.value = null;
  reviewForm.value.note = '';
};

const handlePageChange = (page: number) => {
  // 页码变化
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchReturnRecords();
  }
};

const getStatusClass = (status: string) => {
  // 根据状态获取样式类
  switch (status) {
    case '待审核':
      return 'status-warning';
    case '已通过':
      return 'status-success';
    case '已拒绝':
      return 'status-danger';
    case '已完成':
      return 'status-info';
    default:
      return '';
  }
};
</script>

<style scoped lang="scss">
.return-records-container {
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

/* 表格样式 */
.table-container {
  margin-bottom: 20px;

  .return-table {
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

    .return-row:hover {
      background-color: #e6f4ff;
    }

    .return-number a,
    .original-order a {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }

    .customer-info {
      font-weight: 500;
    }

    .reason-text {
      display: -webkit-box;
      -webkit-line-clamp: 1;
      -webkit-box-orient: vertical;
      overflow: hidden;
      text-overflow: ellipsis;
      max-width: 200px;
    }

    .refund-amount {
      font-weight: 600;
      color: #ef4444;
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

      &.status-success {
        background-color: #d1fae5;
        color: #10b981;
      }

      &.status-danger {
        background-color: #fee2e2;
        color: #ef4444;
      }

      &.status-info {
        background-color: #dbeafe;
        color: #3b82f6;
      }
    }

    .return-actions {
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

    .review-info {
      margin-bottom: 16px;

      p {
        margin: 8px 0;
        font-size: 14px;
      }
    }

    .review-note {
      margin-top: 16px;

      label {
        display: block;
        margin-bottom: 8px;
        font-weight: 500;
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

  &.btn-warning {
    background-color: #f59e0b;
    border-color: #f59e0b;
    color: #ffffff;

    &:hover {
      background-color: #fbbf24;
      border-color: #fbbf24;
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

  &.btn-success {
    background-color: #10b981;
    border-color: #10b981;
    color: #ffffff;

    &:hover {
      background-color: #34d399;
      border-color: #34d399;
    }
  }
}

/* 表单控件样式 */
.form-input,
.form-select,
.form-textarea {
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

.form-textarea {
  resize: vertical;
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

.icon-add-return::before {
  content: "↩️";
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
