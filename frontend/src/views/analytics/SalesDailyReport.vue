<template>
  <div class="sales-daily-report-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>销售日报</h1>
      <p>实时监控销售数据，洞察业务趋势</p>
    </div>

    <!-- 筛选工具栏 -->
    <div class="filter-toolbar">
      <div class="filter-group">
        <label for="store">门店</label>
        <select id="store" v-model="selectedStore" class="form-select">
          <option value="all">全部门店</option>
          <option value="store1">中心店</option>
          <option value="store2">东区店</option>
          <option value="store3">西区店</option>
        </select>
      </div>
      <div class="filter-group">
        <label for="view">视图</label>
        <select id="view" v-model="selectedView" class="form-select">
          <option value="day">日</option>
          <option value="week">周</option>
          <option value="month">月</option>
        </select>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 左侧核心数据卡片区 -->
      <div class="left-section">
        <!-- 今日销售额卡片 -->
        <div class="data-card">
          <div class="card-header">
            <h3>今日销售额</h3>
          </div>
          <div class="card-body">
            <div class="value large">¥12,850</div>
            <div class="change positive">
              <span class="arrow">↑</span>
              <span>12% vs 昨日</span>
            </div>
          </div>
        </div>

        <!-- 订单总数卡片 -->
        <div class="data-card">
          <div class="card-header">
            <h3>订单总数</h3>
          </div>
          <div class="card-body">
            <div class="value large">86 笔</div>
            <div class="change warning">
              <span class="warning-icon">⚠️</span>
              <span>2 笔超时</span>
            </div>
          </div>
        </div>

        <!-- 客单价卡片 -->
        <div class="data-card">
          <div class="card-header">
            <h3>客单价</h3>
          </div>
          <div class="card-body">
            <div class="value large">¥149.50</div>
            <div class="change positive">
              <span class="arrow">↑</span>
              <span>5% vs 昨日</span>
            </div>
          </div>
        </div>

        <!-- 支付方式卡片 -->
        <div class="data-card">
          <div class="card-header">
            <h3>支付方式</h3>
          </div>
          <div class="card-body">
            <div class="payment-chart">
              <div class="chart-container">
                <svg width="120" height="120" viewBox="0 0 120 120">
                  <!-- 支付宝 60% -->
                  <path d="M60,10 A50,50 0 0,1 110,60 L60,60 Z" fill="#1677FF" />
                  <!-- 微信 35% -->
                  <path d="M110,60 A50,50 0 0,1 60,110 L60,60 Z" fill="#07C160" />
                  <!-- 现金 5% -->
                  <path d="M60,110 A50,50 0 0,1 60,10 L60,60 Z" fill="#F7BA2A" />
                  <!-- 中心圆 -->
                  <circle cx="60" cy="60" r="30" fill="#F8FAFC" />
                </svg>
              </div>
              <div class="payment-stats">
                <div class="payment-item">
                  <span class="color-dot alipay"></span>
                  <span>支付宝 60%</span>
                </div>
                <div class="payment-item">
                  <span class="color-dot wechat"></span>
                  <span>微信 35%</span>
                </div>
                <div class="payment-item">
                  <span class="color-dot cash"></span>
                  <span>现金 5%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧主图表区 -->
      <div class="right-section">
        <!-- 近7天销售趋势图 -->
        <div class="chart-card">
          <div class="card-header">
            <h3>近7天销售趋势</h3>
          </div>
          <div class="card-body">
            <div class="trend-chart">
              <div class="chart-container">
                <div class="chart-grid">
                  <div v-for="(day, index) in last7Days" :key="index" class="chart-column">
                    <div class="column-wrapper">
                      <!-- 销售额柱状图 -->
                      <div 
                        class="sales-bar" 
                        :style="{ height: (day.sales / maxSales * 100) + '%' }"
                        :class="{ 'today': day.isToday }"
                      ></div>
                      <!-- 订单数折线图点 -->
                      <div 
                        class="orders-point"
                        :style="{ 
                          bottom: (day.orders / maxOrders * 100) + '%',
                          left: '50%',
                          transform: 'translateX(-50%)'
                        }"
                      ></div>
                    </div>
                    <div class="day-label">{{ day.label }}</div>
                  </div>
                </div>
                <!-- 折线图连接线 -->
                <svg class="line-chart" viewBox="0 0 100 100" preserveAspectRatio="none">
                  <polyline 
                    :points="lineChartPoints"
                    fill="none"
                    stroke="#409EFF"
                    stroke-width="2"
                  />
                </svg>
              </div>
              <div class="chart-legend">
                <div class="legend-item">
                  <span class="legend-color sales"></span>
                  <span>销售额</span>
                </div>
                <div class="legend-item">
                  <span class="legend-color orders"></span>
                  <span>订单数</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 日报详情 -->
        <div class="detail-card">
          <div class="card-header">
            <h3>今日销售明细</h3>
            <button class="btn btn-sm btn-primary" @click="exportExcel">导出 Excel</button>
          </div>
          <div class="card-body">
            <table class="sales-detail-table">
              <thead>
                <tr>
                  <th>商品名称</th>
                  <th>销售量</th>
                  <th>销售额</th>
                  <th>占比</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, index) in topProducts" :key="index">
                  <td>{{ item.name }}</td>
                  <td>{{ item.quantity }}</td>
                  <td>¥{{ item.amount.toLocaleString() }}</td>
                  <td>
                    <div class="percentage-bar">
                      <div 
                        class="percentage-fill" 
                        :style="{ width: item.percentage + '%' }"
                      ></div>
                      <span class="percentage-text">{{ item.percentage }}%</span>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-if="topProducts.length === 0" class="empty-state">
              <p>暂无销售数据</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';

