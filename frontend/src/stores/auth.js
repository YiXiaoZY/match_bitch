import { defineStore } from 'pinia';
import { ref } from 'vue';
import { api } from '../api';

export const useAuthStore = defineStore('auth', () => {
  const isAdmin = ref(false);
  const isAuthenticated = ref(false);
  const username = ref(null);

  const checkAuth = async () => {
    try {
      // 尝试使用管理员凭据检查权限
      const basic = btoa('admin:123456');
      const res = await api.get('/auth/check', {
        headers: { Authorization: `Basic ${basic}` }
      });
      isAuthenticated.value = res.data.authenticated || false;
      isAdmin.value = res.data.isAdmin || false;
      username.value = res.data.username || null;
    } catch (error) {
      // 如果认证失败，说明不是管理员
      isAuthenticated.value = false;
      isAdmin.value = false;
      username.value = null;
    }
  };

  return {
    isAdmin,
    isAuthenticated,
    username,
    checkAuth
  };
});

