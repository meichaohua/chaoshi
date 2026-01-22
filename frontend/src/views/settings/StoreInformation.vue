<template>
  <div class="store-information-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1>门店信息</h1>
        <p>管理门店基本信息，支持多门店配置</p>
      </div>
      <div class="header-actions">
        <button v-if="!isEditing" class="btn btn-primary" @click="startEditing">
          编辑
        </button>
        <button class="btn btn-secondary" @click="refreshData">
          刷新
        </button>
      </div>
    </div>

    <!-- 门店切换 -->
    <div class="store-switcher">
      <label>选择门店：</label>
      <select v-model="selectedStore" class="form-select">
        <option value="1">华联超市·中山路店</option>
        <option value="2">华联超市·解放路店</option>
        <option value="3">华联超市·人民路店</option>
      </select>
    </div>

    <!-- 表单主体 -->
    <div class="form-container">
      <!-- 基本信息 -->
      <div class="form-card">
        <div class="card-header">
          <h3>基本信息</h3>
        </div>
        <div class="card-body">
          <div class="form-row">
            <div class="form-group">
              <label for="storeName">门店名称</label>
              <input 
                type="text" 
                id="storeName" 
                v-model="formData.storeName" 
                class="form-control" 
                :disabled="!isEditing"
              >
            </div>
            <div class="form-group">
              <label for="contactPhone">联系电话</label>
              <input 
                type="text" 
                id="contactPhone" 
                v-model="formData.contactPhone" 
                class="form-control" 
                :disabled="!isEditing"
              >
            </div>
          </div>
          <div class="form-row">
            <div class="form-group full-width">
              <label for="storeAddress">门店地址</label>
              <textarea 
                id="storeAddress" 
                v-model="formData.storeAddress" 
                class="form-control" 
                rows="3" 
                :disabled="!isEditing"
              ></textarea>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label for="businessHours">营业时间</label>
              <input 
                type="text" 
                id="businessHours" 
                v-model="formData.businessHours" 
                class="form-control" 
                :disabled="!isEditing"
                placeholder="09:00 - 22:00"
              >
            </div>
          </div>
        </div>
      </div>

      <!-- 联系人信息 -->
      <div class="form-card">
        <div class="card-header">
          <h3>联系人信息</h3>
        </div>
        <div class="card-body">
          <div class="form-row">
            <div class="form-group">
              <label for="managerName">负责人姓名</label>
              <input 
                type="text" 
                id="managerName" 
                v-model="formData.managerName" 
                class="form-control" 
                :disabled="!isEditing"
              >
            </div>
            <div class="form-group">
              <label for="managerPhone">负责人电话</label>
              <input 
                type="text" 
                id="managerPhone" 
                v-model="formData.managerPhone" 
                class="form-control" 
                :disabled="!isEditing"
              >
            </div>
            <div class="form-group">
              <label for="managerEmail">邮箱</label>
              <input 
                type="email" 
                id="managerEmail" 
                v-model="formData.managerEmail" 
                class="form-control" 
                :disabled="!isEditing"
              >
            </div>
          </div>
        </div>
      </div>

      <!-- 门店标识 -->
      <div class="form-card">
        <div class="card-header">
          <h3>门店标识</h3>
        </div>
        <div class="card-body">
          <div class="form-row">
            <div class="form-group">
              <label>门店Logo</label>
              <div class="logo-uploader">
                <div class="upload-area" :class="{ 'dragover': isDragover }" 
                     @dragover.prevent="isDragover = true"
                     @dragleave.prevent="isDragover = false"
                     @drop.prevent="handleLogoDrop"
                     @click="triggerLogoUpload">
                  <input type="file" ref="logoFileInput" class="file-input" 
                         accept="image/*" @change="handleLogoUpload" 
                         v-show="isEditing">
                  <div v-if="formData.storeLogo" class="logo-preview">
                    <img :src="formData.storeLogo" alt="门店Logo">
                    <button v-if="isEditing" class="remove-logo" @click.stop="removeLogo">
                      ×
                    </button>
                  </div>
                  <div v-else class="upload-placeholder">
                    <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                      <circle cx="8.5" cy="8.5" r="1.5"></circle>
                      <polyline points="21 15 16 10 5 21"></polyline>
                    </svg>
                    <p>{{ isEditing ? '点击或拖拽上传Logo' : '门店Logo' }}</p>
                    <p class="hint">建议尺寸：120×120px</p>
                  </div>
                </div>
              </div>
            </div>
            <div class="form-group full-width">
              <label for="storeDescription">门店简介</label>
              <textarea 
                id="storeDescription" 
                v-model="formData.storeDescription" 
                class="form-control" 
                rows="4" 
                :disabled="!isEditing"
              ></textarea>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="form-actions" v-if="isEditing">
      <button class="btn btn-primary" @click="saveChanges">
        保存
      </button>
      <button class="btn btn-secondary" @click="cancelEditing">
        取消
      </button>
    </div>

    <!-- 预览模式 -->
    <div class="preview-section">
      <div class="preview-header">
        <h3>预览效果</h3>
        <p>查看当前门店在首页的展示效果</p>
      </div>
      <div class="preview-card">
        <div class="preview-store-info">
          <div v-if="formData.storeLogo" class="preview-logo">
            <img :src="formData.storeLogo" alt="门店Logo">
          </div>
          <div class="preview-details">
            <h4>{{ formData.storeName }}</h4>
            <p>{{ formData.storeAddress }}</p>
            <p>营业时间：{{ formData.businessHours }}</p>
            <p>联系电话：{{ formData.contactPhone }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';

// 响应式数据
const isEditing = ref(false);
const isDragover = ref(false);
const selectedStore = ref('1');
const logoFileInput = ref<HTMLInputElement>();

// 表单数据
const formData = reactive({
  storeName: '华联超市·中山路店',
  storeAddress: '北京市朝阳区中山路123号',
  contactPhone: '13800138000',
  businessHours: '09:00 - 22:00',
  managerName: '李经理',
  managerPhone: '13900139000',
  managerEmail: 'manager@huilian.com',
  storeLogo: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=supermarket%20store%20logo%2C%20simple%2C%20clean%2C%20blue%20color%2C%20professional&image_size=square',
  storeDescription: '华联超市成立于2000年，是一家综合性连锁超市，提供食品、日用品、生鲜等多种商品。中山路店是我们的旗舰店，拥有2000平方米的营业面积，为周边居民提供便捷的购物服务。'
});

// 原始数据（用于取消编辑时恢复）
const originalData = reactive({ ...formData });

// 方法
const startEditing = () => {
  isEditing.value = true;
};

const cancelEditing = () => {
  isEditing.value = false;
  // 恢复原始数据
  Object.assign(formData, originalData);
};

const saveChanges = () => {
  // 验证表单
  if (!formData.storeName || !formData.storeAddress || !formData.contactPhone) {
    alert('请填写必填字段');
    return;
  }
  
  // 保存数据
  console.log('保存门店信息:', formData);
  
  // 模拟保存成功
  setTimeout(() => {
    alert('保存成功');
    isEditing.value = false;
    // 更新原始数据
    Object.assign(originalData, formData);
  }, 500);
};

const refreshData = () => {
  console.log('刷新数据');
  // 模拟刷新数据
  setTimeout(() => {
    alert('数据已刷新');
  }, 300);
};

const triggerLogoUpload = () => {
  if (isEditing.value && logoFileInput.value) {
    logoFileInput.value.click();
  }
};

const handleLogoUpload = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    const reader = new FileReader();
    reader.onload = (e) => {
      formData.storeLogo = e.target?.result as string;
    };
    reader.readAsDataURL(file);
  }
};

