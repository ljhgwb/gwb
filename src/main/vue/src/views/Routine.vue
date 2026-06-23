<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#127769; 作息饮食管理</h1>
        <p>记录睡眠与饮食，改善生活规律</p>
      </div>
      <span v-if="todayRecord" class="badge badge-teal" style="font-size:0.9rem;padding:8px 18px;">&#9989; 今日已记录</span>
    </div>

    <!-- 录入表单 -->
    <div class="card animate-fade-in-up stagger-1" style="margin-bottom:22px;">
      <div class="section-card" style="box-shadow:none;background:var(--primary-pale);border:none;border-radius:12px;padding:20px;margin-bottom:16px;">
        <h3 style="display:flex;align-items:center;gap:8px;margin-bottom:12px;">&#127769; 睡眠记录</h3>
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">&#127770; 入睡时间</label>
            <input v-model="form.sleepStart" type="datetime-local" class="form-input" id="sleepStart">
          </div>
          <div class="form-group">
            <label class="form-label">&#127774; 起床时间</label>
            <input v-model="form.sleepEnd" type="datetime-local" class="form-input" id="sleepEnd">
          </div>
        </div>
        <div style="font-size:0.86rem;color:var(--primary-mid);font-weight:600;margin-top:4px;" id="sleepDurationHint">{{ sleepDurationHint }}</div>
      </div>

      <div class="section-card" style="box-shadow:none;background:#fff8e1;border:none;border-radius:12px;padding:20px;margin-bottom:16px;">
        <h3 style="display:flex;align-items:center;gap:8px;margin-bottom:12px;">&#127858; 饮食记录</h3>
        <div class="grid-2">
          <div class="form-group">
            <label class="form-label">&#127749; 早餐</label>
            <input v-model="form.breakfast" type="text" class="form-input" placeholder="例如：牛奶、鸡蛋、面包">
          </div>
          <div class="form-group">
            <label class="form-label">&#127835; 午餐</label>
            <input v-model="form.lunch" type="text" class="form-input" placeholder="例如：米饭、青菜、鸡肉">
          </div>
          <div class="form-group">
            <label class="form-label">&#127858; 晚餐</label>
            <input v-model="form.dinner" type="text" class="form-input" placeholder="例如：沙拉、鱼、汤">
          </div>
          <div class="form-group">
            <label class="form-label">&#127856; 零食</label>
            <input v-model="form.snack" type="text" class="form-input" placeholder="例如：苹果、坚果">
          </div>
        </div>
      </div>

      <div class="form-group">
        <label class="form-label">&#128221; 备注</label>
        <textarea v-model="form.notes" class="form-input" rows="2" placeholder="其他想记录的..."></textarea>
      </div>

      <button class="btn btn-primary btn-lg btn-block" @click="submitRoutine" :disabled="loading">{{ loading ? '保存中...' : (todayRecord ? '&#128260; 更新记录' : '&#10133; 保存记录') }}</button>
    </div>

    <!-- 统计概览 -->
    <div v-if="records.length" class="stats-grid-4" style="margin-bottom:22px;">
      <div class="stat-card animate-fade-in-up stagger-1">
        <div class="stat-icon blue">&#127769;</div>
        <div class="stat-info">
          <div class="stat-value">{{ avgSleepHours }}<span class="unit">h</span></div>
          <div class="stat-label">平均睡眠时长</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-2">
        <div class="stat-icon green">&#11088;</div>
        <div class="stat-info">
          <div class="stat-value">{{ sleepRecordsCount }}<span class="unit">/{{ records.length }}</span></div>
          <div class="stat-label">有睡眠记录</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-3">
        <div class="stat-icon teal">&#128167;</div>
        <div class="stat-info">
          <div class="stat-value">{{ dietRecordsCount }}<span class="unit">天</span></div>
          <div class="stat-label">有饮食记录</div>
        </div>
      </div>
      <div class="stat-card animate-fade-in-up stagger-4">
        <div class="stat-icon amber">&#128197;</div>
        <div class="stat-info">
          <div class="stat-value">{{ records.length }}</div>
          <div class="stat-label">总记录数</div>
        </div>
      </div>
    </div>

    <!-- 睡眠趋势图 -->
    <div v-if="hasSleepRecords" class="chart-row" style="margin-bottom:22px;">
      <div class="chart-container">
        <div class="card-title" style="margin-bottom:12px;">&#128200; 近30天睡眠时长趋势</div>
        <canvas id="sleepChart"></canvas>
      </div>
      <div class="chart-container">
        <div class="card-title" style="margin-bottom:12px;">&#127769; 睡眠质量分布</div>
        <canvas id="sleepQualityChart"></canvas>
      </div>
    </div>

    <!-- 近期记录 -->
    <div v-if="records.length" class="card">
      <div class="card-title">&#128197; 近期作息饮食记录</div>
      <div class="table-container">
        <table>
          <thead><tr><th>日期</th><th>入睡</th><th>起床</th><th>睡眠时长</th><th>早餐</th><th>午餐</th><th>晚餐</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in reversedRecords" :key="r.id">
              <td>{{ r.recordDate }}</td>
              <td>{{ r.sleepStart ? r.sleepStart.slice(11, 16) : '-' }}</td>
              <td>{{ r.sleepEnd ? r.sleepEnd.slice(11, 16) : '-' }}</td>
              <td><strong>{{ r.sleepDuration ? parseFloat(r.sleepDuration).toFixed(1) + 'h' : '-' }}</strong></td>
              <td>{{ r.breakfast || '-' }}</td>
              <td>{{ r.lunch || '-' }}</td>
              <td>{{ r.dinner || '-' }}</td>
              <td><button class="btn btn-danger btn-sm" @click="deleteRecord(r.id)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-else class="empty-state">
      <div class="icon">&#127769;</div>
      <p>还没有作息饮食记录</p>
      <p style="font-size:0.86rem;color:var(--text-muted);">填入今日作息饮食，开启规律生活！</p>
    </div>

    <router-link to="/checkin" class="fab" id="fabBtn" title="快速打卡">&#9989;</router-link>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { getRoutineList, addRoutine, deleteRoutine } from '@/api'
