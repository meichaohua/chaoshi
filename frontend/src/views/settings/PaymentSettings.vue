<template>
  <div class="payment-settings-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1>支付配置</h1>
        <p>开启或关闭不同支付方式，确保交易安全</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-primary" @click="saveSettings">
          保存
        </button>
        <button class="btn btn-secondary" @click="refreshData">
          刷新
        </button>
      </div>
    </div>

    <!-- 全局开关 -->
    <div class="global-toggle">
      <div class="toggle-content">
        <h3>支付功能</h3>
        <p>开启或关闭所有支付方式</p>
      </div>
      <label class="toggle-switch">
        <input type="checkbox" v-model="globalPaymentEnabled">
        <span class="toggle-slider"></span>
      </label>
    </div>

    <!-- 支付方式卡片 -->
    <div class="payment-methods">
      <div class="payment-method-card" v-for="method in paymentMethods" :key="method.id">
        <div class="payment-icon">
          <img :src="method.icon" :alt="method.name">
        </div>
        <div class="payment-info">
          <h3>{{ method.name }}</h3>
          <p>{{ method.description }}</p>
          <div v-if="!method.enabled" class="payment-disabled-hint">
            该支付方式已关闭，无法使用
          </div>
        </div>
        <div class="payment-toggle">
          <label class="toggle-switch">
            <input 
              type="checkbox" 
              v-model="method.enabled" 
              :disabled="!globalPaymentEnabled"
            >
            <span class="toggle-slider"></span>
          </label>
        </div>
        <div class="payment-actions" v-if="method.enabled">
          <button class="btn btn-sm btn-secondary" @click="configureMethod(method.id)">
            配置
          </button>
        </div>
      </div>
    </div>

    <!-- 高级功能 -->
    <div class="advanced-features">
      <div class="advanced-card">
        <div class="card-header">
          <h3>高级功能</h3>
        </div>
        <div class="card-body">
          <div class="feature-item">
            <div class="feature-info">
              <h4>测试支付</h4>
              <p>模拟交易，验证支付流程是否正常</p>
            </div>
            <button class="btn btn-primary" @click="testPayment">
              测试支付
            </button>
          </div>
          <div class="feature-item">
            <div class="feature-info">
              <h4>API密钥管理</h4>
              <p>管理支付接口的API密钥和证书</p>
            </div>
            <button class="btn btn-secondary" @click="manageApiKeys">
              管理密钥
            </button>
          </div>
          <div class="feature-item">
            <div class="feature-info">
              <h4>按门店配置</h4>
              <p>为不同门店设置不同的支付方式</p>
            </div>
            <button class="btn btn-secondary" @click="configureByStore">
              门店配置
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 支付日志 -->
    <div class="payment-logs">
      <div class="logs-header">
        <h3>最近支付记录</h3>
        <p>查看最近的支付交易记录</p>
      </div>
      <div class="logs-table">
        <table>
          <thead>
            <tr>
              <th>交易时间</th>
              <th>支付方式</th>
              <th>交易金额</th>
              <th>交易状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="log in recentLogs" :key="log.id">
              <td>{{ log.time }}</td>
              <td>{{ log.paymentMethod }}</td>
              <td>¥{{ log.amount }}</td>
              <td>
                <span :class="['status-badge', log.status]">
                  {{ log.statusText }}
                </span>
              </td>
              <td>
                <button class="btn btn-sm btn-secondary" @click="viewLogDetail(log.id)">
                  查看详情
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';

// 响应式数据
const globalPaymentEnabled = ref(true);

// 支付方式数据
const paymentMethods = reactive([
  {
    id: 1,
    name: '支付宝',
    description: '支持扫码支付',
    enabled: true,
    icon: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=alipay%20logo%2C%20simple%2C%20clean%2C%20blue%20color%2C%20professional&image_size=square'
  },
  {
    id: 2,
    name: '微信支付',
    description: '支持扫码支付',
    enabled: true,
    icon: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=wechat%20pay%20logo%2C%20simple%2C%20clean%2C%20green%20color%2C%20professional&image_size=square'
  },
  {
    id: 3,
    name: '银联卡',
    description: '需对接第三方网关',
    enabled: false,
    icon: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=unionpay%20logo%2C%20simple%2C%20clean%2C%20red%20color%2C%20professional&image_size=square'
  },
  {
    id: 4,
    name: '现金支付',
    description: '支持手动录入',
    enabled: true,
    icon: 'https://neeko-copilot.bytedance.net/api/text2image?prompt=cash%20payment%20icon%2C%20simple%2C%20clean%2C%20yellow%20color%2C%20professional&image_size=square'
  }
]);

