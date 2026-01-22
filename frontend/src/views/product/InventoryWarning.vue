<template>
  <div class="inventory-warning-container">
    <!-- 页面标题与操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1 class="page-title">库存预警</h1>
        <p class="page-subtitle">监控库存不足的商品，及时补货</p>
      </div>
    </div>

    <!-- 数据概览 -->
    <div class="overview-card">
      <div class="overview-item">
        <div class="overview-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path>
            <line x1="12" y1="13" x2="12" y2="17"></line>
            <line x1="12" y1="7" x2="12.01" y2="7"></line>
          </svg>
        </div>
        <div class="overview-value">{{ totalElements }}</div>
        <div class="overview-label">预警商品数</div>
      </div>
    </div>

    <!-- 库存预警表格 -->
    <div class="table-container">
      <!-- 有数据时显示表格 -->
      <template v-if="lowStockProducts.length > 0">
        <table class="inventory-table">
          <thead>
            <tr>
              <th>商品编号</th>
              <th>商品名称</th>
              <th>分类</th>
              <th>当前库存</th>
              <th>安全库存</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="product in lowStockProducts" :key="product.id">
              <td>{{ product.id }}</td>
              <td class="product-name">{{ product.name }}</td>
              <td class="category-path">{{ product.categoryPath }}</td>
              <td :class="['stock', { 'critical-stock': product.stockQuantity < 5 }]">
                {{ product.stockQuantity }} 件
                <span v-if="product.stockQuantity < 5" class="stock-warning">⚠️</span>
              </td>
              <td class="safe-stock">{{ product.safeStock }} 件</td>
              <td class="actions">
                <button class="btn btn-primary btn-sm" @click="handleRestock(product)">
                  <i class="icon-restock"></i> 补货提醒
                </button>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- 分页控件 -->
        <div class="pagination-container">
          <div class="pagination-info">
            共 {{ totalElements }} 条，每页 {{ pageSize }} 条
          </div>
          <div class="pagination-controls">
            <button 
              class="btn btn-sm btn-gray" 
              @click="changePage(1)" 
              :disabled="currentPage === 1"
            >
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="15 18 9 12 15 6"></polyline>
                <polyline points="9 18 3 12 9 6"></polyline>
              </svg>
              首页
            </button>
            <button 
              class="btn btn-sm btn-gray" 
              @click="changePage(currentPage - 1)" 
              :disabled="currentPage === 1"
            >
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="15 18 9 12 15 6"></polyline>
              </svg>
              上一页
            </button>
            <span class="page-info">
              {{ currentPage }} / {{ totalPages }}
            </span>
            <button 
              class="btn btn-sm btn-gray" 
              @click="changePage(currentPage + 1)" 
              :disabled="currentPage === totalPages"
            >
              下一页
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="9 18 15 12 9 6"></polyline>
              </svg>
            </button>
            <button 
              class="btn btn-sm btn-gray" 
              @click="changePage(totalPages)" 
              :disabled="currentPage === totalPages"
            >
              末页
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="9 18 15 12 9 6"></polyline>
                <polyline points="15 18 21 12 15 6"></polyline>
              </svg>
            </button>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path>
            <line x1="12" y1="13" x2="12" y2="17"></line>
            <line x1="12" y1="7" x2="12.01" y2="7"></line>
          </svg>
        </div>
        <h3 class="empty-title">暂无库存预警商品</h3>
        <p class="empty-desc">所有商品库存均在安全范围内，无需补货</p>
        <button class="btn btn-primary" @click="$router.push('/products/list')">
          <i class="icon-view"></i> 查看商品列表
        </button>
      </div>
    </div>

    <!-- 补货提醒弹窗 -->
    <div v-if="showRestockModal" class="modal-overlay" @click="closeRestockModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>补货提醒</h3>
          <button class="btn-close" @click="closeRestockModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="restock-info">
            <div class="restock-item">
              <label>商品名称：</label>
              <span>{{ restockProduct?.name }}</span>
            </div>
            <div class="restock-item">
              <label>当前库存：</label>
              <span class="current-stock">{{ restockProduct?.stockQuantity }} 件</span>
            </div>
            <div class="restock-item">
              <label>安全库存：</label>
              <span>{{ restockProduct?.safeStock }} 件</span>
            </div>
            <div class="restock-item">
              <label>建议补货量：</label>
              <span class="suggested-quantity">{{ calculateSuggestedQuantity() }} 件</span>
            </div>
          </div>
          <div class="restock-note">
            <h4>补货说明</h4>
            <p>该商品库存已低于安全库存，建议及时补货以避免断货风险。</p>
          </div>
          <div class="modal-footer">
            <button class="btn btn-gray" @click="closeRestockModal">
              取消
            </button>
            <button class="btn btn-primary" @click="confirmRestock">
              确认提醒
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';

