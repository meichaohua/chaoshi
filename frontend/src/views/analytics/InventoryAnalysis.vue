<template>
  <div class="inventory-analysis-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>库存分析</h1>
      <p>实时监控库存状态，智能预警补货需求</p>
    </div>

    <!-- 筛选工具栏 -->
    <div class="filter-toolbar">
      <div class="filter-group">
        <label for="timeRange">时间范围</label>
        <select id="timeRange" v-model="selectedTimeRange" class="form-select">
          <option value="today">今日</option>
          <option value="week">本周</option>
          <option value="month">本月</option>
        </select>
      </div>
      <div class="filter-group">
        <label for="category">分类</label>
        <select id="category" v-model="selectedCategory" class="form-select">
          <option value="all">全部</option>
          <option value="food">食品</option>
          <option value="drink">饮料</option>
          <option value="fresh">生鲜</option>
          <option value="daily">日用品</option>
        </select>
      </div>
      <div class="action-group">
        <button class="btn btn-sm btn-gray" @click="exportReport('pdf')">导出 PDF</button>
        <button class="btn btn-sm btn-gray" @click="exportReport('excel')">导出 Excel</button>
        <button class="btn btn-sm btn-primary" @click="setThreshold">设置阈值</button>
      </div>
    </div>

    <!-- 主体内容区 -->
    <div class="main-content">
      <!-- 左侧 - 库存分布饼图 -->
      <div class="left-section">
        <div class="chart-card">
          <div class="card-header">
            <h3>库存分布</h3>
          </div>
          <div class="card-body">
            <div class="pie-chart-container">
              <!-- 饼图 -->
              <div class="pie-chart">
                <svg width="300" height="300" viewBox="0 0 100 100">
                  <!-- 饼图扇形 -->
                  <g v-for="(item, index) in inventoryDistribution" :key="index">
                    <path
                      :d="item.path"
                      :fill="item.color"
                      class="pie-slice"
                      @mouseover="hoveredItem = item"
                      @mouseout="hoveredItem = null"
                    />
                  </g>
                  <!-- 中心圆 -->
                  <circle cx="50" cy="50" r="30" fill="#FFFFFF" />
                  <!-- 中心文本 -->
                  <text x="50" y="45" text-anchor="middle" font-size="14" font-weight="600">
                    总库存
                  </text>
                  <text x="50" y="55" text-anchor="middle" font-size="18" font-weight="700" fill="#3B82F6">
                    {{ totalInventory }}
                  </text>
                </svg>
              </div>
              <!-- 图例 -->
              <div class="chart-legend">
                <div 
                  v-for="(item, index) in inventoryDistribution" 
                  :key="index" 
                  class="legend-item"
                  @mouseover="hoveredItem = item"
                  @mouseout="hoveredItem = null"
                >
                  <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                  <span class="legend-label">{{ item.name }}</span>
                  <span class="legend-value">{{ item.percentage }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧 - 库存预警条形图 -->
      <div class="right-section">
        <div class="chart-card">
          <div class="card-header">
            <h3>库存预警</h3>
          </div>
          <div class="card-body">
            <div class="bar-chart-container">
              <div class="bar-chart">
                <div 
                  v-for="(item, index) in inventoryAlerts" 
                  :key="index" 
                  class="bar-item"
                >
                  <div class="bar-info">
                    <span class="item-name">{{ item.name }}</span>
                    <span class="item-stock">
                      {{ item.current }} / {{ item.safe }}
                    </span>
                  </div>
                  <div class="bar-wrapper">
                    <div class="bar-bg"></div>
                    <div 
                      class="bar-fill"
                      :class="item.status"
                      :style="{ width: (item.current / item.safe * 100) + '%' }"
                    ></div>
                  </div>
                  <div class="bar-actions">
                    <button class="btn btn-xs btn-primary" @click="suggestReplenish(item.id)">
                      补货建议
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 设置阈值弹窗 -->
    <div v-if="showThresholdDialog" class="dialog-overlay" @click="closeThresholdDialog">
      <div class="dialog-content" @click.stop>
        <div class="dialog-header">
          <h3>设置安全库存阈值</h3>
          <button class="btn-close" @click="closeThresholdDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label for="threshold">安全库存阈值（百分比）</label>
            <input 
              type="number" 
              id="threshold" 
              v-model.number="safeThreshold" 
              min="10" 
              max="100" 
              class="form-input"
            />
            <p class="form-hint">当库存低于此百分比时，系统会发出预警</p>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-sm btn-gray" @click="closeThresholdDialog">取消</button>
          <button class="btn btn-sm btn-primary" @click="saveThreshold">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';

// 响应式数据
const selectedTimeRange = ref('today');
const selectedCategory = ref('all');
const showThresholdDialog = ref(false);
const safeThreshold = ref(30);
const hoveredItem = ref<any>(null);

// 模拟数据 - 库存分布
const inventoryDistribution = ref([
  {
    name: '食品',
    value: 45,
    percentage: 45,
    color: '#3B82F6',
    path: 'M50,50 L50,0 A50,50 0 0,1 98.77,14.01 Z'
  },
  {
    name: '饮料',
    value: 30,
    percentage: 30,
    color: '#10B981',
    path: 'M50,50 L98.77,14.01 A50,50 0 0,1 93.30,79.39 Z'
  },
  {
    name: '生鲜',
    value: 15,
    percentage: 15,
    color: '#F59E0B',
    path: 'M50,50 L93.30,79.39 A50,50 0 0,1 31.01,93.30 Z'
  },
  {
    name: '日用品',
    value: 10,
    percentage: 10,
    color: '#EF4444',
    path: 'M50,50 L31.01,93.30 A50,50 0 0,1 50,0 Z'
  }
]);

// 模拟数据 - 库存预警
const inventoryAlerts = ref([
  {
    id: 1,
    name: '金龙鱼食用油 5L',
    current: 2,
    safe: 10,
    status: 'critical'
  },
  {
    id: 2,
    name: '洗洁精 1kg',
    current: 5,
    safe: 8,
    status: 'warning'
  },
  {
    id: 3,
    name: '牛奶 250ml',
    current: 15,
    safe: 20,
    status: 'normal'
  },
  {
    id: 4,
    name: '卫生纸 10卷',
    current: 8,
    safe: 15,
    status: 'warning'
  },
  {
    id: 5,
    name: '鸡蛋 10个',
    current: 3,
    safe: 12,
    status: 'critical'
  }
]);

// 计算属性
const totalInventory = computed(() => {
  return inventoryDistribution.value.reduce((sum, item) => sum + item.value, 0);
});

// 方法
const exportReport = (format: string) => {
  console.log(`Exporting report as ${format}...`);
};

const setThreshold = () => {
  showThresholdDialog.value = true;
};

const saveThreshold = () => {
  console.log('Saving threshold:', safeThreshold.value);
  showThresholdDialog.value = false;
};

const closeThresholdDialog = () => {
  showThresholdDialog.value = false;
};

const suggestReplenish = (productId: number) => {
  console.log('Suggesting replenishment for product:', productId);
};

// 生命周期
onMounted(() => {
  console.log('Inventory analysis mounted');
});
</script>

<style scoped lang="scss">
.inventory-analysis-container {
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
  justify-content: space-between;
  align-items: center;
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

  .action-group {
    display: flex;
    gap: 8px;
  }
}

/* 主体内容区 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

/* 左侧 - 库存分布饼图 */
.left-section, .right-section {
  // 布局
}

/* 图表卡片 */
.chart-card {
  background-color: #FFFFFF;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);

  .card-header {
    margin-bottom: 20px;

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

/* 饼图容器 */
.pie-chart-container {
  display: flex;
  flex-direction: column;
  align-items: center;

  .pie-chart {
    position: relative;
    margin-bottom: 24px;

    .pie-slice {
      transition: opacity 0.3s ease;

      &:hover {
        opacity: 0.8;
      }
    }
  }

  .chart-legend {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 12px;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 8px 12px;
      border-radius: 6px;
      cursor: pointer;
      transition: background-color 0.3s ease;

      &:hover {
        background-color: #F3F4F6;
      }

      .legend-color {
        width: 16px;
        height: 16px;
        border-radius: 50%;
      }

      .legend-label {
        flex: 1;
        font-size: 14px;
        color: #374151;
      }

      .legend-value {
        font-size: 14px;
        font-weight: 600;
        color: #1F2937;
      }
    }
  }
}

/* 条形图容器 */
.bar-chart-container {
  .bar-chart {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .bar-item {
      display: flex;
      flex-direction: column;
      gap: 8px;

      .bar-info {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .item-name {
          font-size: 14px;
          font-weight: 500;
          color: #374151;
        }

        .item-stock {
          font-size: 14px;
          color: #6B7280;
        }
      }

      .bar-wrapper {
        position: relative;
        height: 24px;
        background-color: #F3F4F6;
        border-radius: 12px;
        overflow: hidden;

        .bar-bg {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background-color: #F3F4F6;
        }

        .bar-fill {
          position: absolute;
          top: 0;
          left: 0;
          height: 100%;
          border-radius: 12px;
          transition: width 0.5s ease;

          &.critical {
            background-color: #EF4444;
          }

          &.warning {
            background-color: #F59E0B;
          }

          &.normal {
            background-color: #10B981;
          }
        }
      }

      .bar-actions {
        display: flex;
        justify-content: flex-end;
      }
    }
  }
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
    font-size: 12px;
  }

  &.btn-xs {
    padding: 2px 6px;
    font-size: 10px;
  }

  &.btn-primary {
    background-color: #3B82F6;
    color: #FFFFFF;
    border: none;

    &:hover {
      background-color: #2563EB;
    }
  }

  &.btn-gray {
    background-color: #F3F4F6;
    color: #374151;
    border: 1px solid #D1D5DB;

    &:hover {
      background-color: #E5E7EB;
    }
  }
}

/* 表单样式 */
.form-input, .form-select {
  padding: 8px 12px;
  border: 1px solid #D1D5DB;
  border-radius: 4px;
  font-size: 14px;

  &:focus {
    outline: none;
    border-color: #3B82F6;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
  }
}

.form-hint {
  font-size: 12px;
  color: #6B7280;
  margin-top: 4px;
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
  background-color: #FFFFFF;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);

  .dialog-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #E5E7EB;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #374151;
      margin: 0;
    }

    .btn-close {
      background: none;
      border: none;
      font-size: 20px;
      cursor: pointer;
      color: #6B7280;

      &:hover {
        color: #374151;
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
    border-top: 1px solid #E5E7EB;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .inventory-analysis-container {
    padding: 16px;
  }

  .main-content {
    grid-template-columns: 1fr;
  }

  .filter-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;

    .action-group {
      width: 100%;
      display: flex;
      gap: 8px;
    }
  }

  .pie-chart-container {
    .pie-chart svg {
      width: 250px;
      height: 250px;
    }
  }
}
</style>
