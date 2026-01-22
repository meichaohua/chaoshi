<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 左侧品牌展示区域 -->
      <div class="left-panel">
        <div class="brand-content">
          <div class="text-content">
            <h1 class="main-title">商品管理系统</h1>
            <p class="subtitle">高效管理，轻松运营</p>
          </div>
          <div class="logo-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#3B82F6" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="9" cy="21" r="1"></circle>
              <circle cx="20" cy="21" r="1"></circle>
              <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
            </svg>
          </div>
        </div>
      </div>

      <!-- 中间分隔区域 -->
      <div class="middle-panel">
        <div class="system-info">
          <p class="system-desc">连接业务全流程，提升运营效率</p>
        </div>
      </div>

      <!-- 右侧登录表单区域 -->
      <div class="right-panel">
        <div class="login-card">
          <div class="card-header">
            <h2 class="card-title">欢迎回来</h2>
            <p class="card-subtitle">请使用您的员工账户登录</p>
          </div>

          <form @submit.prevent="handleLogin" class="login-form">
            <div class="form-group">
              <label for="username" class="form-label">员工账号</label>
              <input
                type="text"
                id="username"
                v-model="username"
                placeholder="请输入用户名或工号"
                :class="['form-input', errors.username ? 'form-input-error' : '']"
              />
              <p v-if="errors.username" class="error-message">{{ errors.username }}</p>
            </div>

            <div class="form-group">
              <label for="password" class="form-label">密码</label>
              <div class="password-input-wrapper">
                <input
                  :type="showPassword ? 'text' : 'password'"
                  id="password"
                  v-model="password"
                  placeholder="请输入密码"
                  :class="['form-input', 'password-input', errors.password ? 'form-input-error' : '']"
                />
                <button
                  type="button"
                  @click="togglePasswordVisibility"
                  class="password-toggle-btn"
                >
                  <svg
                    v-if="showPassword"
                    xmlns="http://www.w3.org/2000/svg"
                    width="18"
                    height="18"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  >
                    <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path>
                    <line x1="1" y1="1" x2="23" y2="23"></line>
                  </svg>
                  <svg
                    v-else
                    xmlns="http://www.w3.org/2000/svg"
                    width="18"
                    height="18"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  >
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                    <circle cx="12" cy="12" r="3"></circle>
                  </svg>
                </button>
              </div>
              <p v-if="errors.password" class="error-message">{{ errors.password }}</p>
            </div>

            <div class="form-options">
              <div class="remember-me">
                <input type="checkbox" id="rememberMe" v-model="rememberMe" />
                <label for="rememberMe">记住我</label>
              </div>
              <a href="#" class="forgot-password">忘记密码？</a>
            </div>

            <button type="submit" class="login-button" :disabled="isLoading">
              <span v-if="isLoading" class="loading-spinner"></span>
              <span v-else>登录</span>
            </button>
          </form>

          <div class="footer-text">
            <p>首次使用？<a href="#" class="contact-admin">请联系管理员开通账户</a></p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '@/utils/api'; // 导入API配置

const router = useRouter();
const username = ref('');
const password = ref('');
const showPassword = ref(false);
const rememberMe = ref(false);
const isLoading = ref(false);
const errors = ref({ username: '', password: '' });

const togglePasswordVisibility = () => {
  showPassword.value = !showPassword.value;
};

const validateForm = () => {
  let isValid = true;
  errors.value = { username: '', password: '' };
  
  if (!username.value.trim()) {
    errors.value.username = '请输入员工账号';
    isValid = false;
  }
  
  if (!password.value.trim()) {
    errors.value.password = '请输入密码';
    isValid = false;
  }
  
  return isValid;
};