// 响应式数据
const lowStockProducts = ref([]);
const totalElements = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
const showRestockModal = ref(false);
const restockProduct = ref(null);

// 计算属性
const totalPages = computed(() => {
  return Math.ceil(totalElements.value / pageSize.value);
});

// 方法
const fetchLowStockProducts = async () => {
  try {
    const response = await fetch(`http://localhost:8080/api/products/low-stock?page=${currentPage.value - 1}&size=${pageSize.value}`);
    const data = await response.json();
    lowStockProducts.value = data.content || [];
    totalElements.value = data.totalElements || 0;
  } catch (error) {
    console.error('Failed to fetch low stock products:', error);
  }
};

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchLowStockProducts();
  }
};

const handleRestock = (product) => {
  restockProduct.value = product;
  showRestockModal.value = true;
};

const closeRestockModal = () => {
  showRestockModal.value = false;
  restockProduct.value = null;
};

const calculateSuggestedQuantity = () => {
  if (restockProduct.value) {
    return Math.max(restockProduct.value.safeStock * 2 - restockProduct.value.stockQuantity, restockProduct.value.safeStock);
  }
  return 0;
};

const confirmRestock = () => {
  // 这里可以添加补货提醒的逻辑，比如发送通知或记录补货请求
  alert(`已为商品 ${restockProduct.value.name} 创建补货提醒`);
  closeRestockModal();
};

// 生命周期钩子
onMounted(() => {
  fetchLowStockProducts();
});
</script>

<style scoped>
.inventory-warning-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.header-info .page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.header-info .page-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* 概览卡片 */
.overview-card {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 30px;
  margin-bottom: 30px;
}

.overview-item {
  display: flex;
  align-items: center;
  gap: 20px;
}

.overview-icon {
  width: 60px;
  height: 60px;
  background-color: #ecf5ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
}

.overview-value {
  font-size: 36px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.overview-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.table-container {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  margin-bottom: 20px;
}

.inventory-table {
  width: 100%;
  border-collapse: collapse;
}

.inventory-table th,
.inventory-table td {
  padding: 16px;
  text-align: left;
  border-bottom: 1px solid #ebeef5;
}

.inventory-table th {
  background-color: #f8fafc;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.inventory-table tbody tr:hover {
  background-color: #e6f4ff;
}

.product-name {
  font-weight: 500;
  color: #303133;
}

.category-path {
  color: #909399;
  font-size: 14px;
}

.stock {
  font-weight: 500;
  color: #e6a23c;
}

.critical-stock {
  color: #f56c6c;
  font-weight: 600;
}

.stock-warning {
  margin-left: 4px;
}

.safe-stock {
  color: #909399;
}

.actions {
  display: flex;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pagination-info {
  font-size: 14px;
  color: #909399;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-info {
  font-size: 14px;
  color: #606266;
  min-width: 80px;
  text-align: center;
}

.empty-state {
  padding: 100px 40px;
  text-align: center;
  background-color: #f8fafc;
  border-radius: 12px;
  margin: 20px;
}

.empty-icon {
  color: #c0c4cc;
  margin-bottom: 24px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.empty-desc {
  font-size: 14px;
  color: #909399;
  margin: 0 0 32px 0;
  line-height: 1.5;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 500px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #909399;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-body {
  padding: 20px;
}

.restock-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 30px;
}

.restock-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.restock-item label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.restock-item span {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.current-stock {
  color: #f56c6c;
  font-weight: 600;
}

.suggested-quantity {
  color: #67c23a;
  font-weight: 600;
}

.restock-note {
  background-color: #f8fafc;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 30px;
}

.restock-note h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.restock-note p {
  margin: 0;
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background-color: #409eff;
  color: #fff;
}

.btn-primary:hover {
  background-color: #66b1ff;
}

.btn-gray {
  background-color: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.btn-gray:hover {
  background-color: #e4e7ed;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 图标样式 */
.icon-restock::before {
  content: '📦';
  font-size: 12px;
}

.icon-view::before {
  content: '👁️';
  font-size: 12px;
}
</style>