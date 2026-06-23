<template>
  <div class="login-page">
    <div class="glass-card">
      <div class="login-header">
        <h2>健康打卡管理系统</h2>
        <p>记录每一天，遇见更好的自己</p>
      </div>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" type="text" class="form-control" placeholder="请输入用户名" required autocomplete="username">
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" class="form-control" placeholder="请输入密码" required autocomplete="current-password">
        </div>
        <button type="submit" class="btn btn-primary btn-block btn-lg" :disabled="loading">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>
      <p class="login-footer">还没有账号？<router-link to="/register">立即注册</router-link></p>
      <p style="text-align:center;margin-top:12px;font-size:12px;color:var(--text-muted);">
        管理员: admin / admin123 | 测试: test / test123
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await login(form)
    if (res.data?.token) {
      localStorage.setItem('token', res.data.token)
    }
    ElMessage.success('登录成功')
    setTimeout(() => {
      router.push(res.data?.role === 'ADMIN' ? '/admin/stats' : '/home')
    }, 500)
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-hero);
  padding: 20px;
}
.glass-card {
  background: var(--bg-card);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  border-radius: var(--radius-2xl);
  padding: 44px 38px;
  box-shadow: var(--shadow-xl);
  border: var(--border-glass);
  position: relative;
  overflow: hidden;
  max-width: 460px;
  width: 100%;
}
.glass-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--gradient-primary);
}
.login-header {
  text-align: center;
  margin-bottom: 30px;
}
.login-header h2 {
  font-size: 1.7rem;
  font-weight: 800;
  margin-bottom: 6px;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.login-header p {
  color: var(--text-muted);
  font-size: 0.9rem;
}
.login-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 0.86rem;
  color: var(--text-muted);
}
.login-footer a { font-weight: 600; }
</style>