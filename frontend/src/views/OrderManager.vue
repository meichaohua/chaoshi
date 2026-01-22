<template>
  <div class="order-manager-container">
    <div class="sidebar">
      <h3>订单管理</h3>
      <ul class="nav-menu">
        <li>
          <router-link to="/orders/sales" class="nav-item">
            <i class="icon-order"></i>
            <span>销售订单</span>
          </router-link>
        </li>
        <li>
          <router-link to="/orders/returns" class="nav-item">
            <i class="icon-return"></i>
            <span>退货记录</span>
          </router-link>
        </li>
      </ul>
    </div>
    <div class="main-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
// OrderManager component
</script>

<style scoped lang="scss">
.order-manager-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.sidebar {
  width: 200px;
  background-color: #ffffff;
  border-right: 1px solid #e4e7ed;
  padding: 20px 0;

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 20px 20px;
  }

  .nav-menu {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      margin: 0;

      .nav-item {
        display: flex;
        align-items: center;
        padding: 12px 20px;
        color: #606266;
        text-decoration: none;
        transition: all 0.3s ease;

        &:hover {
          background-color: #ecf5ff;
          color: #409eff;
        }

        &.router-link-active {
          background-color: #ecf5ff;
          color: #409eff;
          border-right: 3px solid #409eff;
        }

        i {
          width: 20px;
          height: 20px;
          margin-right: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        span {
          font-size: 14px;
        }
      }
    }
  }
}

.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

// 图标样式
.icon-order::before {
  content: "📋";
  font-size: 16px;
}

.icon-return::before {
  content: "↩️";
  font-size: 16px;
}
</style>
