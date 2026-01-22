<template>
  <div class="product-list-container">
    <!-- 页面标题与操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1 class="page-title">商品管理</h1>
        <p class="page-subtitle">管理所有在售商品，实时更新库存</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-primary" @click="handleAddProduct">
          <i class="icon-plus"></i> 新增商品
        </button>
        <button class="btn btn-gray" @click="fetchProducts">
          <i class="icon-refresh"></i>
        </button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 搜索与筛选栏 -->
      <div class="search-filter-bar">
        <div class="filter-item">
          <div class="search-box">
            <input
              type="text"
              placeholder="请输入商品名称、条码或分类"
              v-model="searchKeyword"
              class="search-input"
            />
            <i class="icon-search"></i>
          </div>
        </div>
        
        <div class="filter-item">
          <label>分类</label>
          <select v-model="filterCategory" class="filter-select">
            <option value="">全部</option>
            <option value="日用品">日用品</option>
            <option value="食品">食品</option>
            <option value="饮料">饮料</option>
            <option value="生鲜">生鲜</option>
            <option value="家电">家电</option>
          </select>
        </div>
        
        <div class="filter-item">
          <label>状态</label>
          <select v-model="filterStatus" class="filter-select">
            <option value="">全部</option>
            <option value="上架">上架</option>
            <option value="下架">下架</option>
            <option value="停售">停售</option>
          </select>
        </div>
        
        <div class="filter-item">
          <label>创建时间</label>
          <div class="date-range">
            <input type="date" v-model="filterDateStart" class="date-input" />
            <span class="date-separator">至</span>
            <input type="date" v-model="filterDateEnd" class="date-input" />
          </div>
        </div>
        
        <div class="filter-item">
          <button class="btn btn-primary" @click="applyFilters">
            筛选
          </button>
          <button class="btn btn-gray" @click="resetFilters">
            重置
          </button>
        </div>
      </div>

      <!-- 商品列表表格 -->
      <div class="table-container">
        <table class="product-table">
          <thead>
            <tr>
              <th>商品编号</th>
              <th>商品名称</th>
              <th>分类</th>
              <th>售价</th>
              <th>库存</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="product in products" :key="product.id">
              <td>{{ product.id }}</td>
              <td class="product-name">{{ product.name }}</td>
              <td class="category-path">{{ product.categoryPath }}</td>
              <td class="price">¥{{ product.price.toFixed(2) }}</td>
              <td :class="['stock', { 'low-stock': product.stockQuantity < 10 }]">
                {{ product.stockQuantity }} 件
                <span v-if="product.stockQuantity < 10" class="stock-warning">⚠️</span>
              </td>
              <td>
                <span :class="['status-tag', product.status]">
                  {{ product.status }}
                </span>
              </td>
              <td class="actions">
                <button class="btn btn-sm btn-blue" @click="handleEditProduct(product)">
                  编辑
                </button>
                <button class="btn btn-sm btn-red" @click="handleDeleteProduct(product.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <!-- 空状态 -->
        <div v-if="products.length === 0" class="empty-state">
          <p>暂无商品数据</p>
        </div>
      </div>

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
            首页
          </button>
          <button 
            class="btn btn-sm btn-gray" 
            @click="changePage(currentPage - 1)" 
            :disabled="currentPage === 1"
          >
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
          </button>
          <button 
            class="btn btn-sm btn-gray" 
            @click="changePage(totalPages)" 
            :disabled="currentPage === totalPages"
          >
            末页
          </button>
        </div>
      </div>
    </div>

    <!-- 右侧边栏 -->
    <div class="sidebar">
      <!-- 商品统计 -->
      <div class="sidebar-card product-stats">
        <div class="sidebar-header">
          <h3 class="sidebar-title">商品统计</h3>
        </div>
        <div class="sidebar-content">
          <div class="stat-item">
            <div class="stat-label">商品总数</div>
            <div class="stat-value">{{ totalProducts }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">上架商品</div>
            <div class="stat-value online">{{ onlineProductsCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">低库存商品</div>
            <div class="stat-value warning">{{ lowStockProductsCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">分类数量</div>
            <div class="stat-value">{{ categoryCount }}</div>
          </div>
        </div>
      </div>

      <!-- 分类分布 -->
      <div class="sidebar-card category-distribution">
        <div class="sidebar-header">
          <h3 class="sidebar-title">分类分布</h3>
        </div>
        <div class="sidebar-content">
          <div class="distribution-list">
            <div v-for="(category, index) in categoryDistribution" :key="index" class="distribution-item">
              <div class="distribution-info">
                <div class="distribution-name">{{ category.name }}</div>
                <div class="distribution-count">{{ category.count }} 件商品</div>
              </div>
              <div class="distribution-bar">
                <div class="distribution-fill" :style="{ width: category.percentage + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 库存预警 -->
      <div class="sidebar-card stock-warning">
        <div class="sidebar-header">
          <h3 class="sidebar-title">库存预警</h3>
          <span class="warning-badge">{{ lowStockProducts.length }}</span>
        </div>
        <div class="sidebar-content">
          <div class="warning-list">
            <div v-for="(product, index) in lowStockProducts" :key="index" class="warning-item">
              <div class="warning-info">
                <div class="warning-name">{{ product.name }}</div>
                <div class="warning-stock">库存: {{ product.stockQuantity }} 件</div>
              </div>
              <button class="btn btn-sm btn-blue restock-btn">补货</button>
            </div>
          </div>
          <button v-if="lowStockProducts.length > 3" class="view-all-btn">查看全部</button>
        </div>
      </div>
    </div>

    <!-- 新增/编辑商品弹窗 -->
    <div v-if="showProductModal" class="modal-overlay" @click="closeProductModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ isEditing ? '编辑商品' : '新增商品' }}</h3>
          <button class="btn-close" @click="closeProductModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveProduct">
            <div class="form-group">
              <label>商品名称</label>
              <input 
                type="text" 
                v-model="formData.name" 
                required 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>条码</label>
              <input 
                type="text" 
                v-model="formData.barcode" 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>分类</label>
              <select v-model="formData.categoryId" class="form-select">
                <option value="">请选择分类</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label>售价</label>
              <input 
                type="number" 
                v-model="formData.price" 
                required 
                step="0.01" 
                min="0" 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>库存</label>
              <input 
                type="number" 
                v-model="formData.stockQuantity" 
                required 
                min="0" 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>安全库存</label>
              <input 
                type="number" 
                v-model="formData.safeStock" 
                required 
                min="0" 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>品牌</label>
              <input 
                type="text" 
                v-model="formData.brand" 
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="formData.status" class="form-select">
                <option value="上架">上架</option>
                <option value="下架">下架</option>
                <option value="停售">停售</option>
              </select>
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea 
                v-model="formData.description" 
                rows="3" 
                class="form-textarea"
              ></textarea>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-gray" @click="closeProductModal">
                取消
              </button>
              <button type="submit" class="btn btn-primary">
                保存
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';

// 响应式数据
const products = ref([]);
const categories = ref([]);
const totalElements = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
const searchKeyword = ref('');
const filterCategory = ref('');
const filterStatus = ref('');
const filterDateStart = ref('');
const filterDateEnd = ref('');
const showProductModal = ref(false);
const isEditing = ref(false);
const formData = ref({
  id: null,
  name: '',
  barcode: '',
  categoryId: null,
  price: 0,
  stockQuantity: 0,
  safeStock: 10,
  brand: '',
  status: '上架',
  description: ''
});

// 计算属性
const totalPages = computed(() => {
  return Math.ceil(totalElements.value / pageSize.value);
});

// 计算属性 - 商品统计
const totalProducts = computed(() => products.value.length);
const onlineProductsCount = computed(() => 
  products.value.filter(product => product.status === '上架').length
);
const lowStockProductsCount = computed(() => 
  products.value.filter(product => product.stockQuantity < product.safeStock).length
);
const categoryCount = computed(() => categories.value.length);

// 计算属性 - 分类分布
const categoryDistribution = computed(() => {
  const distribution = [];
  const total = products.value.length;
  
  if (total > 0) {
    // 统计每个分类的商品数量
    const categoryCounts = {};
    
    products.value.forEach(product => {
      // 从categoryPath中提取分类名称
      const categoryName = product.categoryPath?.split(' > ')[0] || '未分类';
      categoryCounts[categoryName] = (categoryCounts[categoryName] || 0) + 1;
    });
    
    // 转换为数组并计算百分比
    Object.entries(categoryCounts).forEach(([name, count]) => {
      distribution.push({
        name,
        count,
        percentage: Math.round((count / total) * 100)
      });
    });
    
    // 按数量排序并限制前5个
    distribution.sort((a, b) => b.count - a.count);
  }
  
  return distribution.slice(0, 5);
});

// 计算属性 - 低库存商品
const lowStockProducts = computed(() => 
  products.value
    .filter(product => product.stockQuantity < product.safeStock)
    .sort((a, b) => a.stockQuantity - b.stockQuantity)
    .slice(0, 3)
);

// 方法
const fetchProducts = async () => {
  try {
    const response = await fetch(`http://localhost:8080/api/products?page=${currentPage.value - 1}&size=${pageSize.value}`);
    const data = await response.json();
    products.value = data.content || [];
    totalElements.value = data.totalElements || 0;
  } catch (error) {
    console.error('Failed to fetch products:', error);
  }
};

const fetchCategories = async () => {
  try {
    const response = await fetch('http://localhost:8080/api/categories');
    const data = await response.json();
    categories.value = data.content || [];
  } catch (error) {
    console.error('Failed to fetch categories:', error);
  }
};

const applyFilters = () => {
  // 应用筛选条件，这里可以根据需要修改API调用
  fetchProducts();
};

const resetFilters = () => {
  searchKeyword.value = '';
  filterCategory.value = '';
  filterStatus.value = '';
  filterDateStart.value = '';
  filterDateEnd.value = '';
  fetchProducts();
};

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    fetchProducts();
  }
};

const handleAddProduct = () => {
  isEditing.value = false;
  formData.value = {
    id: null,
    name: '',
    barcode: '',
    categoryId: null,
    price: 0,
    stockQuantity: 0,
    safeStock: 10,
    brand: '',
    status: '上架',
    description: ''
  };
  showProductModal.value = true;
};

const handleEditProduct = (product) => {
  isEditing.value = true;
  formData.value = {
    id: product.id,
    name: product.name,
    barcode: product.barcode,
    categoryId: product.categoryId,
    price: product.price,
    stockQuantity: product.stockQuantity,
    safeStock: product.safeStock,
    brand: product.brand,
    status: product.status,
    description: product.description
  };
  showProductModal.value = true;
};

const closeProductModal = () => {
  showProductModal.value = false;
};

const saveProduct = async () => {
  try {
    let url = 'http://localhost:8080/api/products';
    let method = 'POST';
    
    if (isEditing.value) {
      url += `/${formData.value.id}`;
      method = 'PUT';
    }
    
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(formData.value)
    });
    
    if (response.ok) {
      showProductModal.value = false;
      fetchProducts();
    } else {
      throw new Error('Failed to save product');
    }
  } catch (error) {
    console.error('Failed to save product:', error);
  }
};

const handleDeleteProduct = async (productId) => {
  if (confirm('确定要删除这个商品吗？')) {
    try {
      const response = await fetch(`http://localhost:8080/api/products/${productId}`, {
        method: 'DELETE'
      });
      
      if (response.ok) {
        fetchProducts();
      } else {
        throw new Error('Failed to delete product');
      }
    } catch (error) {
      console.error('Failed to delete product:', error);
    }
  }
};

// 生命周期钩子
onMounted(() => {
  fetchProducts();
  fetchCategories();
});
</script>

<style scoped>
.product-list-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
}