// 响应式数据
const selectedStore = ref('all');
const selectedView = ref('day');

// 模拟数据 - 近7天销售数据
const last7Days = ref([
  { label: '周一', sales: 9800, orders: 65, isToday: false },
  { label: '周二', sales: 10500, orders: 70, isToday: false },
  { label: '周三', sales: 11200, orders: 75, isToday: false },
  { label: '周四', sales: 9500, orders: 62, isToday: false },
  { label: '周五', sales: 13200, orders: 88, isToday: false },
  { label: '周六', sales: 14500, orders: 95, isToday: false },
  { label: '周日', sales: 12850, orders: 86, isToday: true }
]);

// 模拟数据 - 今日热销商品
const topProducts = ref([
  { name: '金龙鱼食用油 5L', quantity: 25, amount: 2250, percentage: 17.5 },
  { name: '伊利纯牛奶 250ml*24', quantity: 32, amount: 1920, percentage: 15.0 },
  { name: '汰渍洗衣粉 3kg', quantity: 18, amount: 1620, percentage: 12.6 },
  { name: '蓝月亮洗衣液 2kg', quantity: 15, amount: 1350, percentage: 10.5 },
  { name: '可口可乐 500ml', quantity: 40, amount: 1000, percentage: 7.8 },
  { name: '康师傅方便面 5包装', quantity: 20, amount: 900, percentage: 7.0 },
  { name: '农夫山泉矿泉水 550ml', quantity: 50, amount: 750, percentage: 5.8 },
  { name: '舒肤佳香皂 125g', quantity: 30, amount: 600, percentage: 4.7 },
  { name: '佳洁士牙膏 120g', quantity: 24, amount: 576, percentage: 4.5 },
  { name: '清风抽纸 10包装', quantity: 12, amount: 540, percentage: 4.2 }
]);

// 计算属性
const maxSales = computed(() => {
  return Math.max(...last7Days.value.map(day => day.sales));
});

const maxOrders = computed(() => {
  return Math.max(...last7Days.value.map(day => day.orders));
});

const lineChartPoints = computed(() => {
  return last7Days.value.map((day, index) => {
    const x = ((index + 0.5) / last7Days.value.length) * 100;
    const y = 100 - (day.orders / maxOrders.value * 100);
    return `${x},${y}`;
  }).join(' ');
});

// 方法
const exportExcel = () => {
  // 导出Excel功能
  console.log('Exporting Excel...');
};

// 生命周期
onMounted(() => {
  // 初始化数据
  console.log('Sales daily report mounted');
});
</script>

<style scoped lang="scss">
.sales-daily-report-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 32px;

  h1 {
    font-size: 28px;
    font-weight: 600;
    color: #1F2937;
    margin: 0 0 8px 0;
  }

  p {
    font-size: 16px;
    color: #6B7280;
    margin: 0;
  }
}