// 最近支付记录
const recentLogs = ref([
  {
    id: 1,
    time: '2026-01-20 10:30:45',
    paymentMethod: '支付宝',
    amount: 128.50,
    status: 'success',
    statusText: '支付成功'
  },
  {
    id: 2,
    time: '2026-01-20 09:15:22',
    paymentMethod: '微信支付',
    amount: 89.90,
    status: 'success',
    statusText: '支付成功'
  },
  {
    id: 3,
    time: '2026-01-20 08:45:10',
    paymentMethod: '现金支付',
    amount: 56.00,
    status: 'success',
    statusText: '支付成功'
  }
]);

// 方法
const saveSettings = () => {
  console.log('保存支付配置:', {
    globalPaymentEnabled: globalPaymentEnabled.value,
    paymentMethods: paymentMethods
  });
  
  // 模拟保存成功
  setTimeout(() => {
    alert('保存成功');
  }, 500);
};

const refreshData = () => {
  console.log('刷新数据');
  // 模拟刷新数据
  setTimeout(() => {
    alert('数据已刷新');
  }, 300);
};

const configureMethod = (methodId: number) => {
  console.log('配置支付方式:', methodId);
  alert('进入支付方式配置页面');
};

const testPayment = () => {
  console.log('测试支付');
  alert('进入测试支付流程');
};

const manageApiKeys = () => {
  console.log('管理API密钥');
  alert('进入API密钥管理页面');
};

const configureByStore = () => {
  console.log('按门店配置');
  alert('进入门店支付配置页面');
};

const viewLogDetail = (logId: number) => {
  console.log('查看日志详情:', logId);
  alert('查看支付日志详情');
};

// 生命周期
onMounted(() => {
  console.log('支付配置页面加载');
});
</script>

<style scoped lang="scss">
.payment-settings-container {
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

/* 全局开关 */
.global-toggle {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f3f4f6;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 32px;

  .toggle-content {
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
}

/* 切换开关 */
.toggle-switch {
  position: relative;
  display: inline-block;
  width: 60px;
  height: 34px;

  input {
    opacity: 0;
    width: 0;
    height: 0;

    &:checked + .toggle-slider {
      background-color: #10b981;
    }

    &:focus + .toggle-slider {
      box-shadow: 0 0 1px #10b981;
    }

    &:checked + .toggle-slider:before {
      transform: translateX(26px);
    }
  }

  .toggle-slider {
    position: absolute;
    cursor: pointer;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: #ef4444;
    transition: .4s;
    border-radius: 34px;

    &:before {
      position: absolute;
      content: "";
      height: 26px;
      width: 26px;
      left: 4px;
      bottom: 4px;
      background-color: white;
      transition: .4s;
      border-radius: 50%;
    }
  }
}

/* 支付方式卡片 */
.payment-methods {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.payment-method-card {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  transition: all 0.3s ease;

  &:hover {
    background-color: #e6f4ff;
    transform: translateY(-2px);
  }

  .payment-icon {
    width: 60px;
    height: 60px;
    border-radius: 8px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
  }

  .payment-info {
    flex: 1;

    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #374151;
      margin: 0 0 8px 0;
    }

    p {
      font-size: 14px;
      color: #6b7280;
      margin: 0 0 8px 0;
    }

    .payment-disabled-hint {
      font-size: 12px;
      color: #ef4444;
      background-color: #fef2f2;
      padding: 4px 8px;
      border-radius: 4px;
      display: inline-block;
    }
  }

  .payment-toggle {
    display: flex;
    justify-content: flex-end;
  }

  .payment-actions {
    display: flex;
    justify-content: flex-end;
  }
}

/* 高级功能 */
.advanced-features {
  margin-bottom: 40px;

  .advanced-card {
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

    .feature-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid #e5e7eb;

      &:last-child {
        border-bottom: none;
      }

      .feature-info {
        h4 {
          font-size: 16px;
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
    }
  }
}

/* 支付日志 */
.payment-logs {
  .logs-header {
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

  .logs-table {
    background-color: #ffffff;
    border-radius: 12px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    overflow: hidden;

    table {
      width: 100%;
      border-collapse: collapse;

      th, td {
        padding: 12px 16px;
        text-align: left;
        border-bottom: 1px solid #e5e7eb;
      }

      th {
        background-color: #f3f4f6;
        font-weight: 600;
        color: #374151;
      }

      .status-badge {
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

        &.pending {
          background-color: #fef3c7;
          color: #92400e;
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
  .payment-settings-container {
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

  .payment-methods {
    grid-template-columns: 1fr;
  }

  .global-toggle {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .feature-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    text-align: left;
  }
}
</style>