/* 主要内容区域 */
.main-content {
  grid-column: 1;
}

/* 侧边栏 */
.sidebar {
  grid-column: 2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sidebar-card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 16px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.sidebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.warning-badge {
  background-color: #f56c6c;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.sidebar-content {
  font-size: 13px;
}

/* 统计项 */
.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  color: #606266;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.stat-value.online {
  color: #67c23a;
}

.stat-value.warning {
  color: #e6a23c;
}

/* 分类分布 */
.distribution-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.distribution-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.distribution-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.distribution-name {
  font-weight: 500;
  color: #303133;
}

.distribution-count {
  font-size: 12px;
  color: #909399;
}

.distribution-bar {
  height: 6px;
  background-color: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
}

.distribution-fill {
  height: 100%;
  background-color: #409eff;
  border-radius: 3px;
  transition: width 0.3s ease;
}

/* 库存预警 */
.warning-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.warning-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px;
  background-color: #fef0f0;
  border-radius: 4px;
  border-left: 3px solid #f56c6c;
}

.warning-info {
  flex: 1;
}

.warning-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.warning-stock {
  font-size: 12px;
  color: #f56c6c;
}

.restock-btn {
  padding: 4px 12px;
  font-size: 12px;
}

.view-all-btn {
  width: 100%;
  margin-top: 12px;
  padding: 8px;
  background-color: transparent;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #606266;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.view-all-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
  grid-column: 1 / -1;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .product-list-container {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    grid-column: 1;
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .sidebar-card {
    flex: 1 1 calc(33.333% - 13.333px);
    min-width: 250px;
  }
}

@media (max-width: 768px) {
  .sidebar-card {
    flex: 1 1 100%;
  }
  
  .product-list-container {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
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

.header-actions {
  display: flex;
  gap: 10px;
}

.search-filter-bar {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-item label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.search-box {
  position: relative;
  width: 300px;
}

.search-input {
  width: 100%;
  padding: 10px 15px 10px 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
}

.search-box i {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #909399;
}

.filter-select, .form-select {
  padding: 10px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  min-width: 120px;
}

.date-range {
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-input {
  padding: 10px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
}

.date-separator {
  color: #909399;
}

.table-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
  margin-bottom: 20px;
}

.product-table {
  width: 100%;
  border-collapse: collapse;
}

.product-table th,
.product-table td {
  padding: 16px;
  text-align: left;
  border-bottom: 1px solid #ebeef5;
}

.product-table th {
  background-color: #f8fafc;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.product-table tbody tr:hover {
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

.price {
  text-align: right;
  color: #67c23a;
  font-weight: 500;
}

.stock {
  font-weight: 500;
}

.stock.low-stock {
  color: #e6a23c;
}

.stock-warning {
  margin-left: 4px;
}

.status-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.上架 {
  background-color: #f0f9eb;
  color: #67c23a;
}

.status-tag.下架 {
  background-color: #f5f7fa;
  color: #909399;
}

.status-tag.停售 {
  background-color: #fef0f0;
  color: #f56c6c;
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
  padding: 60px 20px;
  text-align: center;
  color: #909399;
}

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
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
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

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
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

.btn-blue {
  background-color: #ecf5ff;
  color: #409eff;
}

.btn-blue:hover {
  background-color: #d9ecff;
}

.btn-red {
  background-color: #fef0f0;
  color: #f56c6c;
}

.btn-red:hover {
  background-color: #fde2e2;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
}

/* 图标样式 */
.icon-plus::before {
  content: '+';
  margin-right: 4px;
}

.icon-refresh::before {
  content: '🔄';
}

.icon-search::before {
  content: '🔍';
}
</style>