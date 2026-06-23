<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#9878; 体重管理</h1>
        <p>科学管理体重，可视化变化趋势</p>
      </div>
      <span v-if="bmiInfo" class="badge-tag" :style="{ background: bmiColor }">{{ bmiInfo }}</span>
    </div>

    <!-- BMI 提示卡片 -->
    <div v-if="bmiTip" class="tip-card" :style="{ background: bmiColor + '15', borderLeft: '4px solid ' + bmiColor }" style="margin-bottom:20px;">
      <div class="tip-icon" style="font-size:1.8rem;">&#9878;</div>
      <div class="tip-text"><strong>{{ bmiInfo }}</strong> &nbsp; {{ bmiTipText }}</div>
    </div>

    <!-- 录入表单 -->
    <div class="card animate-fade-in-up stagger-1" style="margin-bottom:22px;">
      <div class="card-title">&#10133; 记录体重</div>
      <div class="form-row" style="align-items:flex-end;">
        <div class="form-group">
          <label class="form-label">&#128197; 日期</label>
          <input v-model="addForm.recordDate" type="date" class="form-control">
        </div>
        <div class="form-group">
          <label class="form-label">&#9878; 体重（kg）</label>
          <input v-model.number="addForm.weight" type="number" class="form-control" step="0.1" min="20" max="300" placeholder="例如：65.5" required>
        </div>
        <div v-if="targetWeight" class="form-group" style="flex:0;">
          <div style="font-size:0.76rem;color:var(--text-muted);">目标体重</div>
          <div style="font-weight:700;color:var(--primary-mid);">{{ targetWeight.toFixed(1) }} kg</div>
        </div>
        <div class="form-group" style="flex:0;">
          <button class="btn btn-primary" @click="handleAdd" :disabled="addLoading">{{ addLoading ? '添加中...' : '&#10133; 记录体重' }}</button>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div v-if="records.length" class="stats-grid-4" style="display:grid;grid-template-columns:repeat(4,1fr);gap:18px;margin-bottom:22px;">
      <div class="stat-card">
        <div class="stat-icon green">&#9878;</div>
        <div class="stat-info">
          <div class="stat-value">{{ latestWeight }}<span class="unit"> kg</span></div>
          <div class="stat-label">最新体重 ({{ records[0]?.recordDate }})</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon teal">&#128200;</div>
        <div class="stat-info">
          <div class="stat-value" :style="{ color: totalChange >= 0 ? '#e53935' : '#2e7d52' }">
            {{ totalChange >= 0 ? '+' : '' }}{{ totalChange }}<span class="unit"> kg</span>
          </div>
          <div class="stat-label">累计变化（起始 {{ records[records.length - 1]?.recordDate }}）</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon amber">&#128202;</div>
        <div class="stat-info">
          <div class="stat-value">{{ records.length }}</div>
          <div class="stat-label">记录次数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon blue">&#127919;</div>
        <div class="stat-info">
          <div class="stat-value stat-value-sm">{{ weightMin }} ~ {{ weightMax }}</div>
          <div class="stat-label">体重范围 (kg)</div>
        </div>
      </div>
    </div>

    <!-- 趋势图 -->
    <div v-if="records.length" class="card" style="margin-bottom:22px;">
      <div class="card-title">&#128200; 体重变化趋势</div>
      <div class="chart-container">
        <canvas id="weightChart"></canvas>
      </div>
    </div>

    <!-- 历史记录表 -->
    <div v-if="records.length" class="card">
      <div class="card-title">&#128197; 历史记录</div>
      <div class="table-container">
        <table>
          <thead><tr><th>日期</th><th>体重 (kg)</th><th>较前次变化</th><th>与目标差距</th></tr></thead>
          <tbody>
            <tr v-for="(r, index) in reversedRecords" :key="r.id">
              <td>{{ r.recordDate }}</td>
              <td><strong>{{ parseFloat(r.weight).toFixed(1) }}</strong></td>
              <td>
                <template v-if="index < reversedRecords.length - 1">
                  <span :style="{ color: r.diff > 0 ? '#e53935' : '#2e7d52' }">{{ r.diff >= 0 ? '+' : '' }}{{ r.diff }} kg</span>
                </template>
                <template v-else>
                  <span style="color:var(--text-muted);">起点</span>
                </template>
              </td>
              <td>
                <template v-if="targetWeight">
                  <span :style="{ color: getGapColor(r.weight) }">
                    {{ getGapValue(r.weight) }} kg {{ getGapIcon(r.weight) }}
                  </span>
                </template>
                <template v-else>-</template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-else class="empty-state">
      <div class="icon">&#9878;</div>
      <p>还没有体重记录</p>
      <p style="font-size:0.86rem;color:var(--text-muted);">在上方录入第一条体重数据，开始科学管理体重吧！</p>
    </div>

    <router-link to="/checkin" class="fab" id="fabBtn" title="快速打卡">&#9989;</router-link>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { getWeightList, addWeight, deleteWeight, getGoals } from '@/api'
