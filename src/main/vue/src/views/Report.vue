<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#128200; 健康周报</h1>
        <p>每周健康数据汇总与智能分析</p>
      </div>
    </div>

    <!-- 本周概览卡片 -->
    <div class="card hero-card" style="margin-bottom:24px;">
      <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:16px;">
        <div>
          <div style="font-size:1.5rem;font-weight:700;color:var(--text-primary);margin-bottom:4px;">
            &#128200; {{ weekLabel }}健康周报
          </div>
          <div style="font-size:0.9rem;color:var(--text-secondary);">
            数据周期: {{ weekRange }}
          </div>
        </div>
        <div class="score-circle" :style="{ background: scoreGradient }">
          <span class="score-value">{{ healthScore }}</span>
          <span class="score-label">健康评分</span>
        </div>
      </div>
    </div>

    <!-- 本周统计卡片 -->
    <div class="stats-grid-4" style="margin-bottom:24px;">
      <div class="stat-card animate-fade-in-up stagger-1">
        <div class="stat-icon green">&#128994;</div>
        <div class="stat-info">
          <div class="stat-value">{{ weeklyStats.avgSteps || 0 }}<span class="unit">步</span></div>
          <div class="stat-label">日均步数</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-2">
        <div class="stat-icon blue">&#128167;</div>
        <div class="stat-info">
          <div class="stat-value">{{ weeklyStats.avgWater || 0 }}<span class="unit">杯</span></div>
          <div class="stat-label">日均饮水</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-3">
        <div class="stat-icon amber">&#127939;</div>
        <div class="stat-info">
          <div class="stat-value">{{ weeklyStats.avgExercise || 0 }}<span class="unit">分钟</span></div>
          <div class="stat-label">日均运动</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-4">
        <div class="stat-icon teal">&#127769;</div>
        <div class="stat-info">
          <div class="stat-value">{{ weeklyStats.avgSleep || 0 }}<span class="unit">小时</span></div>
          <div class="stat-label">日均睡眠</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-row" style="margin-bottom:24px;">
      <div class="chart-container">
        <div class="card-title">&#128200; 本周步数趋势</div>
        <canvas id="stepsChart"></canvas>
      </div>
      <div class="chart-container">
        <div class="card-title">&#127939; 运动时长分布</div>
        <canvas id="exerciseChart"></canvas>
      </div>
    </div>

    <!-- 健康分析 -->
    <div class="grid-2">
      <div class="card">
        <div class="card-title">&#128161; 健康建议</div>
        <div v-if="suggestions.length" style="margin-top:16px;">
          <div v-for="(s, i) in suggestions" :key="i" class="tip-card" style="margin-bottom:12px;">
            <div class="tip-icon">{{ s.icon }}</div>
            <div class="tip-text">{{ s.text }}</div>
          </div>
        </div>
        <div v-else class="empty-state">
          <div class="icon">&#128161;</div>
          <p>暂无建议</p>
        </div>
      </div>
      <div class="card">
        <div class="card-title">&#128197; 本周打卡情况</div>
        <div style="margin-top:16px;">
          <div v-for="(day, i) in dailyRecords" :key="i" class="day-card" :class="{ checked: day.checked }">
            <div class="day-name">{{ day.weekday }}</div>
            <div class="day-check">{{ day.checked ? '&#9989;' : '&#10060;' }}</div>
          </div>
          <div style="margin-top:16px;padding-top:16px;border-top:1px solid var(--border-color);">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span>本周打卡</span>
              <span style="font-weight:700;">{{ checkinDays.length }} / 7 天</span>
            </div>
            <div class="progress-bar" style="margin-top:8px;">
              <div class="progress-fill teal" :style="{ width: (checkinDays.length / 7 * 100) + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 体重变化 -->
    <div v-if="weightChanges.length >= 2" class="card">
      <div class="card-title">&#128267; 本周体重变化</div>
      <div style="margin-top:16px;">
        <canvas id="weightChart"></canvas>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { getWeeklyReport, getCheckinHistory, getWeightList } from '@/api'

