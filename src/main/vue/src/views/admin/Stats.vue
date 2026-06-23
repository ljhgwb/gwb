<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>数据统计</h1>
        <p>系统健康数据统计分析</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid-4" style="margin-bottom:24px;">
      <div class="stat-card">
        <div class="stat-icon green">&#128100;</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon teal">&#9989;</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayCheckins || 0 }}</div>
          <div class="stat-label">今日打卡</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon amber">&#128200;</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalRecords || 0 }}</div>
          <div class="stat-label">健康记录</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon blue">&#127942;</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.achievementsIssued || 0 }}</div>
          <div class="stat-label">已发成就</div>
        </div>
      </div>
    </div>

    <!-- 趋势图表 -->
    <div class="card">
      <div class="card-header"><span class="card-title">&#128200; 近7天打卡趋势</span></div>
      <div class="chart-container">
        <div v-if="chartData.length" style="display:flex;align-items:flex-end;gap:12px;height:200px;padding:20px 0;">
          <div v-for="(d, i) in chartData" :key="i" style="flex:1;display:flex;flex-direction:column;align-items:center;gap:8px;">
            <div style="font-size:12px;color:var(--text-muted);">{{ d.count }}</div>
            <div :style="{ height: (d.count / maxCount * 160) + 'px', background: 'var(--gradient-primary)', borderRadius: '8px 8px 0 0', width: '100%', maxWidth: '60px' }"></div>
            <div style="font-size:11px;color:var(--text-muted);">{{ d.date }}</div>
          </div>
        </div>
        <div v-else class="empty-state"><p>暂无数据</p></div>
      </div>
    </div>

    <!-- 用户打卡排行 -->
    <div class="card" style="margin-top:24px;">
      <div class="card-header"><span class="card-title">&#127941; 打卡排行榜</span></div>
      <div v-if="rankings.length" class="table-container" style="margin-top:16px;">
        <table>
          <thead><tr><th>排名</th><th>用户名</th><th>昵称</th><th>累计打卡</th><th>连续天数</th></tr></thead>
          <tbody>
            <tr v-for="(u, i) in rankings" :key="u.id">
              <td>
                <span v-if="i === 0" class="badge-tag badge-warning">&#127941; 1</span>
                <span v-else-if="i === 1" class="badge-tag badge-info">&#127942; 2</span>
                <span v-else-if="i === 2" class="badge-tag badge-success">&#127943; 3</span>
                <span v-else class="badge-tag">{{ i + 1 }}</span>
              </td>
              <td>{{ u.username }}</td>
              <td>{{ u.nickname || '--' }}</td>
              <td>{{ u.totalCheckins || 0 }}</td>
              <td>{{ u.currentStreak || 0 }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state"><p>暂无排行数据</p></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAdminStats } from '@/api'

const stats = ref({})
const chartData = ref([])
const rankings = ref([])

const maxCount = computed(() => Math.max(...chartData.value.map(d => d.count), 1))

onMounted(async () => {
  try {
    const res = await getAdminStats()
    stats.value = res.data?.stats || {}
    chartData.value = res.data?.weeklyTrend || []
    rankings.value = res.data?.rankings || []
  } catch { /* ignore */ }
})
</script>

<style scoped>
</style>