import { ElMessage } from 'element-plus'

const records = ref([])
const addLoading = ref(false)
const targetWeight = ref(null)
const addForm = ref({ weight: null, recordDate: new Date().toISOString().slice(0,10) })
let weightChart = null

const latestWeight = computed(() => {
  if (!records.value.length) return '--'
  return parseFloat(records.value[0].weight).toFixed(1)
})
const totalChange = computed(() => {
  if (records.value.length < 2) return '0'
  return (parseFloat(records.value[0].weight) - parseFloat(records.value[records.value.length - 1].weight)).toFixed(1)
})
const weightMin = computed(() => {
  if (!records.value.length) return '--'
  const weights = records.value.map(r => parseFloat(r.weight))
  return Math.min(...weights).toFixed(1)
})
const weightMax = computed(() => {
  if (!records.value.length) return '--'
  const weights = records.value.map(r => parseFloat(r.weight))
  return Math.max(...weights).toFixed(1)
})
const bmiValue = computed(() => {
  if (!records.value[0]?.bmi) return '--'
  return parseFloat(records.value[0].bmi).toFixed(1)
})
const bmiColor = computed(() => {
  if (!records.value[0]?.bmi) return '#2e7d52'
  const bmi = parseFloat(records.value[0].bmi)
  if (bmi < 18.5) return '#ff9800'
  if (bmi < 24) return '#2e7d52'
  if (bmi < 28) return '#f57c00'
  return '#e53935'
})
const bmiInfo = computed(() => {
  if (!records.value[0]?.bmi) return null
  const bmi = parseFloat(records.value[0].bmi)
  const cat = bmi < 18.5 ? '偏瘦' : bmi < 24 ? '正常' : bmi < 28 ? '偏胖' : '肥胖'
  return `BMI ${bmi.toFixed(1)} · ${cat}`
})
const bmiTipText = computed(() => {
  if (!records.value[0]?.bmi) return null
  const bmi = parseFloat(records.value[0].bmi)
  if (bmi < 18.5) return '体重偏低，建议适当增加营养摄入，配合力量训练增加肌肉量。'
  if (bmi < 24) return '体重在正常范围内，保持当前饮食与运动习惯，身体状态良好！'
  if (bmi < 28) return '体重略高，建议控制饮食热量，增加有氧运动，每周3-5次。'
  return '体重偏高，建议咨询医生或营养师制定减重计划，注意饮食与运动。'
})
const bmiTip = computed(() => !!records.value[0]?.bmi)

const reversedRecords = computed(() => {
  const reversed = [...records.value].reverse()
  return reversed.map((r, i) => ({
    ...r,
    diff: i < reversed.length - 1 
      ? (parseFloat(r.weight) - parseFloat(reversed[i + 1].weight)).toFixed(1)
      : null
  }))
})

const getGapColor = (weight) => {
  if (!targetWeight.value) return '#90a4ae'
  const gap = Math.abs(parseFloat(weight) - targetWeight.value)
  if (gap < 1) return '#2e7d52'
  if (gap < 3) return '#ff9800'
  return '#e53935'
}