const handleLogoDrop = (event: DragEvent) => {
  isDragover.value = false;
  if (event.dataTransfer?.files && event.dataTransfer.files[0]) {
    const file = event.dataTransfer.files[0];
    const reader = new FileReader();
    reader.onload = (e) => {
      formData.storeLogo = e.target?.result as string;
    };
    reader.readAsDataURL(file);
  }
};

const removeLogo = () => {
  formData.storeLogo = '';
};

// 生命周期
onMounted(() => {
  console.log('门店信息页面加载');
});
</script>

<style scoped lang="scss">
.store-information-container {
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
  }
}

/* 门店切换 */
.store-switcher {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #f3f4f6;
  border-radius: 8px;

  label {
    font-weight: 500;
    color: #374151;
  }

  .form-select {
    padding: 8px 12px;
    border: 1px solid #d1d5db;
    border-radius: 4px;
    font-size: 14px;
  }
}

/* 表单容器 */
.form-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin-bottom: 32px;
}

/* 表单卡片 */
.form-card {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  padding: 24px;

  .card-header {
    margin-bottom: 20px;

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #374151;
      margin: 0;
    }
  }
}

/* 表单行 */
.form-row {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;

  &:last-child {
    margin-bottom: 0;
  }
}

/* 表单组 */
.form-group {
  flex: 1;

  &.full-width {
    flex: 1 1 100%;
  }

  label {
    display: block;
    margin-bottom: 6px;
    font-weight: 500;
    color: #374151;
    font-size: 14px;
  }

  .form-control {
    width: 100%;
    padding: 10px 12px;
    border: 1px solid #d1d5db;
    border-radius: 6px;
    font-size: 14px;
    transition: all 0.3s ease;

    &:focus {
      outline: none;
      border-color: #3b82f6;
      box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
    }

    &:disabled {
      background-color: #f3f4f6;
      cursor: not-allowed;
    }
  }

  textarea.form-control {
    resize: vertical;
    min-height: 80px;
  }
}

