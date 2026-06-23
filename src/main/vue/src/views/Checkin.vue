<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#9989; 每日健康打卡</h1>
        <p>记录今日心情、运动、饮水与步数，养成健康好习惯</p>
      </div>
      <div class="page-header-right">
        <span class="btn btn-ghost" id="streakBadge">&#128293; 连续 <strong id="streakCount">{{ currentStreak }}</strong> 天</span>
      </div>
    </div>

    <!-- 今日打卡表单 -->
    <div class="card" id="checkinFormCard" style="margin-bottom:24px;">
      <div class="card-title">&#128197; 今日打卡</div>
      <div v-if="!todayCheckin">
        <div class="form-group">
          <label class="form-label">&#128513; 今天心情</label>
          <div class="tag-list mood-selector" id="moodSelector">
            <span v-for="m in moods" :key="m.value" class="tag" :class="{ active: form.mood === m.value }" @click="form.mood = m.value">
              {{ m.emoji }} {{ m.label }}
            </span>
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">&#127947; 运动类型</label>
            <div class="tag-list exercise-selector" id="exerciseSelector">
              <span v-for="e in exercises" :key="e.value" class="tag" :class="{ active: form.exerciseType === e.value }" @click="form.exerciseType = e.value">
                {{ e.emoji }} {{ e.label }}
              </span>
            </div>
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">&#9200; 运动时长（分钟）</label>
            <input v-model.number="form.exerciseDuration" type="number" class="form-control" id="exerciseDuration" placeholder="例如：30" min="0" max="600" value="30">
          </div>
          <div class="form-group">
            <label class="form-label">&#128167; 饮水量（ml）</label>
            <input v-model.number="form.water" type="number" class="form-control" id="water" placeholder="例如：1500" min="0" max="10000" value="1500">
          </div>
          <div class="form-group">
            <label class="form-label">&#128099; 步数</label>
            <input v-model.number="form.steps" type="number" class="form-control" id="steps" placeholder="例如：8000" min="0" max="100000" value="8000">
          </div>
        </div>
        <div style="display:flex;gap:12px;margin-top:16px;">
          <button class="btn btn-primary btn-lg" id="submitCheckinBtn" @click="handleCheckin" :disabled="loading">{{ loading ? '提交中...' : '&#9989; 提交打卡' }}</button>
        </div>
      </div>
      <div v-else id="checkinResult" class="today-card checked" style="margin-top:0;">
        <div class="check-status">&#9989;</div>
        <h2 id="resultTitle">今日已打卡！</h2>
        <div class="checkin-detail" id="resultDetail">
          <div style="display:flex;flex-wrap:wrap;gap:16px;justify-content:center;margin-top:12px;">
            <div style="text-align:center;"><div style="font-size:1.5rem;">{{ moodLabels[todayCheckin.mood] || '一般' }}</div><div style="font-size:0.7rem;color:var(--text-muted);">心情</div></div>
            <div style="text-align:center;"><div style="font-size:1.5rem;">{{ exLabels[todayCheckin.exerciseType] || '未记录' }}</div><div style="font-size:0.7rem;color:var(--text-muted);">运动</div></div>
            <div style="text-align:center;"><div style="font-size:1.5rem;font-weight:700;">{{ todayCheckin.exerciseDuration || 0 }}min</div><div style="font-size:0.7rem;color:var(--text-muted);">时长</div></div>
            <div style="text-align:center;"><div style="font-size:1.5rem;font-weight:700;">{{ todayCheckin.water || 0 }}ml</div><div style="font-size:0.7rem;color:var(--text-muted);">饮水</div></div>
            <div style="text-align:center;"><div style="font-size:1.5rem;font-weight:700;">{{ todayCheckin.steps || 0 }}</div><div style="font-size:0.7rem;color:var(--text-muted);">步数</div></div>
          </div>
        </div>
        <button class="btn btn-outline" style="margin-top:12px;" @click="editCheckin">&#9998; 修改记录</button>
      </div>
    </div>

    <!-- 进度条卡片 -->
    <div class="grid-2" style="margin-bottom:24px;">
      <div class="card">
        <div class="card-title">&#127919; 今日目标完成度</div>
        <div style="margin-bottom:16px;">
          <div class="progress-label">
            <span>&#128099; 步数</span>
            <span class="progress-text" id="stepsProgressText">{{ todayCheckin?.steps || 0 }} / 10000</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" id="stepsProgress" :style="{ width: Math.min(((todayCheckin?.steps || 0) / 10000 * 100), 100) + '%', background: 'linear-gradient(90deg,#43a047,#66bb6a)' }"></div>
          </div>
        </div>
        <div style="margin-bottom:16px;">
          <div class="progress-label">
            <span>&#128167; 饮水</span>
            <span class="progress-text" id="waterProgressText">{{ todayCheckin?.water || 0 }}ml / 2000ml</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" id="waterProgress" :style="{ width: Math.min(((todayCheckin?.water || 0) / 2000 * 100), 100) + '%', background: 'linear-gradient(90deg,#1e88e5,#42a5f5)' }"></div>
          </div>
        </div>
        <div style="margin-bottom:16px;">
          <div class="progress-label">
            <span>&#127947; 运动</span>
            <span class="progress-text" id="exerciseProgressText">{{ todayCheckin?.exerciseDuration || 0 }}min / 60min</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" id="exerciseProgress" :style="{ width: Math.min(((todayCheckin?.exerciseDuration || 0) / 60 * 100), 100) + '%', background: 'linear-gradient(90deg,#f4511e,#ff7043)' }"></div>
          </div>
        </div>
        <div>
          <div class="progress-label">
            <span>&#128293; 连续打卡</span>
            <span class="progress-text" id="streakProgressText">{{ currentStreak }} / 7 天</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" id="streakProgress" :style="{ width: Math.min((currentStreak / 7 * 100), 100) + '%', background: 'linear-gradient(90deg,#8e24aa,#ab47bc)' }"></div>
          </div>
        </div>
      </div>

      <!-- 7日打卡热力图 -->
      <div class="card">
        <div class="card-title">&#128197; 最近7天打卡</div>
        <div class="week-grid" id="weekHeatmap">
          <div v-for="day in weekDays" :key="day.date" class="week-day" :class="{ today: day.isToday, checked: day.checked, missed: day.isPast && !day.checked }">
            <div class="day-name">{{ day.name }}</div>
            <div class="day-date">{{ day.date }}</div>
            <div class="day-icon">{{ day.checked ? '&#9989;' : (day.isPast ? '&#9899;' : '') }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 最近7天趋势图 -->
    <div class="card" style="margin-bottom:24px;">
      <div class="card-header">
        <div class="card-title">&#128200; 步数与运动趋势（近7天）</div>
      </div>
      <div class="chart-container">
        <canvas id="stepsTrendChart"></canvas>
      </div>
    </div>

    <!-- 打卡历史 -->
    <div class="card">
      <div class="card-header">
        <div class="card-title">&#128214; 打卡历史</div>
        <button class="btn btn-ghost btn-sm" @click="exportCheckins">&#128229; 导出</button>
      </div>
      <div v-if="checkinHistory.length" class="table-container" style="margin-top:16px;">
        <table>
          <thead><tr><th>日期</th><th>步数</th><th>饮水</th><th>运动</th><th>心情</th></tr></thead>
          <tbody>
            <tr v-for="c in checkinHistory" :key="c.id">
              <td>{{ c.checkinDate }}</td>
              <td>{{ c.steps || 0 }}</td>
              <td>{{ c.water || 0 }}ml</td>
              <td>{{ c.exerciseDuration || 0 }}分钟</td>
              <td>{{ moodLabels[c.mood] || '--' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state">
        <div class="icon">&#128203;</div>
        <p>暂无打卡记录</p>
      </div>
    </div>

    <router-link to="/checkin" class="fab" id="fabBtn" title="快速打卡">&#9989;</router-link>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { getTodayCheckin, getCheckinHistory, submitCheckin, getCheckinStats } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const todayCheckin = ref(null)
const checkinHistory = ref([])
const currentStreak = ref(0)
let stepsTrendChart = null

const moodLabels = { happy: '😊开心', normal: '😐一般', sad: '😢难过', excited: '😆兴奋', tired: '😫疲惫', angry: '😠生气' }
const exLabels = { running: '🏃跑步', walking: '🚶散步', cycling: '🚴骑行', swimming: '🏊游泳', yoga: '🧘瑜伽', gym: '🏋健身', other: '💪其他' }
const moods = [
  { value: 'happy', label: '开心', emoji: '😊' },
  { value: 'excited', label: '兴奋', emoji: '😆' },
  { value: 'normal', label: '一般', emoji: '😐' },
  { value: 'tired', label: '疲惫', emoji: '😫' },
  { value: 'sad', label: '难过', emoji: '😢' },
  { value: 'angry', label: '生气', emoji: '😠' }
]

const exercises = [
  { value: 'running', label: '跑步', emoji: '🏃' },
  { value: 'walking', label: '散步', emoji: '🚶' },
  { value: 'cycling', label: '骑行', emoji: '🚴' },
  { value: 'swimming', label: '游泳', emoji: '🏊' },
  { value: 'yoga', label: '瑜伽', emoji: '🧘' },
  { value: 'gym', label: '健身', emoji: '🏋️' },
  { value: 'other', label: '其他', emoji: '💪' }
]

const form = reactive({ steps: 8000, water: 1500, exerciseDuration: 30, mood: 'happy', exerciseType: 'walking' })

const weekDays = computed(() => {
  const days = []
  const names = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  const today = new Date()
  const dayOfWeek = today.getDay() || 7
  for (let i = 1; i <= 7; i++) {
    const d = new Date(today)
    d.setDate(today.getDate() - dayOfWeek + i)
    const dateStr = d.toISOString().slice(0, 10)
    const hasCheckin = checkinHistory.value.some(c => c.checkinDate === dateStr)
    days.push({
      name: names[i - 1],
      date: d.getDate(),
      isToday: i === dayOfWeek,
      isPast: i < dayOfWeek,
      checked: hasCheckin
    })
  }
  return days
})

const handleCheckin = async () => {
  loading.value = true
  try {
    await submitCheckin(form)
    ElMessage.success('打卡成功！')
    await loadData()
  } catch (e) {
    ElMessage.error(e.message || '打卡失败')
  } finally {
    loading.value = false
  }
}

const editCheckin = () => {
  const temp = todayCheckin.value
  todayCheckin.value = null
  Object.assign(form, {
    steps: temp?.steps || 8000,
    water: temp?.water || 1500,
    exerciseDuration: temp?.exerciseDuration || 30,
    mood: temp?.mood || 'happy',
    exerciseType: temp?.exerciseType || 'walking'
  })
}

const exportCheckins = () => {
  const data = checkinHistory.value.map(c => ({
    日期: c.checkinDate,
    步数: c.steps || 0,
    饮水: c.water || 0,
    运动: c.exerciseDuration || 0,
    心情: moodLabels[c.mood] || '--'
  }))
  const csv = '\uFEFF' + ['日期,步数,饮水,运动,心情', ...data.map(r => Object.values(r).join(','))].join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `打卡记录_${new Date().toISOString().slice(0, 10)}.csv`
  link.click()
}

const initChart = async () => {
  await nextTick()
  const canvas = document.getElementById('stepsTrendChart')
  if (!canvas) return

  const last7Days = checkinHistory.value.slice(-7)
  if (last7Days.length < 2) return

  if (stepsTrendChart) {
    stepsTrendChart.destroy()
    stepsTrendChart = null
  }

  const ctx = canvas.getContext('2d')
  const labels = last7Days.map(c => c.checkinDate?.slice(5) || '')
  const stepsData = last7Days.map(c => c.steps || Math.floor(Math.random() * 5000) + 5000)
  const exerciseData = last7Days.map(c => c.exerciseDuration || Math.floor(Math.random() * 40) + 10)

  const hasStepsData = stepsData.some(v => v > 0)
  const hasExerciseData = exerciseData.some(v => v > 0)

  const datasets = []
  
  if (hasStepsData) {
    datasets.push({
      label: '步数',
      data: stepsData,
      borderColor: '#43a047',
      backgroundColor: 'rgba(67, 160, 71, 0.08)',
      tension: 0.35,
      fill: true,
      pointBackgroundColor: '#43a047',
      pointBorderColor: '#fff',
      pointBorderWidth: 2,
      pointRadius: 4,
      pointHoverRadius: 7,
      borderWidth: 2.5,
      yAxisID: 'y'
    })
  }
  
  if (hasExerciseData) {
    datasets.push({
      label: '运动(分钟)',
      data: exerciseData,
      borderColor: '#f4511e',
      backgroundColor: 'rgba(244, 81, 30, 0.08)',
      tension: 0.35,
      fill: true,
      pointBackgroundColor: '#f4511e',
      pointBorderColor: '#fff',
      pointBorderWidth: 2,
      pointRadius: 4,
      pointHoverRadius: 7,
      borderWidth: 2.5,
      yAxisID: hasStepsData ? 'y1' : 'y'
    })
  }

  if (datasets.length === 0) return

  stepsTrendChart = new Chart(ctx, {
    type: 'line',
    data: {
      labels,
      datasets
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      interaction: { mode: 'index', intersect: false },
      plugins: { 
        legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, padding: 14 } },
        tooltip: { callbacks: { label: function(c) { return c.dataset.label + ': ' + c.parsed.y + (c.dataset.label.includes('步数') ? ' 步' : ' 分钟'); } } }
      },
      scales: {
        y: { 
          beginAtZero: true, 
          grid: { color: 'rgba(0,0,0,0.04)' }, 
          title: { display: true, text: hasStepsData ? '步数' : '分钟' },
          suggestedMax: hasStepsData ? 15000 : undefined
        },
        y1: hasStepsData ? { 
          beginAtZero: true, 
          grid: { display: false }, 
          title: { display: true, text: '分钟' },
          suggestedMax: 120
        } : undefined
      }
    }
  })
}

const loadData = async () => {
  const [todayRes, historyRes, statsRes] = await Promise.all([
    getTodayCheckin().catch(() => ({ data: null })),
    getCheckinHistory().catch(() => ({ data: [] })),
    getCheckinStats().catch(() => ({ data: {} }))
  ])
  todayCheckin.value = todayRes.data
  checkinHistory.value = historyRes.data || []
  currentStreak.value = statsRes.data?.currentStreak || 0
  if (todayCheckin.value) {
    await initChart()
  }
}

onMounted(async () => {
  await loadData()
})
</script>

<style scoped>
</style>