const report = ref(null)
const checkinList = ref([])
const weightList = ref([])
let stepsChart = null
let exerciseChart = null
let weightChart = null

const weekDays = computed(() => {
  const days = []
  const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  const now = new Date()
  for (let i = 1; i <= 7; i++) {
    const date = new Date(now)
    date.setDate(now.getDate() - now.getDay() + i)
    days.push({
      name: dayNames[i - 1],
      date: date.toISOString().split('T')[0]
    })
  }
  return days
})

const weekLabel = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年第${getWeekNumber(now)}周`
})

const weekRange = computed(() => {
  const now = new Date()
  const start = new Date(now)
  start.setDate(now.getDate() - now.getDay() + 1)
  const end = new Date(now)
  end.setDate(now.getDate() + (7 - now.getDay()))
  return `${start.getMonth() + 1}月${start.getDate()}日 - ${end.getMonth() + 1}月${end.getDate()}日`
})

const checkinDays = computed(() => {
  // 使用后端返回的dailyRecords来获取本周打卡日期
  const dailyRecords = report.value?.dailyRecords || []
  return dailyRecords.filter(d => d.checked).map(d => d.date)
})

const dailyRecords = computed(() => {
  // 直接使用后端返回的每日详细数据
  return report.value?.dailyRecords || []
})

const weeklyStats = computed(() => {
  // 直接使用后端返回的统计数据
  const r = report.value || {}
  return {
    avgSteps: r.avgSteps || 0,
    avgWater: r.avgWater || 0,
    avgExercise: r.avgExercise || 0,
    avgSleep: r.avgSleep || 0,
    checkinDays: r.checkinDays || 0
  }
})

const healthScore = computed(() => {
  // 从healthScore对象中获取总评分
  if (report.value?.healthScore?.totalScore) return report.value.healthScore.totalScore
  return '--'
})

const scoreGradient = computed(() => {
  const score = parseInt(healthScore.value) || 0
  if (score >= 80) return 'linear-gradient(135deg, #4caf50 0%, #2e7d32 100%)'
  if (score >= 60) return 'linear-gradient(135deg, #ffc107 0%, #ff9800 100%)'
  return 'linear-gradient(135deg, #f44336 0%, #d32f2f 100%)'
})

const suggestions = computed(() => {
  // 后端返回的suggestions是字符串数组，需要转换为对象数组
  if (report.value?.suggestions && report.value.suggestions.length > 0) {
    const icons = ['💪', '💧', '😴', '🥗', '🏃', '📊', '✅', '🌟']
    return report.value.suggestions.map((s, i) => ({
      icon: icons[i % icons.length],
      text: s
    }))
  }
  return [
    { icon: '💪', text: '保持良好的运动习惯，每天坚持30分钟运动' },
    { icon: '💧', text: '建议每天饮水量达到8杯水（约2000ml）' },
    { icon: '😴', text: '保证充足的睡眠，建议每天7-8小时' },
    { icon: '🥗', text: '注意饮食均衡，多吃蔬菜水果' }
  ]
})

const weightChanges = computed(() => {
  return weightList.value.filter(w => {
    const date = new Date(w.recordDate)
    const weekStart = new Date()
    weekStart.setDate(weekStart.getDate() - weekStart.getDay() + 1)
    return date >= weekStart
  })
})

function getWeekNumber(d) {
  const date = new Date(d.getTime())
  date.setHours(0, 0, 0, 0)
  date.setDate(date.getDate() + 3 - (date.getDay() + 6) % 7)
  const week1 = new Date(date.getFullYear(), 0, 4)
  return 1 + Math.round(((date.getTime() - week1.getTime()) / 86400000 - 3 + (week1.getDay() + 6) % 7) / 7)
}

const initCharts = async () => {
  await nextTick()

  // 使用后端返回的步数趋势数据
  const stepsTrend = report.value?.stepsTrend || {}
  const days = weekDays.value
  const dailySteps = days.map(d => {
    return stepsTrend[d.date] || 0
  })

  // 步数趋势图
  const stepsCtx = document.getElementById('stepsChart')
  if (stepsCtx) {
    if (stepsChart) {
      stepsChart.destroy()
      stepsChart = null
    }
    stepsChart = new Chart(stepsCtx, {
      type: 'line',
      data: {
        labels: days.map(d => d.name),
        datasets: [{
          label: '步数',
          data: dailySteps,
          borderColor: '#4caf50',
          backgroundColor: 'rgba(76, 175, 80, 0.1)',
          tension: 0.4,
          fill: true,
          pointBackgroundColor: '#4caf50',
          pointBorderColor: '#fff',
          pointBorderWidth: 2,
          pointRadius: 4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false }
        },
        scales: {
          y: { beginAtZero: true, suggestedMax: 15000 }
        }
      }
    })
  }

  // 运动时长分布
  const exerciseCtx = document.getElementById('exerciseChart')
  if (exerciseCtx) {
    if (exerciseChart) {
      exerciseChart.destroy()
      exerciseChart = null
    }
    // 使用后端返回的每日详细数据计算运动时长
    const dailyData = report.value?.dailyRecords || []
    const totalExercise = dailyData.reduce((sum, d) => sum + (d.exercise || 0), 0)
    const hasExercise = totalExercise > 0
    
    if (hasExercise) {
      const exerciseData = [
        { label: '有氧运动', value: Math.round(totalExercise * 0.5) },
        { label: '力量训练', value: Math.round(totalExercise * 0.3) },
        { label: '日常活动', value: Math.round(totalExercise * 0.2) }
      ]
      exerciseChart = new Chart(exerciseCtx, {
        type: 'doughnut',
        data: {
          labels: exerciseData.map(d => d.label),
          datasets: [{
            data: exerciseData.map(d => d.value),
            backgroundColor: ['#2196f3', '#ff5722', '#9c27b0'],
            borderWidth: 0
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: 'bottom', labels: { usePointStyle: true } }
          }
        }
      })
    }
  }

  // 体重变化图 - 使用后端返回的weightTrend数据
  const weightCtx = document.getElementById('weightChart')
  const weightTrend = report.value?.weightTrend || {}
  const weightEntries = Object.entries(weightTrend)
  if (weightCtx && weightEntries.length >= 2) {
    if (weightChart) {
      weightChart.destroy()
      weightChart = null
    }
    weightChart = new Chart(weightCtx, {
      type: 'line',
      data: {
        labels: weightEntries.map(([date]) => date.slice(5)),
        datasets: [{
          label: '体重 (kg)',
          data: weightEntries.map(([, weight]) => parseFloat(weight)),
          borderColor: '#2196f3',
          backgroundColor: 'rgba(33, 150, 243, 0.1)',
          tension: 0.3,
          fill: true,
          pointBackgroundColor: '#2196f3',
          pointBorderColor: '#fff',
          pointBorderWidth: 2
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false }
        }
      }
    })
  }
}

onMounted(async () => {
  try {
    const [reportRes, checkinRes, weightRes] = await Promise.all([
      getWeeklyReport().catch(() => ({ data: null })),
      getCheckinHistory().catch(() => ({ data: [] })),
      getWeightList().catch(() => ({ data: [] }))
    ])
    report.value = reportRes.data || { stats: {}, suggestions: [] }
    checkinList.value = checkinRes.data || []
    weightList.value = weightRes.data || []
  } catch { /* ignore */ }

  await initCharts()
})
</script>

<style scoped>
.score-circle {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.score-value {
  font-size: 1.8rem;
  font-weight: 700;
}
.score-label {
  font-size: 0.75rem;
  opacity: 0.9;
}
.day-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  background: var(--card-bg);
  border-radius: 8px;
  border: 2px solid transparent;
}
.day-card.checked {
  border-color: var(--primary-mid);
  background: rgba(76,175,80,0.05);
}
.day-name {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 6px;
}
.day-check {
  font-size: 1.2rem;
}
</style>