<template>
  <div class="settings-manager-container">
    <!-- 左侧侧边栏 -->
    <div class="sidebar">
      <div class="sidebar-header">
        <h2>系统设置</h2>
      </div>
      <nav class="sidebar-nav">
        <ul>
          <li>
            <router-link to="/settings/store" class="nav-item" active-class="active">
              <div class="nav-icon">🏪</div>
              <span>门店信息</span>
            </router-link>
          </li>
          <li>
            <router-link to="/settings/payment" class="nav-item" active-class="active">
              <div class="nav-icon">💳</div>
              <span>支付配置</span>
            </router-link>
          </li>
          <li>
            <router-link to="/settings/logs" class="nav-item" active-class="active">
              <div class="nav-icon">📋</div>
              <span>操作日志</span>
            </router-link>
          </li>
        </ul>
      </nav>
    </div>

    <!-- 主体内容区 -->
    <div class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup lang="ts">
// 系统设置主页面
</script>

<style scoped lang="scss">
.settings-manager-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 侧边栏 */
.sidebar {
  width: 220px;
  background-color: #ffffff;
  border-right: 1px solid #ebeef5;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);

  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid #ebeef5;

    h2 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }

  .sidebar-nav {
    padding: 16px 0;

    ul {
      list-style: none;
      margin: 0;
      padding: 0;
    }

    .nav-item {
      display: flex;
      align-items: center;
      padding: 12px 20px;
      color: #606266;
      text-decoration: none;
      transition: all 0.3s ease;
      border-left: 3px solid transparent;

      &:hover {
        background-color: #ecf5ff;
        color: #409eff;
      }

      &.active {
        background-color: #ecf5ff;
        color: #409eff;
        border-left-color: #409eff;
      }

      .nav-icon {
        font-size: 18px;
        margin-right: 12px;
      }

      span {
        font-size: 14px;
        font-weight: 500;
      }
    }
  }
}

/* 主体内容区 */
.main-content {
  flex: 1;
  padding: 24px;
  overflow-x: hidden;
  overflow-y: auto;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .settings-manager-container {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    height: auto;
    border-right: none;
    border-bottom: 1px solid #ebeef5;

    .sidebar-nav ul {
      display: flex;
      overflow-x: auto;
    }

    .nav-item {
      white-space: nowrap;
      border-left: none;
      border-bottom: 3px solid transparent;

      &.active {
        border-left: none;
        border-bottom-color: #409eff;
      }
    }
  }

  .main-content {
    padding: 16px;
  }
}
</style>