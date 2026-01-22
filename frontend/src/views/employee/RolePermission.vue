<template>
  <div class="role-permission-container">
    <!-- 顶部操作区 -->
    <div class="page-header">
      <div class="header-info">
        <h1>角色权限</h1>
        <p>配置不同角色的系统访问权限</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-sm btn-gray" @click="handleRefresh">
          <i class="icon-refresh"></i> 刷新
        </button>
        <button class="btn btn-sm btn-primary" @click="handleAddRole">
          <i class="icon-add"></i> 新增角色
        </button>
      </div>
    </div>

    <!-- 角色列表表格 -->
    <div class="table-container">
      <table class="role-table">
        <thead>
          <tr>
            <th>角色名称</th>
            <th>描述</th>
            <th>权限数量</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="role in roles" :key="role.id" class="role-row">
            <td class="role-name">
              <a href="#" @click.prevent="handleViewRole(role.id)">
                {{ role.name }}
              </a>
            </td>
            <td class="role-description">{{ role.description }}</td>
            <td class="role-permission-count">{{ role.permissionCount }} 项</td>
            <td class="role-actions">
              <button
                class="btn btn-sm btn-primary"
                @click="handleEditRole(role.id)"
              >
                编辑
              </button>
              <button
                class="btn btn-sm btn-danger"
                @click="handleDeleteRole(role.id)"
              >
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 空状态 -->
      <div class="empty-state" v-if="roles.length === 0">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
            <circle cx="8.5" cy="8.5" r="1.5"></circle>
            <path d="M20 15l-5-5L5 20"></path>
          </svg>
        </div>
        <h3>暂无角色数据</h3>
        <p>当前没有角色记录</p>
      </div>
    </div>

    <!-- 新增/编辑角色弹窗 -->
    <div v-if="showRoleDialog" class="dialog-overlay" @click="closeRoleDialog">
      <div class="dialog-content dialog-large" @click.stop>
        <div class="dialog-header">
          <h3>{{ isEditing ? '编辑角色' : '新增角色' }}</h3>
          <button class="btn-close" @click="closeRoleDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div class="role-form">
            <!-- 角色基本信息 -->
            <div class="form-section">
              <h4>角色基本信息</h4>
              <div class="form-group">
                <label for="roleName">角色名称</label>
                <input type="text" id="roleName" v-model="roleForm.name" class="form-input" placeholder="请输入角色名称" />
              </div>
              <div class="form-group">
                <label for="roleDescription">描述</label>
                <textarea id="roleDescription" v-model="roleForm.description" class="form-textarea" placeholder="请输入角色描述" rows="3"></textarea>
              </div>
            </div>

            <!-- 权限分配 -->
            <div class="form-section">
              <h4>权限分配</h4>
              <div class="permission-tree">
                <div v-for="(module, index) in permissionModules" :key="index" class="permission-module">
                  <div class="module-header" @click="toggleModule(module)">
                    <input type="checkbox" v-model="module.checked" @change="toggleModulePermissions(module)" />
                    <span class="module-name">{{ module.name }}</span>
                    <span class="module-toggle">{{ module.expanded ? '▼' : '▶' }}</span>
                  </div>
                  <div v-if="module.expanded" class="module-permissions">
                    <div v-for="(permission, permIndex) in module.permissions" :key="permIndex" class="permission-item">
                      <input type="checkbox" v-model="permission.checked" @change="checkModuleChecked(module)" />
                      <span class="permission-name">{{ permission.name }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-sm btn-gray" @click="closeRoleDialog">
            取消
          </button>
          <button class="btn btn-sm btn-primary" @click="handleSaveRole">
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
          <p>确定要删除该角色吗？</p>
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
const roles = ref<any[]>([
  {
    id: 1,
    name: '收银员',
    description: '负责收银与订单处理',
    permissionCount: 8,
  },
  {
    id: 2,
    name: '理货员',
    description: '负责商品理货与库存管理',
    permissionCount: 6,
  },
  {
    id: 3,
    name: '主管',
    description: '负责门店日常管理',
    permissionCount: 12,
  },
  {
    id: 4,
    name: '店长',
    description: '负责门店全面管理',
    permissionCount: 16,
  },
]);

// 弹窗状态
const showRoleDialog = ref(false);
const showDeleteDialog = ref(false);
const isEditing = ref(false);
const currentRoleId = ref<number | null>(null);

// 角色表单
const roleForm = ref({
  name: '',
  description: '',
});

// 权限模块
const permissionModules = ref([
  {
    name: '商品管理',
    expanded: true,
    checked: false,
    permissions: [
      { name: '商品列表', checked: false },
      { name: '新增商品', checked: false },
      { name: '编辑商品', checked: false },
      { name: '删除商品', checked: false },
      { name: '库存预警', checked: false },
    ],
  },
  {
    name: '订单管理',
    expanded: true,
    checked: false,
    permissions: [
      { name: '销售订单', checked: false },
      { name: '退货记录', checked: false },
      { name: '订单统计', checked: false },
    ],
  },
  {
    name: '员工管理',
    expanded: true,
    checked: false,
    permissions: [
      { name: '员工列表', checked: false },
      { name: '角色权限', checked: false },
    ],
  },
  {
    name: '系统设置',
    expanded: false,
    checked: false,
    permissions: [
      { name: '基础设置', checked: false },
      { name: '用户管理', checked: false },
    ],
  },
]);

// 路由
const router = useRouter();

// 生命周期
onMounted(() => {
  fetchRoles();
});

// 方法
const fetchRoles = () => {
  // 这里应该调用API获取角色数据
  console.log('Fetching roles...');
};

const handleRefresh = () => {
  // 刷新数据
  fetchRoles();
};

const handleAddRole = () => {
  // 新增角色
  isEditing.value = false;
  currentRoleId.value = null;
  roleForm.value = {
    name: '',
    description: '',
  };
  resetPermissions();
  showRoleDialog.value = true;
};

const handleEditRole = (roleId: number) => {
  // 编辑角色
  isEditing.value = true;
  currentRoleId.value = roleId;
  const role = roles.value.find(r => r.id === roleId);
  if (role) {
    roleForm.value = { ...role };
  }
  // 这里应该加载角色的权限数据
  resetPermissions();
  showRoleDialog.value = true;
};

const handleDeleteRole = (roleId: number) => {
  // 删除角色
  currentRoleId.value = roleId;
  showDeleteDialog.value = true;
};

const handleViewRole = (roleId: number) => {
  // 查看角色详情
  console.log('Viewing role:', roleId);
};

const handleSaveRole = () => {
  // 保存角色
  console.log('Saving role:', roleForm.value);
  console.log('Permissions:', permissionModules.value);
  showRoleDialog.value = true;
  // 这里应该调用API保存角色数据
};

const confirmDelete = () => {
  // 确认删除
  console.log('Deleting role:', currentRoleId.value);
  showDeleteDialog.value = false;
  // 这里应该调用API删除角色数据
};

const closeRoleDialog = () => {
  // 关闭角色弹窗
  showRoleDialog.value = false;
  currentRoleId.value = null;
};

const closeDeleteDialog = () => {
  // 关闭删除弹窗
  showDeleteDialog.value = false;
  currentRoleId.value = null;
};

const toggleModule = (module: any) => {
  // 切换模块展开/折叠
  module.expanded = !module.expanded;
};

const toggleModulePermissions = (module: any) => {
  // 切换模块所有权限
  module.permissions.forEach((perm: any) => {
    perm.checked = module.checked;
  });
};

const checkModuleChecked = (module: any) => {
  // 检查模块是否全选
  const allChecked = module.permissions.every((perm: any) => perm.checked);
  module.checked = allChecked;
};

const resetPermissions = () => {
  // 重置权限
  permissionModules.value.forEach(module => {
    module.checked = false;
    module.permissions.forEach((perm: any) => {
      perm.checked = false;
    });
  });
};
</script>

<style scoped lang="scss">
.role-permission-container {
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

/* 表格样式 */
.table-container {
  margin-bottom: 20px;

  .role-table {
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

    .role-row:hover {
      background-color: #e6f4ff;
    }

    .role-name a {
      font-weight: 600;
      color: #303133;
      text-decoration: none;

      &:hover {
        color: #409eff;
        text-decoration: underline;
      }
    }

    .role-description {
      color: #909399;
    }

    .role-actions {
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

  &.dialog-large {
    width: 700px;
    max-height: 80vh;
    overflow-y: auto;
  }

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
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding: 16px;
    border-top: 1px solid #e4e7ed;
  }
}

/* 角色表单 */
.role-form {
  display: flex;
  flex-direction: column;
  gap: 24px;

  .form-section {
    margin-bottom: 16px;

    h4 {
      font-size: 14px;
      font-weight: 600;
      margin: 0 0 16px 0;
      padding-bottom: 8px;
      border-bottom: 1px solid #e4e7ed;
    }
  }

  .form-group {
    margin-bottom: 16px;

    label {
      display: block;
      margin-bottom: 8px;
      font-weight: 500;
      font-size: 14px;
    }
  }
}

/* 权限树 */
.permission-tree {
  margin-top: 16px;

  .permission-module {
    margin-bottom: 8px;

    .module-header {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 12px;
      background-color: #f5f7fa;
      border-radius: 4px;
      cursor: pointer;

      &:hover {
        background-color: #ecf5ff;
      }

      .module-name {
        flex: 1;
        font-weight: 500;
      }

      .module-toggle {
        font-size: 12px;
        color: #909399;
      }
    }

    .module-permissions {
      margin-left: 28px;
      margin-top: 8px;

      .permission-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 6px 12px;
        border-radius: 4px;

        &:hover {
          background-color: #f5f7fa;
        }
      }
    }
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

/* 图标样式 */
.icon-refresh::before {
  content: "🔄";
  margin-right: 4px;
}

.icon-add::before {
  content: "+";
  margin-right: 4px;
}
</style>