/* Logo上传 */
.logo-uploader {
  .upload-area {
    border: 2px dashed #d1d5db;
    border-radius: 8px;
    padding: 40px 20px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      border-color: #3b82f6;
      background-color: #f9fafb;
    }

    &.dragover {
      border-color: #3b82f6;
      background-color: #eff6ff;
    }

    .file-input {
      display: none;
    }

    .logo-preview {
      position: relative;
      display: inline-block;

      img {
        width: 120px;
        height: 120px;
        border-radius: 8px;
        object-fit: cover;
      }

      .remove-logo {
        position: absolute;
        top: -8px;
        right: -8px;
        width: 24px;
        height: 24px;
        border-radius: 50%;
        background-color: #ef4444;
        color: white;
        border: none;
        cursor: pointer;
        font-size: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }

    .upload-placeholder {
      svg {
        color: #9ca3af;
        margin-bottom: 12px;
      }

      p {
        margin: 0 0 4px 0;
        color: #6b7280;
        font-size: 14px;
      }

      p.hint {
        font-size: 12px;
        color: #9ca3af;
      }
    }
  }
}

/* 操作按钮 */
.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-bottom: 32px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

/* 预览区域 */
.preview-section {
  margin-top: 40px;

  .preview-header {
    margin-bottom: 16px;

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #374151;
      margin: 0 0 4px 0;
    }

    p {
      font-size: 14px;
      color: #6b7280;
      margin: 0;
    }
  }

  .preview-card {
    background-color: #ffffff;
    border-radius: 12px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    padding: 24px;

    .preview-store-info {
      display: flex;
      align-items: flex-start;
      gap: 20px;

      .preview-logo {
        flex-shrink: 0;

        img {
          width: 80px;
          height: 80px;
          border-radius: 8px;
          object-fit: cover;
        }
      }

      .preview-details {
        flex: 1;

        h4 {
          font-size: 16px;
          font-weight: 600;
          color: #374151;
          margin: 0 0 8px 0;
        }

        p {
          font-size: 14px;
          color: #6b7280;
          margin: 0 0 4px 0;
        }
      }
    }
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
  .store-information-container {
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

  .form-row {
    flex-direction: column;
    gap: 16px;
  }

  .store-switcher {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .preview-store-info {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>