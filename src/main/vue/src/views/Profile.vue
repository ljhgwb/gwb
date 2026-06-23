<template>
  <div>
    <div class="page-header" style="margin-bottom:24px;">
      <div class="page-header-left">
        <h1>&#128100; 我的</h1>
        <p>管理个人信息与健康数据</p>
      </div>
    </div>

    <!-- 用户卡片 -->
    <div class="card user-card" style="margin-bottom:24px;">
      <div class="user-avatar">
        <span class="avatar-icon">&#128100;</span>
      </div>
      <div class="user-info">
        <h2>{{ userInfo?.nickname || userInfo?.username || '用户' }}</h2>
        <p>@{{ userInfo?.username || '--' }}</p>
        <span v-if="userInfo?.role === 'ADMIN'" class="badge badge-purple">管理员</span>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="grid-2" style="margin-bottom:24px;">
      <div class="card action-card" @click="$router.push('/goals')">
        <div class="action-icon">&#128176;</div>
        <div class="action-text">目标管理</div>
      </div>
      <div class="card action-card" @click="$router.push('/achievements')">
        <div class="action-icon">&#127942;</div>
        <div class="action-text">成就徽章</div>
      </div>
    </div>

    <!-- 数据统计 -->
    <div class="card" style="margin-bottom:24px;">
      <div class="card-title">&#128200; 数据统计</div>
      <div class="stats-grid-4">
        <div class="stat-card">
          <div class="stat-icon green">&#9989;</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalCheckins || 0 }}</div>
            <div class="stat-label">累计打卡</div>
          </div>
        </div>
        <div class="stat-icon-card">
          <div class="stat-icon teal">&#127942;</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.achievements || 0 }}</div>
            <div class="stat-label">获得成就</div>
          </div>
        </div>
        <div class="stat-icon-card">
          <div class="stat-icon amber">&#128267;</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.weightRecords || 0 }}</div>
            <div class="stat-label">体重记录</div>
          </div>
        </div>
        <div class="stat-icon-card">
          <div class="stat-icon blue">&#127769;</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.routineRecords || 0 }}</div>
            <div class="stat-label">作息记录</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 账户设置 -->
    <div class="card" style="margin-bottom:24px;">
      <div class="card-title">&#9881; 账户设置</div>
      <form @submit.prevent="handleUpdate" style="margin-top:20px;">
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <input v-model="form.username" type="text" class="form-input" placeholder="请输入用户名" required>
          </div>
          <div class="form-group">
            <label class="form-label">昵称</label>
            <input v-model="form.nickname" type="text" class="form-input" placeholder="请输入昵称">
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">身高 (cm)</label>
            <input v-model.number="form.height" type="number" class="form-input" placeholder="请输入身高" min="50" max="250" step="0.1">
          </div>
          <div class="form-group">
            <label class="form-label">性别</label>
            <select v-model.number="form.gender" class="form-input">
              <option :value="null">未设置</option>
              <option :value="1">男</option>
              <option :value="2">女</option>
            </select>
          </div>
        </div>
        <!-- BMI显示卡片 -->
        <div v-if="form.height && latestWeight" class="bmi-display">
          <div class="bmi-label">当前BMI</div>
          <div class="bmi-value" :style="{ color: bmiInfo.color }">{{ bmiInfo.value }}</div>
          <div class="bmi-status" :style="{ background: bmiInfo.color }">{{ bmiInfo.status }}</div>
          <div class="bmi-tip">{{ bmiInfo.tip }}</div>
        </div>
        <div class="form-group">
          <label class="form-label">新密码（留空则不修改）</label>
          <input v-model="form.password" type="password" class="form-input" placeholder="请输入新密码" autocomplete="new-password">
        </div>
        <button type="submit" class="btn btn-primary btn-lg btn-block">{{ loading ? '保存中...' : '保存修改' }}</button>
      </form>
    </div>

    <!-- 功能菜单 -->
    <div class="card">
      <div class="menu-list">
        <div class="menu-item" @click="$router.push('/goals')">
          <span class="menu-icon">&#128176;</span>
          <span class="menu-text">目标管理</span>
          <span class="menu-arrow">&#8250;</span>
        </div>
        <div class="menu-item" @click="$router.push('/achievements')">
          <span class="menu-icon">&#127942;</span>
          <span class="menu-text">成就徽章</span>
          <span class="menu-arrow">&#8250;</span>
        </div>
        <div class="menu-item" @click="$router.push('/report')">
          <span class="menu-icon">&#128200;</span>
          <span class="menu-text">健康周报</span>
          <span class="menu-arrow">&#8250;</span>
        </div>
        <div class="menu-item" @click="handleLogout">
          <span class="menu-icon" style="color:#f44336;">&#128274;</span>
          <span class="menu-text" style="color:#f44336;">退出登录</span>
          <span class="menu-arrow">&#8250;</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getUserInfo, updateUser, logout, getCheckinStats, getWeightList, getRoutineList, getAchievementList, getLatestWeight } from '@/api'