const getGapValue = (weight) => {
  if (!targetWeight.value) return '-'
  const gap = parseFloat(weight) - targetWeight.value
  return (gap >= 0 ? '+' : '') + gap.toFixed(1)
}

const getGapIcon = (weight) => {
  if (!targetWeight.value) return ''
  const gap = Math.abs(parseFloat(weight) - targetWeight.value)
  if (gap < 0.5) return '&#9989;'
  return parseFloat(weight) < targetWeight.value ? '&#128071;' : '&#128070;'
}

const handleAdd = async () => {
  if (!addForm.value.weight) { ElMessage.warning('请输入体重'); return }
  addLoading.value = true
  try {
    await addWeight(addForm.value)
    ElMessage.success('添加成功')
    addForm.value.weight = null
    await loadData()
    await initChart()
  } catch (e) { ElMessage.error(e.message || '添加失败') }
  finally { addLoading.value = false }
}

const deleteRecord = async (id) => {
  try {
    await deleteWeight(id)
    ElMessage.success('删除成功')
    records.value = records.value.filter(r => r.id !== id)
    await initChart()
  } catch (e) { ElMessage.error(e.message || '删除失败') }
}

const initChart = async () => {
  await nextTick()
  const canvas = document.getElementById('weightChart')
  if (!canvas || records.value.length < 2) return

  if (weightChart) {
    weightChart.destroy()
    weightChart = null
  }

  const ctx = canvas.getContext('2d')
  const dates = records.value.map(r => r.recordDate)
  const weights = records.value.map(r => parseFloat(r.weight))
  const minW = Math.min(...weights) - 1
  const maxW = Math.max(...weights) + 1

  const datasets = [{
    label: '体重 (kg)',
    data: weights,
    borderColor: '#2e7d52',
    backgroundColor: 'rgba(46,125,82,0.08)',
    fill: true,
    tension: 0.35,
    pointBackgroundColor: '#2e7d52',
    pointBorderColor: '#fff',
    pointBorderWidth: 2,
    pointRadius: 3,
    pointHoverRadius: 6,
    borderWidth: 2.5
  }]

  if (targetWeight.value) {
    const targetW = parseFloat(targetWeight.value)
    datasets.push({
      label: '目标体重 ' + targetW.toFixed(1) + 'kg',
      data: Array(weights.length).fill(targetW),
      borderColor: '#ff9800',
      backgroundColor: 'rgba(255,152,0,0.05)',
      borderDash: [6, 4],
      borderWidth: 2,
      pointRadius: 0,
      fill: false
    })
  }

  weightChart = new Chart(ctx, {
    type: 'line',
    data: { labels: dates, datasets },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      interaction: { intersect: false, mode: 'index' },
      plugins: {
        legend: { position: 'bottom', labels: { usePointStyle: true, boxWidth: 8, padding: 14 } },
        tooltip: { callbacks: { label: function(c) { return c.dataset.label + ': ' + c.parsed.y.toFixed(1) + ' kg'; } } }
      },
      scales: {
        y: { min: Math.floor(minW), max: Math.ceil(maxW), grid: { color: 'rgba(0,0,0,0.04)' } },
        x: { grid: { display: false } }
      }
    }
  })
}

const loadData = async () => {
  try {
    const [res, goalRes] = await Promise.all([
      getWeightList().catch(() => ({ data: [] })),
      getGoals().catch(() => ({ data: [] }))
    ])
    records.value = res.data || []

    const goals = goalRes.data || []
    const weightGoal = goals.find(g => g.goalType === 'weight')
    if (weightGoal?.targetWeight) {
      targetWeight.value = parseFloat(weightGoal.targetWeight)
    }
  } catch { /* ignore */ }
}

onMounted(async () => {
  await loadData()
  if (records.value.length >= 2) {
    await initChart()
  }
})
</script>

<style scoped>
.badge {
  display: inline-block;
  padding: 5px 14px;
  border-radius: var(--radius-full);
  font-size: 0.76rem;
  font-weight: 600;
  background: linear-gradient(135deg, var(--primary-pale), #c8e6c9);
  color: var(--primary-mid);
}
</style>