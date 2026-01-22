<template>
  <div class="category-management-container">
    <!-- 页面标题与操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1 class="page-title">分类管理</h1>
        <p class="page-subtitle">管理商品分类，支持多级分类</p>
      </div>
    </div>

    <!-- 分类管理主体内容 -->
    <div class="category-content">
      <!-- 左侧分类树形结构 -->
      <div class="category-tree-container">
        <div class="tree-header">
          <h3>分类列表</h3>
          <button class="btn btn-sm btn-primary" @click="handleAddCategory">
            <i class="icon-plus"></i> 新增
          </button>
        </div>
        <div class="category-tree">
          <ul class="tree-root">
            <li 
              v-for="category in categoryTree" 
              :key="category.id"
              class="tree-node"
            >
              <div 
                class="node-content"
                :class="{ active: selectedCategory?.id === category.id }"
                @click="selectCategory(category)"
              >
                <div class="node-info">
                  <span class="node-name">{{ category.name }}</span>
                  <span v-if="category.children && category.children.length > 0" class="node-count">
                    ({{ category.children.length }})
                  </span>
                </div>
                <div class="node-actions">
                  <button 
                    class="btn-expand"
                    @click.stop="toggleExpand(category)"
                    v-if="category.children && category.children.length > 0"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" :class="{ rotated: category.expanded }">
                      <polyline points="6 9 12 15 18 9"></polyline>
                    </svg>
                  </button>
                </div>
              </div>
              <!-- 子分类 -->
              <ul 
                v-if="category.children && category.children.length > 0"
                :class="{ expanded: category.expanded }"
                class="tree-children"
              >
                <li 
                  v-for="subCategory in category.children" 
                  :key="subCategory.id"
                  class="tree-node child-node"
                >
                  <div 
                    class="node-content"
                    :class="{ active: selectedCategory?.id === subCategory.id }"
                    @click="selectCategory(subCategory)"
                  >
                    <span class="node-name">{{ subCategory.name }}</span>
                  </div>
                </li>
              </ul>
            </li>
          </ul>
          
          <!-- 空状态 -->
          <div v-if="categoryTree.length === 0" class="empty-tree">
            <div class="empty-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path>
                <polyline points="16 10 19 13 16 16"></polyline>
                <line x1="19" y1="13" x2="9" y2="13"></line>
              </svg>
            </div>
            <p class="empty-title">暂无分类数据</p>
            <p class="empty-desc">创建分类结构以更好地组织商品</p>
            <button class="btn btn-primary" @click="handleAddCategory">
              新增根分类
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧操作区 -->
      <div class="category-detail-container">
        <div v-if="selectedCategory" class="detail-content">
          <div class="detail-header">
            <h3>分类详情</h3>
            <div class="detail-actions">
              <button class="btn btn-sm btn-primary" @click="handleAddSubCategory">
                <i class="icon-plus"></i> 新增子分类
              </button>
              <button class="btn btn-sm btn-blue" @click="handleEditCategory">
                <i class="icon-edit"></i> 编辑
              </button>
              <button class="btn btn-sm btn-red" @click="handleDeleteCategory">
                <i class="icon-delete"></i> 删除
              </button>
            </div>
          </div>
          
          <div class="category-info">
            <div class="info-card">
              <div class="info-item">
                <label>分类名称</label>
                <span class="info-value">{{ selectedCategory.name }}</span>
              </div>
              <div class="info-item">
                <label>上级分类</label>
                <span class="info-value">{{ selectedCategory.parentName || '无' }}</span>
              </div>
              <div class="info-item">
                <label>描述</label>
                <span class="info-value">{{ selectedCategory.description || '无' }}</span>
              </div>
              <div class="info-item">
                <label>创建时间</label>
                <span class="info-value">{{ formatDate(selectedCategory.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="no-selection">
          <div class="no-selection-content">
            <div class="no-selection-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path>
                <polyline points="16 10 19 13 16 16"></polyline>
                <line x1="19" y1="13" x2="9" y2="13"></line>
              </svg>
            </div>
            <h3 class="no-selection-title">请选择一个分类</h3>
            <p class="no-selection-desc">从左侧列表中选择一个分类以查看详情或进行操作</p>
            <button class="btn btn-primary" @click="handleAddCategory">
              <i class="icon-plus"></i> 新增根分类
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑分类弹窗 -->
    <div v-if="showCategoryModal" class="modal-overlay" @click="closeCategoryModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ isEditingCategory ? '编辑分类' : '新增分类' }}</h3>
          <button class="btn-close" @click="closeCategoryModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveCategory">
            <div class="form-group">
              <label>分类名称 <span class="required">*</span></label>
              <input 
                type="text" 
                v-model="categoryForm.name" 
                required 
                class="form-input"
                placeholder="请输入分类名称"
              />
            </div>
            <div class="form-group">
              <label>上级分类</label>
              <select v-model="categoryForm.parentId" class="form-select">
                <option value="">无（根分类）</option>
                <option 
                  v-for="category in allCategories" 
                  :key="category.id"
                  :value="category.id"
                  :disabled="isEditingCategory && category.id === categoryForm.id"
                >
                  {{ category.name }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea 
                v-model="categoryForm.description" 
                rows="3" 
                class="form-textarea"
                placeholder="请输入分类描述（可选）"
              ></textarea>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-gray" @click="closeCategoryModal">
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
const categoryTree = ref([]);
const allCategories = ref([]);
const selectedCategory = ref(null);
const showCategoryModal = ref(false);
const isEditingCategory = ref(false);
const categoryForm = ref({
  id: null,
  name: '',
  parentId: null,
  description: ''
});

// 方法
const fetchCategories = async () => {
  try {
    const response = await fetch('http://localhost:8080/api/categories');
    const data = await response.json();
    allCategories.value = data.content || [];
    buildCategoryTree();
  } catch (error) {
    console.error('Failed to fetch categories:', error);
  }
};

const buildCategoryTree = () => {
  // 构建分类树结构
  const categoriesMap = {};
  const roots = [];
  
  // 先将所有分类放入映射
  allCategories.value.forEach(category => {
    categoriesMap[category.id] = {
      ...category,
      children: [],
      expanded: false
    };
  });
  
  // 构建树形结构
  allCategories.value.forEach(category => {
    if (category.parentId === null) {
      roots.push(categoriesMap[category.id]);
    } else if (categoriesMap[category.parentId]) {
      categoriesMap[category.parentId].children.push(categoriesMap[category.id]);
    }
  });
  
  categoryTree.value = roots;
};

const selectCategory = (category) => {
  selectedCategory.value = category;
};

const toggleExpand = (category) => {
  category.expanded = !category.expanded;
};

const handleAddCategory = () => {
  isEditingCategory.value = false;
  categoryForm.value = {
    id: null,
    name: '',
    parentId: null,
    description: ''
  };
  showCategoryModal.value = true;
};

const handleAddSubCategory = () => {
  isEditingCategory.value = false;
  categoryForm.value = {
    id: null,
    name: '',
    parentId: selectedCategory.value.id,
    description: ''
  };
  showCategoryModal.value = true;
};

const handleEditCategory = () => {
  if (selectedCategory.value) {
    isEditingCategory.value = true;
    categoryForm.value = {
      id: selectedCategory.value.id,
      name: selectedCategory.value.name,
      parentId: selectedCategory.value.parentId,
      description: selectedCategory.value.description
    };
    showCategoryModal.value = true;
  }
};

const handleDeleteCategory = () => {
  if (selectedCategory.value) {
    if (confirm('确定要删除这个分类吗？删除后相关的子分类也会被影响。')) {
      deleteCategory(selectedCategory.value.id);
    }
  }
};

const deleteCategory = async (categoryId) => {
  try {
    const response = await fetch(`http://localhost:8080/api/categories/${categoryId}`, {
      method: 'DELETE'
    });
    
    if (response.ok) {
      selectedCategory.value = null;
      fetchCategories();
    } else {
      throw new Error('Failed to delete category');
    }
  } catch (error) {
    console.error('Failed to delete category:', error);
    alert('删除失败：' + error.message);
  }
};

const closeCategoryModal = () => {
  showCategoryModal.value = false;
};

const saveCategory = async () => {
  try {
    let url = 'http://localhost:8080/api/categories';
    let method = 'POST';
    
    if (isEditingCategory.value) {
      url += `/${categoryForm.value.id}`;
      method = 'PUT';
    }
    
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(categoryForm.value)
    });
    
    if (response.ok) {
      showCategoryModal.value = false;
      selectedCategory.value = null;
      fetchCategories();
    } else {
      throw new Error('Failed to save category');
    }
  } catch (error) {
    console.error('Failed to save category:', error);
  }
};

const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString('zh-CN');
};

// 生命周期钩子
onMounted(() => {
  fetchCategories();
});
</script>

<style scoped>
.category-management-container {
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

.category-content {
  display: flex;
  gap: 20px;
  min-height: 600px;
}

/* 左侧分类树形结构 */
.category-tree-container {
  flex: 1;
  min-width: 280px;
  max-width: 320px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.tree-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  background-color: #f8fafc;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tree-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.category-tree {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

.tree-root {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tree-node {
  position: relative;
  margin-bottom: 4px;
}

.node-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  border: 2px solid transparent;
}

.node-content:hover {
  background-color: #ecf5ff;
  border-color: #d9ecff;
}

.node-content.active {
  background-color: #ecf5ff;
  border-color: #409eff;
  color: #409eff;
}

.node-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.node-name {
  font-size: 14px;
  font-weight: 500;
  flex: 1;
}

.node-count {
  font-size: 12px;
  color: #909399;
  background-color: #f5f7fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.node-actions {
  display: flex;
  gap: 8px;
}

.btn-expand {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.3s;
}

.btn-expand:hover {
  background-color: rgba(64, 158, 255, 0.1);
}

.btn-expand svg {
  transition: transform 0.3s;
}

.btn-expand svg.rotated {
  transform: rotate(90deg);
}

.tree-children {
  list-style: none;
  padding: 0;
  margin: 4px 0 4px 20px;
  max-height: 0;
  overflow: hidden;
  transition: max-height 0.3s ease-in-out;
}

.tree-children.expanded {
  max-height: 500px;
}

.child-node .node-content {
  padding-left: 12px;
  font-size: 13px;
}

.empty-tree {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  color: #c0c4cc;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 14px;
  color: #909399;
  margin: 0 0 24px 0;
}

/* 右侧操作区 */
.category-detail-container {
  flex: 2;
  min-width: 400px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.detail-content {
  padding: 24px;
  flex: 1;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.detail-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.detail-actions {
  display: flex;
  gap: 8px;
}

.category-info {
  flex: 1;
}

.info-card {
  background-color: #f8fafc;
  border-radius: 12px;
  padding: 24px;
}

.info-item {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.info-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.info-item label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
}

.info-value {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
}

.no-selection {
  display: flex;
  justify-content: center;
  align-items: center;
  flex: 1;
  padding: 60px 20px;
}

.no-selection-content {
  text-align: center;
  max-width: 400px;
}

.no-selection-icon {
  color: #c0c4cc;
  margin-bottom: 24px;
}

.no-selection-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.no-selection-desc {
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
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 500px;
  animation: modalFadeIn 0.3s ease;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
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
  border-radius: 4px;
  transition: all 0.3s;
}

.btn-close:hover {
  background-color: #f5f7fa;
  color: #606266;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.required {
  color: #f56c6c;
}

.form-input, .form-select, .form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
}

.btn-primary {
  background-color: #409eff;
  color: #fff;
}

.btn-primary:hover {
  background-color: #66b1ff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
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
  border: 1px solid #d9ecff;
}

.btn-blue:hover {
  background-color: #d9ecff;
}

.btn-red {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fde2e2;
}

.btn-red:hover {
  background-color: #fde2e2;
}

/* 图标样式 */
.icon-plus::before {
  content: '+';
  font-size: 14px;
  font-weight: bold;
}

.icon-edit::before {
  content: '✏️';
  font-size: 12px;
}

.icon-delete::before {
  content: '🗑️';
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .category-content {
    flex-direction: column;
  }
  
  .category-tree-container {
    max-width: 100%;
    margin-bottom: 20px;
  }
  
  .category-detail-container {
    min-width: 100%;
  }
}

@media (max-width: 768px) {
  .category-management-container {
    padding: 16px;
  }
  
  .category-tree {
    padding: 16px;
  }
  
  .detail-content {
    padding: 20px;
  }
  
  .info-card {
    padding: 20px;
  }
}
</style>