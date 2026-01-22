<template>
  <div class="top-selling-products-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>热销排行</h1>
      <p>实时掌握热销商品动态，优化库存管理</p>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="filter-toolbar">
      <div class="search-group">
        <div class="search-box">
          <input 
            type="text" 
            v-model="searchKeyword" 
            placeholder="请输入商品名称" 
            class="form-input"
          />
          <button class="search-btn" @click="handleSearch">🔍</button>
        </div>
      </div>
      <div class="filter-group">
        <label for="timeRange">时间范围</label>
        <select id="timeRange" v-model="selectedTimeRange" class="form-select">
          <option value="today">今日</option>
          <option value="week">本周</option>
          <option value="month">本月</option>
          <option value="quarter">本季度</option>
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
          <option value="other">其他</option>
        </select>
      </div>
    </div>

    <!-- 热销商品卡片流 -->
    <div class="products-container">
      <div class="products-scroll">
        <div 
          v-for="(product, index) in topProducts" 
          :key="product.id" 
          class="product-card"
          :class="{ 'top-3': index < 3 }"
        >
          <!-- 排名图标 -->
          <div class="rank-icon" v-if="index < 3">
            {{ index === 0 ? '🥇' : index === 1 ? '🥈' : '🥉' }}
          </div>

          <!-- 商品图片 -->
          <div class="product-image">
            <img 
              :src="`https://neeko-copilot.bytedance.net/api/text2image?prompt=${encodeURIComponent(product.name + ' product photo, white background')}&size=512x512`" 
              :alt="product.name"
              class="product-img"
            />
          </div>

          <!-- 商品信息 -->
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <div class="product-stats">
              <div class="stat-item">
                <span class="stat-label">销量</span>
                <span class="stat-value sales">{{ product.sales }} 件</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">销售额</span>
                <span class="stat-value amount">¥{{ product.amount.toLocaleString() }}</span>
              </div>
            </div>
            <button class="btn btn-sm btn-primary" @click="viewProductDetail(product.id)">
              查看详情
            </button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="topProducts.length === 0" class="empty-state">
        <div class="empty-icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="10"></circle>
            <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
            <line x1="9" y1="9" x2="9.01" y2="9"></line>
            <line x1="15" y1="9" x2="15.01" y2="9"></line>
          </svg>
        </div>
        <h3>暂无热销商品</h3>
        <p>当前时间范围内没有热销商品数据</p>
      </div>
    </div>

    <!-- 加载更多 -->
    <div v-if="topProducts.length > 0" class="load-more">
      <button class="btn btn-primary" @click="loadMore" :disabled="loading">
        {{ loading ? '加载中...' : '加载更多' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';

// 响应式数据
const searchKeyword = ref('');
const selectedTimeRange = ref('today');
const selectedCategory = ref('all');
const loading = ref(false);

// 模拟数据 - 热销商品
const topProducts = ref([
  {
    id: 1,
    name: '金龙鱼食用油 5L',
    sales: 86,
    amount: 7500,
    category: 'food'
  },
  {
    id: 2,
    name: '伊利纯牛奶 250ml*24',
    sales: 78,
    amount: 4680,
    category: 'drink'
  },
  {
    id: 3,
    name: '汰渍洗衣粉 3kg',
    sales: 65,
    amount: 3250,
    category: 'daily'
  },
  {
    id: 4,
    name: '蓝月亮洗衣液 2kg',
    sales: 58,
    amount: 2900,
    category: 'daily'
  },
  {
    id: 5,
    name: '可口可乐 500ml',
    sales: 120,
    amount: 3000,
    category: 'drink'
  },
  {
    id: 6,
    name: '康师傅方便面 5包装',
    sales: 95,
    amount: 4275,
    category: 'food'
  },
  {
    id: 7,
    name: '农夫山泉矿泉水 550ml',
    sales: 150,
    amount: 2250,
    category: 'drink'
  },
  {
    id: 8,
    name: '舒肤佳香皂 125g',
    sales: 88,
    amount: 1760,
    category: 'daily'
  },
  {
    id: 9,
    name: '佳洁士牙膏 120g',
    sales: 72,
    amount: 2160,
    category: 'daily'
  },
  {
    id: 10,
    name: '清风抽纸 10包装',
    sales: 60,
    amount: 2700,
    category: 'daily'
  }
]);

// 方法
const handleSearch = () => {
  // 搜索功能
  console.log('Searching for:', searchKeyword.value);
};

const viewProductDetail = (productId: number) => {
  // 查看商品详情
  console.log('Viewing product detail:', productId);
};

const loadMore = () => {
  // 加载更多商品
  loading.value = true;
  setTimeout(() => {
    loading.value = false;
    // 这里应该调用API加载更多数据
    console.log('Loading more products...');
  }, 1000);
};

// 生命周期
onMounted(() => {
  // 初始化数据
  console.log('Top selling products mounted');
});
</script>

<style scoped lang="scss">
.top-selling-products-container {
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

/* 搜索与筛选栏 */
.filter-toolbar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #FFFFFF;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

  .search-group {
    flex: 1;

    .search-box {
      position: relative;
      max-width: 400px;

      .form-input {
        width: 100%;
        padding: 10px 40px 10px 12px;
        border: 1px solid #D1D5DB;
        border-radius: 4px;
        font-size: 14px;

        &:focus {
          outline: none;
          border-color: #3B82F6;
          box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
        }
      }

      .search-btn {
        position: absolute;
        right: 8px;
        top: 50%;
        transform: translateY(-50%);
        background: none;
        border: none;
        font-size: 16px;
        cursor: pointer;
        color: #6B7280;

        &:hover {
          color: #3B82F6;
        }
      }
    }
  }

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

/* 热销商品卡片流 */
.products-container {
  margin-bottom: 24px;

  .products-scroll {
    display: flex;
    gap: 20px;
    overflow-x: auto;
    padding-bottom: 16px;
    scrollbar-width: thin;
    scrollbar-color: #E5E7EB #F3F4F6;

    /* 隐藏滚动条但保留功能 */
    &::-webkit-scrollbar {
      height: 6px;
    }

    &::-webkit-scrollbar-track {
      background: #F3F4F6;
      border-radius: 3px;
    }

    &::-webkit-scrollbar-thumb {
      background: #E5E7EB;
      border-radius: 3px;
    }

    &::-webkit-scrollbar-thumb:hover {
      background: #D1D5DB;
    }
  }

  /* 商品卡片 */
  .product-card {
    flex: 0 0 300px;
    height: 180px;
    background-color: #FFFFFF;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    padding: 16px;
    display: flex;
    gap: 16px;
    position: relative;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }

    &.top-3 {
      border: 2px solid #F59E0B;
    }

    /* 排名图标 */
    .rank-icon {
      position: absolute;
      top: -10px;
      right: 16px;
      font-size: 24px;
      z-index: 1;
    }

    /* 商品图片 */
    .product-image {
      flex-shrink: 0;
      width: 100px;
      height: 100px;
      border-radius: 8px;
      overflow: hidden;
      background-color: #F3F4F6;

      .product-img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    /* 商品信息 */
    .product-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: space-between;

      .product-name {
        font-size: 16px;
        font-weight: 600;
        color: #1F2937;
        margin: 0 0 12px 0;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .product-stats {
        margin-bottom: 12px;

        .stat-item {
          display: flex;
          justify-content: space-between;
          margin-bottom: 4px;

          .stat-label {
            font-size: 14px;
            color: #6B7280;
          }

          .stat-value {
            font-size: 14px;
            font-weight: 600;

            &.sales {
              color: #10B981;
            }

            &.amount {
              color: #3B82F6;
            }
          }
        }
      }

      .btn {
        align-self: flex-start;
      }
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
    color: #D1D5DB;
    margin-bottom: 16px;
  }

  h3 {
    font-size: 18px;
    font-weight: 600;
    color: #374151;
    margin: 0 0 8px 0;
  }

  p {
    font-size: 14px;
    color: #6B7280;
    margin: 0;
  }
}

/* 加载更多 */
.load-more {
  display: flex;
  justify-content: center;
  margin-top: 24px;

  .btn {
    padding: 10px 20px;
    border-radius: 4px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;

    &.btn-primary {
      background-color: #3B82F6;
      color: #FFFFFF;
      border: none;

      &:hover {
        background-color: #2563EB;
      }

      &:disabled {
        background-color: #93C5FD;
        cursor: not-allowed;
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .top-selling-products-container {
    padding: 16px;
  }

  .filter-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;

    .search-group {
      width: 100%;

      .search-box {
        max-width: none;
      }
    }

    .filter-group {
      width: 100%;
      justify-content: space-between;
    }
  }

  .product-card {
    flex: 0 0 280px !important;
    height: 160px !important;
  }
}
</style>
