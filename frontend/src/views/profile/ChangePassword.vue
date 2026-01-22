<template>
  <div class="password-container">
    <div class="password-header">
      <h2>修改密码</h2>
      <p>为了账户安全，请定期修改密码</p>
    </div>
    
    <div class="password-form-card">
      <form @submit.prevent="handleChangePassword" class="password-form">
        <div class="form-group">
          <label for="oldPassword">原密码</label>
          <input
            type="password"
            id="oldPassword"
            v-model="form.oldPassword"
            placeholder="请输入原密码"
            :class="{ 'error': errors.oldPassword }"
            required
          />
          <div v-if="errors.oldPassword" class="error-message">{{ errors.oldPassword }}</div>
        </div>
        
        <div class="form-group">
          <label for="newPassword">新密码</label>
          <input
            type="password"
            id="newPassword"
            v-model="form.newPassword"
            placeholder="请输入新密码"
            :class="{ 'error': errors.newPassword }"
            required
          />
          <div v-if="errors.newPassword" class="error-message">{{ errors.newPassword }}</div>
          <div class="password-hint">
            密码长度至少8位，包含字母和数字
          </div>
        </div>
        
        <div class="form-group">
          <label for="confirmPassword">确认新密码</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="form.confirmPassword"
            placeholder="请再次输入新密码"
            :class="{ 'error': errors.confirmPassword }"
            required
          />
          <div v-if="errors.confirmPassword" class="error-message">{{ errors.confirmPassword }}</div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="cancel-btn" @click="goBack">取消</button>
          <button type="submit" class="submit-btn" :disabled="loading">
            <span v-if="loading">修改中...</span>
            <span v-else>确认修改</span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'

interface FormData {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

interface ErrorData {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

const router = useRouter()
const loading = ref(false)
const form = reactive<FormData>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const errors = reactive<ErrorData>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 表单验证
const validateForm = (): boolean => {
  let isValid = true
  
  // 重置错误信息
  Object.keys(errors).forEach(key => {
    errors[key as keyof ErrorData] = ''
  })
  
  // 验证原密码
  if (!form.oldPassword) {
    errors.oldPassword = '请输入原密码'
    isValid = false
  }
  
  // 验证新密码
  if (!form.newPassword) {
    errors.newPassword = '请输入新密码'
    isValid = false
  } else if (form.newPassword.length < 8) {
    errors.newPassword = '新密码长度至少8位'
    isValid = false
  } else if (!/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/.test(form.newPassword)) {
    errors.newPassword = '新密码必须包含字母和数字'
    isValid = false
  }
  
  // 验证确认密码
  if (!form.confirmPassword) {
    errors.confirmPassword = '请确认新密码'
    isValid = false
  } else if (form.newPassword !== form.confirmPassword) {
    errors.confirmPassword = '两次输入的密码不一致'
    isValid = false
  }
  
  return isValid
}

// 处理修改密码
const handleChangePassword = async () => {
  if (!validateForm()) {
    return
  }
  
  loading.value = true
  
  try {
    const token = localStorage.getItem('token')
    
    if (!token) {
      throw new Error('请先登录')
    }
    
    const response = await fetch('http://localhost:8081/api/auth/change-password', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        oldPassword: form.oldPassword,
        newPassword: form.newPassword
      })
    })
    
    if (!response.ok) {
      const errorData = await response.json()
      throw new Error(errorData.message || '修改密码失败')
    }
    
    // 修改成功
    alert('密码修改成功，请重新登录')
    
    // 清除本地存储并跳转到登录页
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  } catch (error) {
    alert((error as Error).message)
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.password-container {
  min-height: 100vh;
  background-color: #F9FAFB;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.password-header {
  h2 {
    font-size: 20px;
    font-weight: 600;
    color: #1F2937;
    margin-bottom: 8px;
  }
  
  p {
    font-size: 14px;
    color: #6B7280;
  }
}

.password-form-card {
  background-color: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 32px;
  max-width: 500px;
  width: 100%;
  align-self: flex-start;
}

.password-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  label {
    font-size: 14px;
    font-weight: 500;
    color: #374151;
  }
  
  input {
    padding: 12px 16px;
    border: 1px solid #D1D5DB;
    border-radius: 8px;
    font-size: 14px;
    transition: all 0.2s ease;
    
    &:focus {
      outline: none;
      border-color: #3B82F6;
      box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
    }
    
    &.error {
      border-color: #EF4444;
    }
  }
  
  .error-message {
    font-size: 12px;
    color: #EF4444;
  }
  
  .password-hint {
    font-size: 12px;
    color: #6B7280;
    margin-top: 4px;
  }
}

.form-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  
  button {
    flex: 1;
    padding: 12px 24px;
    border-radius: 8px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }
  }
  
  .cancel-btn {
    background-color: #FFFFFF;
    border: 1px solid #D1D5DB;
    color: #6B7280;
    
    &:hover:not(:disabled) {
      background-color: #F3F4F6;
    }
  }
  
  .submit-btn {
    background-color: #3B82F6;
    border: none;
    color: #FFFFFF;
    
    &:hover:not(:disabled) {
      background-color: #2563EB;
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .password-container {
    padding: 16px;
  }
  
  .password-form-card {
    padding: 24px;
  }
  
  .form-actions {
    flex-direction: column;
  }
}
</style>