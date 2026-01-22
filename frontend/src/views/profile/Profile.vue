<template>
  <div class="profile-container">
    <div class="profile-header">
      <h2>个人中心</h2>
      <p>管理您的账户信息</p>
    </div>
    
    <div class="profile-content">
      <!-- 左侧信息区域 -->
      <div class="profile-left">
        <!-- 用户信息卡片 -->
        <div class="profile-card user-card">
          <div class="card-header">
            <h3>用户信息</h3>
          </div>
          <div class="card-body">
            <div class="user-info">
              <div class="user-avatar-large">
                {{ (currentUser?.realName || currentUser?.username || 'U').charAt(0).toUpperCase() }}
              </div>
              <div class="user-details">
                <div class="detail-item">
                  <span class="label">用户名：</span>
                  <span class="value">{{ currentUser?.username }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">姓名：</span>
                  <span class="value">{{ currentUser?.realName || '未设置' }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">角色：</span>
                  <span class="value">{{ currentUser?.role || '普通用户' }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">最后登录：</span>
                  <span class="value">{{ lastLoginTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 账户安全卡片 -->
        <div class="profile-card security-card">
          <div class="card-header">
            <h3>账户安全</h3>
            <div class="security-score">
              <span class="score-label">安全评分</span>
              <span class="score-value">{{ securityScore }}/100</span>
            </div>
          </div>
          <div class="card-body">
            <div class="security-items">
              <div class="security-item">
                <div class="item-info">
                  <div class="item-title">修改密码</div>
                  <div class="item-desc">定期修改密码，保护账户安全</div>
                </div>
                <button class="action-btn" @click="navigateToChangePassword">
                  修改
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="9 18 15 12 9 6"></polyline>
                  </svg>
                </button>
              </div>
              
              <div class="security-item">
                <div class="item-info">
                  <div class="item-title">绑定邮箱</div>
                  <div class="item-desc">绑定邮箱以接收重要通知</div>
                </div>
                <div class="item-status">
                  <span class="status-badge" :class="{ 'enabled': false }">
                    {{ false ? '已绑定' : '未绑定' }}
                  </span>
                </div>
              </div>
              
              <div class="security-item">
                <div class="item-info">
                  <div class="item-title">绑定手机</div>
                  <div class="item-desc">绑定手机以增强账户安全</div>
                </div>
                <div class="item-status">
                  <span class="status-badge" :class="{ 'enabled': false }">
                    {{ false ? '已绑定' : '未绑定' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧信息区域 -->
      <div class="profile-right">
        <!-- 最近登录记录卡片 -->
        <div class="profile-card login-card">
          <div class="card-header">
            <h3>最近登录记录</h3>
            <button class="view-all-btn">查看全部</button>
          </div>
          <div class="card-body">
            <div class="login-records">
              <div class="login-record" v-for="record in loginRecords" :key="record.id">
                <div class="record-time">{{ record.time }}</div>
                <div class="record-info">
                  <div class="record-ip">{{ record.ip }}</div>
                  <div class="record-device">{{ record.device }}</div>
                </div>
                <div class="record-status" :class="{ 'success': record.status }">
                  {{ record.status ? '成功' : '失败' }}
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 系统通知卡片 -->
        <div class="profile-card notification-card">
          <div class="card-header">
            <h3>系统通知</h3>
            <span class="notification-badge">{{ notifications.length }}</span>
          </div>
          <div class="card-body">
            <div class="notifications">
              <div class="notification-item" v-for="notification in notifications" :key="notification.id">
                <div class="notification-icon" :class="notification.type">
                  <svg v-if="notification.type === 'info'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"></circle>
                    <line x1="12" y1="16" x2="12" y2="12"></line>
                    <line x1="12" y1="8" x2="12.01" y2="8"></line>
                  </svg>
                  <svg v-else-if="notification.type === 'warning'" xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
                    <line x1="12" y1="9" x2="12" y2="13"></line>
                    <line x1="12" y1="17" x2="12.01" y2="17"></line>
                  </svg>
                  <svg v-else xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                    <polyline points="22 4 12 14.01 9 11.01"></polyline>
                  </svg>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ notification.title }}</div>
                  <div class="notification-desc">{{ notification.description }}</div>
                  <div class="notification-time">{{ notification.time }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'

interface User {
  id: number
  username: string
  realName: string
  role: string
}

interface LoginRecord {
  id: number
  time: string
  ip: string
  device: string
  status: boolean
}

interface Notification {
  id: number
  title: string
  description: string
  time: string
  type: 'info' | 'warning' | 'success'
}

const router = useRouter()
const currentUser = ref<User | null>(null)
const loginRecords = ref<LoginRecord[]>([
  {
    id: 1,
    time: '2026-01-20 10:30:45',
    ip: '192.168.1.100',
    device: 'Chrome on Windows',
    status: true
  },
  {
    id: 2,
    time: '2026-01-19 15:20:33',
    ip: '192.168.1.100',
    device: 'Firefox on Windows',
    status: true
  },
  {
    id: 3,
    time: '2026-01-18 09:15:22',
    ip: '192.168.1.101',
    device: 'Safari on Mac',
    status: false
  }
])

const notifications = ref<Notification[]>([
  {
    id: 1,
    title: '系统更新通知',
    description: '系统已于2026-01-19进行了安全更新，修复了部分已知问题',
    time: '2026-01-19 10:00',
    type: 'info'
  },
  {
    id: 2,
    title: '密码即将过期',
    description: '您的密码将在7天后过期，请及时修改',
    time: '2026-01-18 16:30',
    type: 'warning'
  },
  {
    id: 3,
    title: '登录异常提醒',
    description: '检测到您的账户在新设备上登录，如非本人操作请及时修改密码',
    time: '2026-01-17 08:45',
    type: 'warning'
  }
])

const lastLoginTime = computed(() => {
  return loginRecords.value[0]?.time || '未知'
})

const securityScore = computed(() => {
  // 简单计算安全评分
  let score = 60
  // 密码修改状态
  score += 20
  // 邮箱绑定状态
  score += 0
  // 手机绑定状态
  score += 0
  return score
})

// 获取当前用户信息
const fetchCurrentUser = async () => {
  const token = localStorage.getItem('token')
  
  if (!token) {
    router.push('/login')
    return
  }
  
  try {
    const response = await fetch('http://localhost:8081/api/auth/me', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const userData = await response.json()
      currentUser.value = userData
    } else {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
}

// 导航到修改密码页面
const navigateToChangePassword = () => {
  router.push('/profile/change-password')
}

onMounted(() => {
  fetchCurrentUser()
})
</script>

<style scoped lang="scss">
.profile-container {
  min-height: 100vh;
  background-color: #F9FAFB;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-header {
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: #1F2937;
    margin-bottom: 8px;
  }
  
  p {
    font-size: 14px;
    color: #6B7280;
  }
}

.profile-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
}

.profile-left {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-right {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-card {
  background-color: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 4px 16px rgba(0,0,0,0.12);
    transform: translateY(-2px);
  }
  
  .card-header {
    padding: 20px 24px;
    border-bottom: 1px solid #E5E7EB;
    background-color: #F9FAFB;
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1F2937;
      margin: 0;
    }
  }
  
  .card-body {
    padding: 24px;
  }
}

// 用户卡片
.user-card {
  .user-info {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .user-avatar-large {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
      color: #FFFFFF;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 40px;
      font-weight: 600;
      box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
    }
    
    .user-details {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .detail-item {
        display: flex;
        align-items: center;
        
        .label {
          font-size: 14px;
          color: #6B7280;
          width: 90px;
          font-weight: 500;
        }
        
        .value {
          font-size: 14px;
          color: #374151;
          font-weight: 500;
        }
      }
    }
  }
}

// 安全卡片
.security-card {
  .security-score {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .score-label {
      font-size: 12px;
      color: #6B7280;
    }
    
    .score-value {
      font-size: 14px;
      font-weight: 600;
      color: #3B82F6;
      padding: 2px 8px;
      background-color: #EFF6FF;
      border-radius: 12px;
    }
  }
  
  .security-items {
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .security-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16px 0;
      border-bottom: 1px solid #F3F4F6;
      
      &:last-child {
        border-bottom: none;
      }
      
      .item-info {
        flex: 1;
        
        .item-title {
          font-size: 14px;
          font-weight: 500;
          color: #374151;
          margin-bottom: 4px;
        }
        
        .item-desc {
          font-size: 12px;
          color: #6B7280;
        }
      }
      
      .action-btn {
        display: flex;
        align-items: center;
        gap: 6px;
        padding: 8px 16px;
        background-color: #3B82F6;
        border: none;
        border-radius: 6px;
        font-size: 13px;
        color: #FFFFFF;
        cursor: pointer;
        transition: all 0.2s ease;
        
        &:hover {
          background-color: #2563EB;
          transform: translateY(-1px);
        }
      }
      
      .item-status {
        .status-badge {
          padding: 4px 12px;
          border-radius: 12px;
          font-size: 12px;
          font-weight: 500;
          background-color: #F3F4F6;
          color: #6B7280;
          
          &.enabled {
            background-color: #DCFCE7;
            color: #16A34A;
          }
        }
      }
    }
  }
}

// 登录记录卡片
.login-card {
  .view-all-btn {
    font-size: 12px;
    color: #3B82F6;
    background: none;
    border: none;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 4px;
    transition: all 0.2s ease;
    
    &:hover {
      background-color: #EFF6FF;
    }
  }
  
  .login-records {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .login-record {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px;
      background-color: #F9FAFB;
      border-radius: 8px;
      border-left: 3px solid #E5E7EB;
      transition: all 0.2s ease;
      
      &:hover {
        background-color: #F3F4F6;
        border-left-color: #3B82F6;
      }
      
      .record-time {
        font-size: 12px;
        color: #6B7280;
        width: 120px;
        font-weight: 500;
      }
      
      .record-info {
        flex: 1;
        
        .record-ip {
          font-size: 13px;
          color: #374151;
          margin-bottom: 4px;
        }
        
        .record-device {
          font-size: 12px;
          color: #6B7280;
        }
      }
      
      .record-status {
        font-size: 12px;
        font-weight: 500;
        padding: 4px 12px;
        border-radius: 12px;
        background-color: #FEE2E2;
        color: #DC2626;
        
        &.success {
          background-color: #DCFCE7;
          color: #16A34A;
        }
      }
    }
  }
}

// 通知卡片
.notification-card {
  .notification-badge {
    padding: 2px 8px;
    background-color: #EF4444;
    color: #FFFFFF;
    border-radius: 10px;
    font-size: 12px;
    font-weight: 600;
  }
  
  .notifications {
    display: flex;
    flex-direction: column;
    gap: 16px;
    
    .notification-item {
      display: flex;
      align-items: flex-start;
      gap: 12px;
      padding: 16px;
      background-color: #F9FAFB;
      border-radius: 8px;
      border-left: 3px solid #E5E7EB;
      
      .notification-icon {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        
        &.info {
          background-color: #EFF6FF;
          color: #3B82F6;
        }
        
        &.warning {
          background-color: #FEF3C7;
          color: #F59E0B;
        }
        
        &.success {
          background-color: #DCFCE7;
          color: #16A34A;
        }
      }
      
      .notification-content {
        flex: 1;
        
        .notification-title {
          font-size: 14px;
          font-weight: 500;
          color: #374151;
          margin-bottom: 4px;
        }
        
        .notification-desc {
          font-size: 12px;
          color: #6B7280;
          margin-bottom: 8px;
          line-height: 1.4;
        }
        
        .notification-time {
          font-size: 11px;
          color: #9CA3AF;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .profile-content {
    grid-template-columns: 1fr;
  }
  
  .profile-left,
  .profile-right {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .profile-container {
    padding: 16px;
  }
  
  .profile-header h2 {
    font-size: 20px;
  }
  
  .profile-card .card-header {
    padding: 16px 20px;
  }
  
  .profile-card .card-body {
    padding: 20px;
  }
  
  .user-info {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .security-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    
    .action-btn {
      align-self: flex-end;
    }
  }
  
  .login-record {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    text-align: left;
  }
  
  .notification-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>