import { ElMessage } from 'element-plus'

const records = ref([])
const todayRecord = ref(null)
const loading = ref(false)
let sleepChart = null
let sleepQualityChart = null

const form = reactive({
  sleepStart: '',
  sleepEnd: '',
  breakfast: '',
  lunch: '',
  dinner: '',
  snack: '',
  notes: ''
})

const reversedRecords = computed(() => [...records.value].reverse())

const sleepRecordsCount = computed(() => records.value.filter(r => r.sleepDuration).length)

const dietRecordsCount = computed(() => records.value.filter(r => r.breakfast || r.lunch || r.dinner).length)

const avgSleepHours = computed(() => {
  const hasSleep = records.value.filter(r => r.sleepDuration)
  if (hasSleep.length === 0) return '0'
  const total = hasSleep.reduce((s, r) => s + parseFloat(r.sleepDuration || 0), 0)
  return (total / hasSleep.length).toFixed(1)
})

const hasSleepRecords = computed(() => records.value.filter(r => r.sleepDuration).length >= 2)

const sleepDurationHint = computed(() => {
  if (!form.sleepStart || !form.sleepEnd) return ''
  const start = new Date(form.sleepStart)
  const end = new Date(form.sleepEnd)
  let diff = end - start
  if (diff < 0) diff += 24 * 60 * 60 * 1000
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  return `⏰ 睡眠时长：${hours}小时${minutes > 0 ? minutes + '分钟' : ''}`
})