import { ElMessage } from 'element-plus'

const userInfo = ref(null)
const loading = ref(false)
const latestWeight = ref(null)
const form = reactive({ username: '', nickname: '', password: '', height: null, gender: null, birthday: null })
const stats = reactive({ 
  totalCheckins: 0, 
  achievements: 0, 
  weightRecords: 0, 
  routineRecords: 0 
})

// BMI计算
const bmiInfo = computed(() => {
  if (!form.height || !latestWeight.value) {
    return { value: '--', status: '未计算', color: '#999', tip: '请填写身高并记录体重' }
  }
  const heightM = form.height / 100
  const weight = parseFloat(latestWeight.value.weight)
  const bmi = weight / (heightM * heightM)
  const bmiRounded = bmi.toFixed(1)
  
  if (bmi < 18.5) {
    return { value: bmiRounded, status: '偏瘦', color: '#2196f3', tip: '建议适当增加营养摄入' }
  } else if (bmi < 24) {
    return { value: bmiRounded, status: '正常', color: '#4caf50', tip: '继续保持健康生活方式' }
  } else if (bmi < 28) {
    return { value: bmiRounded, status: '超重', color: '#ff9800', tip: '建议增加运动，控制饮食' }
  } else {
    return { value: bmiRounded, status: '肥胖', color: '#f44336', tip: '建议咨询医生，制定减重计划' }
  }
})

const handleUpdate = async () => {
  loading.value = true
  try {
    await updateUser(form)
    ElMessage.success('修改成功')
    const res = await getUserInfo()
    userInfo.value = res.data
  } catch (e) { 
    ElMessage.error(e.message || '修改失败') 
  } finally { 
    loading.value = false 
  }
}

const handleLogout = async () => {
  if (!confirm('确定要退出登录吗？')) return
  try {
    await logout()
    localStorage.removeItem('token')
    window.location.href = '/login'
  } catch (e) {
    ElMessage.error('退出失败')
  }
}

const loadStats = async () => {
  try {
    const [checkinStats, weightRes, routineRes, achievementRes, latestWeightRes] = await Promise.all([
      getCheckinStats().catch(() => ({ data: {} })),
      getWeightList().catch(() => ({ data: [] })),
      getRoutineList().catch(() => ({ data: [] })),
      getAchievementList().catch(() => ({ data: [] })),
      getLatestWeight().catch(() => ({ data: null }))
    ])
    stats.totalCheckins = checkinStats.data?.totalCheckins || 0
    stats.weightRecords = (weightRes.data || []).length
    stats.routineRecords = (routineRes.data || []).length
    stats.achievements = (achievementRes.data || []).filter(a => a.unlocked || a.earned).length
    latestWeight.value = latestWeightRes.data
  } catch { /* ignore */ }
}

onMounted(async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
    form.username = res.data.username || ''
    form.nickname = res.data.nickname || ''
    form.height = res.data.height || null
    form.gender = res.data.gender || null
    form.birthday = res.data.birthday || null
  } catch { /* ignore */ }
  await loadStats()
})
</script>

<style scoped>
.user-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: linear-gradient(135deg, var(--primary-mid) 0%, var(--primary-dark) 100%);
  color: #fff;
}
.user-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar-icon {
  font-size: 2.5rem;
}
.user-info h2 {
  font-size: 1.4rem;
  font-weight: 700;
  margin-bottom: 4px;
}
.user-info p {
  opacity: 0.8;
  margin-bottom: 8px;
}
.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  cursor: pointer;
  transition: all var(--transition-fast);
}
.action-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}
.action-icon {
  font-size: 2.5rem;
}
.bmi-display {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  padding: 16px;
  margin: 16px 0;
  text-align: center;
  border: 1px solid var(--border-color);
}
.bmi-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 8px;
}
.bmi-value {
  font-size: 2.2rem;
  font-weight: 700;
  margin-bottom: 8px;
}
.bmi-status {
  display: inline-block;
  padding: 4px 16px;
  border-radius: 20px;
  color: #fff;
  font-size: 0.85rem;
  font-weight: 600;
  margin-bottom: 8px;
}
.bmi-tip {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin-top: 4px;
}
.action-icon {
  margin-bottom: 10px;
}
.action-text {
  font-weight: 600;
  color: var(--text-primary);
}
.menu-list {
  margin-top: 8px;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: background var(--transition-fast);
}
.menu-item:last-child {
  border-bottom: none;
}
.menu-item:hover {
  background: var(--hover-bg);
}
.menu-icon {
  font-size: 1.2rem;
  margin-right: 12px;
}
.menu-text {
  flex: 1;
  font-weight: 500;
}
.menu-arrow {
  color: var(--text-muted);
  font-size: 1.2rem;
}
</style>