/* 筛选工具栏 */
.filter-toolbar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #FFFFFF;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

  .filter-group {
    display: flex;
    align-items: center;
    gap: 8px;

    label {
      font-size: 14px;
      font-weight: 500;
      color: #374151;
    }

    .form-select {
      padding: 8px 12px;
      border: 1px solid #D1D5DB;
      border-radius: 4px;
      font-size: 14px;
      background-color: #FFFFFF;
    }
  }
}

/* 主要内容区 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 24px;
}

/* 左侧核心数据卡片区 */
.left-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* 右侧主图表区 */
.right-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 数据卡片 */
.data-card, .chart-card, .detail-card {
  background-color: #F8FAFC;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);

  .card-header {
    margin-bottom: 16px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #374151;
      margin: 0;
    }
  }

  .card-body {
    // 卡片内容
  }
}

/* 卡片内容 */
.value.large {
  font-size: 32px;
  font-weight: 700;
  color: #1F2937;
  margin-bottom: 8px;
}

.change {
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;

  &.positive {
    color: #10B981;

    .arrow {
      font-size: 16px;
    }
  }

  &.warning {
    color: #F59E0B;
  }
}

/* 支付方式图表 */
.payment-chart {
  display: flex;
  align-items: center;
  gap: 20px;

  .chart-container {
    flex-shrink: 0;
  }

  .payment-stats {
    flex: 1;

    .payment-item {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      font-size: 14px;

      .color-dot {
        width: 12px;
        height: 12px;
        border-radius: 50%;

        &.alipay {
          background-color: #1677FF;
        }

        &.wechat {
          background-color: #07C160;
        }

        &.cash {
          background-color: #F7BA2A;
        }
      }
    }
  }
}

/* 趋势图表 */
.trend-chart {
  .chart-container {
    position: relative;
    height: 300px;
    margin-bottom: 20px;

    .chart-grid {
      display: flex;
      justify-content: space-between;
      height: 100%;
      position: relative;
      z-index: 1;

      .chart-column {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        height: 100%;

        .column-wrapper {
          position: relative;
          width: 40px;
          height: calc(100% - 24px);
          display: flex;
          align-items: flex-end;

          .sales-bar {
            width: 100%;
            background-color: #E0E7FF;
            border-radius: 4px 4px 0 0;
            transition: all 0.3s ease;

            &:hover {
              opacity: 0.8;
            }

            &.today {
              background-color: #409EFF;
            }
          }

          .orders-point {
            position: absolute;
            width: 8px;
            height: 8px;
            background-color: #409EFF;
            border-radius: 50%;
            border: 2px solid #FFFFFF;
            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
          }
        }

        .day-label {
          margin-top: 8px;
          font-size: 12px;
          color: #6B7280;
        }
      }
    }

    .line-chart {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: calc(100% - 24px);
      z-index: 0;
    }
  }

  .chart-legend {
    display: flex;
    justify-content: center;
    gap: 24px;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;

      .legend-color {
        width: 12px;
        height: 12px;
        border-radius: 2px;

        &.sales {
          background-color: #E0E7FF;
        }

        &.orders {
          background-color: #409EFF;
        }
      }
    }
  }
}

/* 销售明细表格 */
.sales-detail-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;

  th, td {
    padding: 12px;
    text-align: left;
    border-bottom: 1px solid #E5E7EB;
  }

  th {
    background-color: #F3F4F6;
    font-weight: 600;
    color: #374151;
  }

  .percentage-bar {
    position: relative;
    height: 20px;
    background-color: #F3F4F6;
    border-radius: 10px;
    overflow: hidden;

    .percentage-fill {
      position: absolute;
      left: 0;
      top: 0;
      height: 100%;
      background-color: #409EFF;
      border-radius: 10px;
      transition: width 0.3s ease;
    }

    .percentage-text {
      position: absolute;
      right: 8px;
      top: 0;
      height: 100%;
      display: flex;
      align-items: center;
      font-size: 12px;
      font-weight: 500;
      color: #1F2937;
    }
  }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #6B7280;
}

/* 按钮样式 */
.btn {
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;

  &.btn-sm {
    padding: 4px 8px;
  }

  &.btn-primary {
    background-color: #3B82F6;
    color: #FFFFFF;
    border: none;

    &:hover {
      background-color: #2563EB;
    }
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }

  .left-section {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .sales-daily-report-container {
    padding: 16px;
  }

  .left-section {
    grid-template-columns: 1fr 1fr;
  }

  .filter-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .payment-chart {
    flex-direction: column;
    text-align: center;
  }
}
</style>