const fillForm = (record) => {
  if (record.sleepStart) {
    form.sleepStart = record.sleepStart.replace(' ', 'T')
  }
  if (record.sleepEnd) {
    form.sleepEnd = record.sleepEnd.replace(' ', 'T')
  }
  form.breakfast = record.breakfast || ''
  form.lunch = record.lunch || ''
  form.dinner = record.dinner || ''
  form.snack = record.snack || ''
  form.notes = record.notes || ''
}

const submitRoutine = async () => {
  loading.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const body = {
      recordDate: today,
      breakfast: form.breakfast,
      lunch: form.lunch,
      dinner: form.dinner,
      snack: form.snack,
      notes: form.notes
    }
    if (form.sleepStart) body.sleepStart = form.sleepStart
    if (form.sleepEnd) body.sleepEnd = form.sleepEnd

    await addRoutine(body)
    ElMessage.success(todayRecord.value ? '记录更新成功！' : '记录保存成功！')
    await loadRecords()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    loading.value = false
  }
}

const deleteRecord = async (id) => {
  if (!confirm('确定要删除这条记录吗？')) return
  try {
    await deleteRoutine(id)
    ElMessage.success('删除成功')
    records.value = records.value.filter(r => r.id !== id)
    await initCharts()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const initCharts = async () => {
  await nextTick()

  const hasSleep = records.value.filter(r => r.sleepDuration)
  if (hasSleep.length < 2) return

  // 睡眠趋势
  const ctx1 = document.getElementById('sleepChart')
  if (ctx1) {
    if (sleepChart) {
      sleepChart.destroy()
      sleepChart = null
    }
    const recent = hasSleep.slice(-30)
    const dates = recent.map(d => d.recordDate.slice(5))
    const hours = recent.map(d => parseFloat(d.sleepDuration) || 0)

    sleepChart = new Chart(ctx1, {
      type: 'bar',
      data: {
        labels: dates,
        datasets: [{
          label: '睡眠时长 (h)',
          data: hours,
          backgroundColor: 'rgba(46,125,82,0.6)',
          borderColor: '#2e7d52',
          borderWidth: 1,
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: { callbacks: { label: function(c) { return '睡眠: ' + c.parsed.y.toFixed(1) + 'h'; } } }
        },
        scales: {
          y: { beginAtZero: true, suggestedMax: 12 },
          x: { ticks: { maxTicksLimit: 15 } }
        }
      }
    })
  }

  // 睡眠质量分布
  const ctx2 = document.getElementById('sleepQualityChart')
  if (ctx2) {
    if (sleepQualityChart) {
      sleepQualityChart.destroy()
      sleepQualityChart = null
    }
    const excellent = hasSleep.filter(d => parseFloat(d.sleepDuration) >= 8).length
    const normal = hasSleep.filter(d => { const h = parseFloat(d.sleepDuration); return h >= 6 && h < 8; }).length
    const poor = hasSleep.filter(d => parseFloat(d.sleepDuration) < 6).length

    sleepQualityChart = new Chart(ctx2, {
      type: 'doughnut',
      data: {
        labels: ['优质 (≥8h)', '一般 (6-8h)', '不足 (<6h)'],
        datasets: [{
          data: [excellent, normal, poor],
          backgroundColor: ['#2e7d52', '#f9a825', '#e53935'],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'bottom', labels: { usePointStyle: true, padding: 14 } }
        }
      }
    })
  }
}

const loadRecords = async () => {
  const res = await getRoutineList().catch(() => ({ data: [] }))
  records.value = res.data || []

  const today = new Date().toISOString().split('T')[0]
  todayRecord.value = records.value.find(r => r.recordDate === today)

  if (todayRecord.value) {
    fillForm(todayRecord.value)
  } else {
    form.sleepStart = ''
    form.sleepEnd = ''
    form.breakfast = ''
    form.lunch = ''
    form.dinner = ''
    form.snack = ''
    form.notes = ''
  }

  await initCharts()
}

onMounted(async () => {
  await loadRecords()
})
</script>

<style scoped>
.btn-sm {
  padding: 4px 10px;
  font-size: 12px;
}
</style>