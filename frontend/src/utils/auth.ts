// 认证相关的工具函数

// 检查用户是否已登录
export const isAuthenticated = (): boolean => {
  const token = localStorage.getItem('token');
  return !!token; // 返回布尔值，如果token存在则返回true
};

// 获取当前用户信息
export const getCurrentUser = () => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    try {
      return JSON.parse(userStr);
    } catch (e) {
      console.error('解析用户信息失败:', e);
      return null;
    }
  }
  return null;
};

// 登出
export const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
};