const handleLogin = async () => {
  if (!validateForm()) return;
  
  try {
    isLoading.value = true;
    // 使用API配置进行请求
    const response = await api.post('/auth/login', {
      username: username.value,
      password: password.value,
    });

    if (response.status === 200) {
      const data = response.data;
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data.user));
      
      router.push('/');
    } else {
      const errorData = response.data || {message: '登录失败，请检查用户名和密码'};
      alert(errorData.message || '登录失败，请检查用户名和密码');
    }
  } catch (error: any) {
    console.error('登录错误:', error);
    if (error.response) {
      // 服务器响应了错误状态码
      const errorData = error.response.data || {message: '登录失败，请检查用户名和密码'};
      alert(errorData.message || '登录失败，请检查用户名和密码');
    } else if (error.request) {
      // 请求发出但没有收到响应
      alert('网络错误，请检查网络连接');
    } else {
      // 其他错误
      alert('发生未知错误，请稍后重试');
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  width: 100%;
  font-family: 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.login-container {
  min-height: 100vh;
  height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f8fafc;
  overflow: hidden;
  padding: 20px; /* 添加全局内边距 */
}

.login-wrapper {
  display: flex;
  width: 100%;
  height: 100%;
  max-width: 1200px; /* 限制最大宽度 */
  max-height: 800px; /* 限制最大高度 */
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  border-radius: 20px;
  overflow: hidden;
  background-color: white;
  animation: fadeIn 0.8s ease-out;
}

.left-panel {
  width: 40%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px 40px; /* 增加内边距 */
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  background-size: 200% 200%;
  animation: gradientShift 8s ease infinite, slideInLeft 0.8s ease-out;
}

.middle-panel {
  width: 5%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  background-color: #f1f5f9;
  animation: fadeIn 1s ease-out 0.3s both;
}

.right-panel {
  width: 55%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 40px; /* 增加内边距 */
  background-color: white;
  animation: slideInRight 0.8s ease-out;
}

.brand-content {
  text-align: center;
  max-width: 80%;
  animation: fadeIn 1s ease-out 0.5s both;
}

.text-content {
  margin-bottom: 30px;
}

.logo-icon {
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

.logo-icon svg {
  width: 64px;
  height: 64px;
  stroke: white;
  fill: rgba(255, 255, 255, 0.1);
}

.main-title {
  font-size: 2.5rem;
  font-weight: bold;
  margin: 0 0 16px 0;
  font-family: 'Microsoft YaHei', sans-serif;
  line-height: 1.2;
  color: black; /* 将标题文字改为黑色 */
}

.subtitle {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
  font-family: 'Microsoft YaHei', sans-serif;
  line-height: 1.4;
}

.vertical-line {
  width: 2px;
  height: 60%;
  background: linear-gradient(to bottom, transparent, #cbd5e1, transparent);
  margin-bottom: 10px; /* 减少底部边距 */
  animation: fadeIn 1.2s ease-out 0.8s both;
}

.system-info {
  writing-mode: vertical-rl;
  text-align: center;
  padding: 20px 15px; /* 增加内边距，确保左右间隙一致 */
  margin: 20px 0; /* 上下增加外边距 */
  border-radius: 10px;
  background-color: white;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  gap: 15px; /* 增加文字间隙 */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  animation: fadeIn 1.2s ease-out 1s both;
}

.system-title {
  font-size: 16px;
  font-weight: bold;
  color: #1e293b;
  margin: 0;
  letter-spacing: 8px; /* 增加垂直文字间隙 */
  font-family: 'Microsoft YaHei', sans-serif;
}

.system-desc {
  font-size: 11px;
  color: #64748b;
  margin: 0;
  letter-spacing: 5px; /* 增加垂直文字间隙 */
  font-family: 'Microsoft YaHei', sans-serif;
}

.system-info:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
}

.login-card {
  width: 100%;
  max-width: 420px;
  padding: 40px 50px; /* 左右内边距改为50px，确保左右间隙一致 */
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
  transition: box-shadow 0.3s ease, transform 0.3s ease;
  animation: fadeIn 1s ease-out 0.8s both;
}

.login-card:hover {
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.08);
  transform: translateY(-5px);
}

.card-header {
  margin-bottom: 32px;
  text-align: center;
  animation: fadeIn 1s ease-out 1s both;
}

.card-title {
  font-size: 2rem;
  font-weight: bold;
  color: #1e293b;
  margin: 0 0 12px 0;
  font-family: 'Microsoft YaHei', sans-serif;
  animation: fadeIn 1s ease-out 1.1s both;
}

.card-subtitle {
  font-size: 1rem;
  color: #64748b;
  margin: 0;
  font-family: 'Microsoft YaHei', sans-serif;
  animation: fadeIn 1s ease-out 1.2s both;
}

.form-group {
  margin-bottom: 24px;
  animation: fadeIn 1s ease-out 1.3s both;
}

.form-label {
  display: block;
  font-size: 0.95rem;
  font-weight: 600;
  color: #334155;
  margin-bottom: 10px;
  font-family: 'Microsoft YaHei', sans-serif;
  transition: all 0.3s ease;
}

.form-label:hover {
  color: #2563eb;
  transform: translateX(5px);
}

.form-input {
  width: 100%;
  height: 48px;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  padding: 0 18px;
  font-size: 1rem;
  transition: all 0.3s ease, border-color 0.3s ease, box-shadow 0.3s ease;
  background-color: #f8fafc;
  color: #1e293b;
  animation: fadeIn 1s ease-out 1.4s both;
}

.form-input:focus {
  outline: none;
  border-color: #3b82f6;
  background-color: white;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
  transform: translateY(-2px);
}

.form-input:hover {
  border-color: #cbd5e1;
  background-color: white;
}

.password-input-wrapper {
  position: relative;
  width: 100%;
}

.password-input {
  padding-right: 50px;
}

.password-toggle-btn {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  color: #64748b;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
  border-radius: 6px;
  transition: all 0.2s ease, transform 0.2s ease;
}

.password-toggle-btn:hover {
  background-color: #f1f5f9;
  color: #3b82f6;
  transform: translateY(-50%) scale(1.1);
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  font-size: 0.9rem;
  animation: fadeIn 1s ease-out 1.5s both;
}

.remember-me input[type="checkbox"] {
  width: 18px;
  height: 18px;
  border: 2px solid #e2e8f0;
  border-radius: 4px;
  accent-color: #3b82f6;
  cursor: pointer;
  transition: all 0.3s ease;
}

.remember-me input[type="checkbox"]:hover {
  transform: scale(1.1);
}

.forgot-password {
  color: #3b82f6;
  text-decoration: none;
  font-family: 'Microsoft YaHei', sans-serif;
  font-weight: 500;
  transition: all 0.2s ease, transform 0.2s ease;
}

.forgot-password:hover {
  text-decoration: underline;
  color: #2563eb;
  transform: translateX(3px);
}

.login-button {
  width: 100%;
  height: 50px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease, transform 0.3s ease, box-shadow 0.3s ease;
  font-family: 'Microsoft YaHei', sans-serif;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
  animation: fadeIn 1s ease-out 1.6s both;
  background-size: 200% 200%;
  animation: fadeIn 1s ease-out 1.6s both, gradientShift 4s ease infinite;
}

.login-button:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
  transform: translateY(-2px);
  background-position: 100% 100%;
}

.login-button:active {
  transform: translateY(0);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.footer-text {
  text-align: center;
  font-size: 0.9rem;
  color: #94a3b8;
  font-family: 'Microsoft YaHei', sans-serif;
  animation: fadeIn 1s ease-out 1.7s both;
}

.contact-admin {
  color: #3b82f6;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
  transition: all 0.2s ease, transform 0.2s ease;
}

.contact-admin:hover {
  text-decoration: underline;
  color: #2563eb;
  transform: translateX(3px);
}

.form-input-error {
  border-color: #ef4444 !important;
  background-color: #fef2f2 !important;
}

.form-input-error:focus {
  border-color: #ef4444 !important;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.1) !important;
}

.error-message {
  color: #ef4444;
  font-size: 0.85rem;
  margin-top: 8px;
  margin-left: 4px;
  font-family: 'Microsoft YaHei', sans-serif;
}

.login-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  border-top-color: white;
  animation: spin 1s ease-in-out infinite;
  margin-right: 8px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1200px) {
  .left-panel {
    width: 35%;
  }
  
  .middle-panel {
    width: 7%;
  }
  
  .right-panel {
    width: 58%;
  }
  
  .main-title {
    font-size: 2rem;
  }
  
  .subtitle {
    font-size: 1rem;
  }
}

@media (max-width: 992px) {
  .system-info {
    writing-mode: horizontal-tb;
    padding: 15px;
  }
  
  .system-title {
    font-size: 16px;
    margin: 0 0 5px 0;
  }
  
  .system-desc {
    font-size: 11px;
  }
  
  .login-card {
    padding: 30px;
  }
}

@media (max-width: 768px) {
  .login-wrapper {
    flex-direction: column;
  }
  
  .left-panel {
    width: 100%;
    height: 30%;
    padding: 30px 20px;
  }
  
  .middle-panel {
    width: 100%;
    height: 10%;
    flex-direction: row;
    padding: 0 20px;
  }
  
  .right-panel {
    width: 100%;
    height: 60%;
    padding: 20px;
  }
  
  .brand-content {
    text-align: center;
    max-width: 80%;
    animation: fadeIn 1s ease-out 0.5s both;
  }
  
  .text-content {
    margin-bottom: 30px;
  }
  
  .logo-icon {
    margin-bottom: 20px;
    animation: float 3s ease-in-out infinite;
  }
  
  .logo-icon svg {
    width: 64px;
    height: 64px;
    stroke: white;
    fill: rgba(255, 255, 255, 0.1);
  }
  
  .main-title {
    font-size: 2.5rem;
    font-weight: bold;
    margin: 0 0 16px 0;
    font-family: 'Microsoft YaHei', sans-serif;
    line-height: 1.2;
    color: black; /* 将标题文字改为黑色 */
  }
  
  .subtitle {
    font-size: 1.1rem;
    color: rgba(255, 255, 255, 0.9);
    margin: 0;
    font-family: 'Microsoft YaHei', sans-serif;
    line-height: 1.4;
  }
  
  .middle-panel {
    width: 5%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    position: relative;
    background-color: #f1f5f9;
    animation: fadeIn 1s ease-out 0.3s both;
  }
  
  .system-info {
    writing-mode: vertical-rl;
    text-align: center;
    padding: 20px 15px; /* 增加内边距，确保左右间隙一致 */
    margin: 20px 0; /* 上下增加外边距 */
    border-radius: 10px;
    background-color: white;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
    gap: 15px; /* 增加文字间隙 */
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
    animation: fadeIn 1.2s ease-out 1s both;
  }
  
  .system-title {
    font-size: 16px;
    font-weight: bold;
    color: #1e293b;
    margin: 0;
    letter-spacing: 8px; /* 增加垂直文字间隙 */
    font-family: 'Microsoft YaHei', sans-serif;
  }
  
  .system-desc {
    font-size: 11px;
    color: #64748b;
    margin: 0;
    letter-spacing: 5px; /* 增加垂直文字间隙 */
    font-family: 'Microsoft YaHei', sans-serif;
  }
  
  .system-info:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
  }
  
  .login-card {
    max-width: 100%;
    padding: 30px 20px;
  }
}

@media (max-width: 576px) {
  .left-panel {
    padding: 20px 15px;
    height: 25%;
  }
  
  .middle-panel {
    height: 10%;
    padding: 0 15px;
  }
  
  .right-panel {
    padding: 15px;
    height: 65%;
  }
  
  .main-title {
    font-size: 1.25rem;
  }
  
  .subtitle {
    font-size: 0.8rem;
  }
  
  .vertical-line {
    width: 50%;
  }
  
  .system-info {
    padding: 10px;
  }
  
  .system-title {
    font-size: 14px;
  }
  
  .card-header {
    margin-bottom: 25px;
  }
  
  .card-title {
    font-size: 1.5rem;
  }
  
  .form-group {
    margin-bottom: 20px;
  }
  
  .login-button {
    height: 46px;
    font-size: 1rem;
  }
}
</style>