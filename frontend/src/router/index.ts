import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import Login from '../views/Login.vue'
import { isAuthenticated } from '@/utils/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },
    {
      path: '/products',
      name: 'products',
      component: () => import('../views/ProductManager.vue'),
      children: [
        {
          path: 'list',
          name: 'productList',
          component: () => import('../views/product/ProductList.vue'),
        },
        {
          path: 'categories',
          name: 'categoryManagement',
          component: () => import('../views/product/CategoryManagement.vue'),
        },
        {
          path: 'inventory',
          name: 'inventoryWarning',
          component: () => import('../views/product/InventoryWarning.vue'),
        },
        {
          path: '',
          redirect: 'list',
        },
      ],
    },
    {
      path: '/orders',
      name: 'orders',
      component: () => import('../views/OrderManager.vue'),
      children: [
        {
          path: 'sales',
          name: 'salesOrders',
          component: () => import('../views/order/SalesOrders.vue'),
        },
        {
          path: 'returns',
          name: 'returnRecords',
          component: () => import('../views/order/ReturnRecords.vue'),
        },
        {
          path: '',
          redirect: 'sales',
        },
      ],
    },
    {
      path: '/employees',
      name: 'employees',
      component: () => import('../views/EmployeeManager.vue'),
      children: [
        {
          path: 'list',
          name: 'employeeList',
          component: () => import('../views/employee/EmployeeList.vue'),
        },
        {
          path: 'roles',
          name: 'rolePermission',
          component: () => import('../views/employee/RolePermission.vue'),
        },
        {
          path: '',
          redirect: 'list',
        },
      ],
    },
    {
      path: '/analytics',
      name: 'analytics',
      component: () => import('../views/AnalyticsManager.vue'),
      children: [
        {
          path: 'sales-daily',
          name: 'salesDailyReport',
          component: () => import('../views/analytics/SalesDailyReport.vue'),
        },
        {
          path: 'top-selling',
          name: 'topSellingProducts',
          component: () => import('../views/analytics/TopSellingProducts.vue'),
        },
        {
          path: 'inventory',
          name: 'inventoryAnalysis',
          component: () => import('../views/analytics/InventoryAnalysis.vue'),
        },
        {
          path: '',
          redirect: 'sales-daily',
        },
      ],
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('../views/SettingsManager.vue'),
      children: [
        {
          path: 'store',
          name: 'storeInformation',
          component: () => import('../views/settings/StoreInformation.vue'),
        },
        {
          path: 'payment',
          name: 'paymentSettings',
          component: () => import('../views/settings/PaymentSettings.vue'),
        },
        {
          path: 'logs',
          name: 'operationLogs',
          component: () => import('../views/settings/OperationLogs.vue'),
        },
        {
          path: '',
          redirect: 'store',
        },
      ],
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/profile/Profile.vue')
    },
    {
      path: '/profile/change-password',
      name: 'changePassword',
      component: () => import('../views/profile/ChangePassword.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: Login,
    },
    // 新增页面路由
    {
      path: '/inventory',
      name: 'inventory',
      component: () => import('../views/inventory/Index.vue')
    },
    {
      path: '/new-orders',
      name: 'newOrders',
      component: () => import('../views/orders/Index.vue')
    },
    {
      path: '/new-employees',
      name: 'newEmployees',
      component: () => import('../views/employees/Index.vue')
    },
    {
      path: '/reports',
      name: 'reports',
      component: () => import('../views/reports/Index.vue')
    },
    {
      path: '/inventory-query',
      name: 'inventoryQuery',
      component: () => import('../views/inventory-query/Index.vue')
    },
    {
      path: '/customers',
      name: 'customers',
      component: () => import('../views/customers/Index.vue')
    },
    {
      path: '/suppliers',
      name: 'suppliers',
      component: () => import('../views/suppliers/Index.vue')
    },
    {
      path: '/new-settings',
      name: 'newSettings',
      component: () => import('../views/settings/Index.vue')
    },
  ],
})

// 添加路由守卫
router.beforeEach((to, from, next) => {
  // 如果用户已登录且访问登录页，则重定向到商品管理页
  if (to.path === '/login' && isAuthenticated()) {
    next('/products')
  }
  // 如果用户未登录且访问受保护的页面，则重定向到登录页
  else if (to.path !== '/login' && !isAuthenticated()) {
    next('/login')
  }
  // 否则正常导航
  else {
    next()
  }
})

export default router