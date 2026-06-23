<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#127919; 健康目标设置</h1>
        <p>设定专属健康目标，让每一天都更有方向</p>
      </div>
    </div>

    <div class="grid-2">
      <div class="card">
        <div class="card-title"><span class="icon">&#9881;</span> 目标设定</div>
        <form @submit.prevent="handleSave">
          <div class="form-group">
            <label>&#9878; 目标体重（kg）</label>
            <input v-model.number="form.weight" type="number" class="form-control" step="0.1" min="30" max="200"
                   placeholder="例如：65.0">
            <div class="form-hint">设为目标体重后，系统将根据实际数据评估达标情况。设0表示不追踪该目标。</div>
          </div>
          <div class="form-group">
            <label>&#128694; 目标步数（步/天）</label>
            <input v-model.number="form.steps" type="number" class="form-control" min="1000" max="50000" step="500"
                   placeholder="推荐8000步">
          </div>
          <div class="form-group">
            <label>&#128167; 目标饮水量（杯/天）</label>
            <input v-model.number="form.water" type="number" class="form-control" min="1" max="30"
                   placeholder="推荐8杯">
          </div>
          <div class="form-group">
            <label>&#127947; 目标运动时长（分钟/天）</label>
            <input v-model.number="form.exercise" type="number" class="form-control" min="5" max="300" step="5"
                   placeholder="推荐30分钟">
          </div>
          <div class="form-group">
            <label>&#127769; 目标睡眠时长（小时/天）</label>
            <input v-model.number="form.sleep" type="number" class="form-control" step="0.5" min="4" max="14"
                   placeholder="推荐8小时">
          </div>
          <button type="submit" class="btn btn-primary btn-block btn-lg" :disabled="loading">{{ loading ? '保存中...' : '&#128260; 保存目标' }}</button>
        </form>
      </div>

      <div>
        <div class="card" style="margin-bottom:18px;">
          <div class="card-title"><span class="icon">&#128200;</span> 当前目标概览</div>
          <div id="goalPreview" style="display:flex;flex-direction:column;gap:14px;">
            <p v-if="!hasGoals" style="color:var(--text-muted);text-align:center;padding:20px 0;">&#127919; 尚未设置健康目标，<br>在左侧表单中设定你的专属目标吧！</p>
            <template v-else>
              <div v-if="form.weight > 0" class="goal-item">
                <span class="goal-icon">&#9878;</span>
                <div class="goal-info">
                  <span class="goal-label">目标体重</span>
                  <span class="goal-value">{{ form.weight.toFixed(1) }} kg</span>
                </div>
              </div>
              <div v-if="form.steps > 0" class="goal-item">
                <span class="goal-icon">&#128694;</span>
                <div class="goal-info">
                  <span class="goal-label">每日步数</span>
                  <span class="goal-value">{{ form.steps }} 步</span>
                </div>
              </div>
              <div v-if="form.water > 0" class="goal-item">
                <span class="goal-icon">&#128167;</span>
                <div class="goal-info">
                  <span class="goal-label">每日饮水</span>
                  <span class="goal-value">{{ form.water }} 杯</span>
                </div>
              </div>
              <div v-if="form.exercise > 0" class="goal-item">
                <span class="goal-icon">&#127947;</span>
                <div class="goal-info">
                  <span class="goal-label">每日运动</span>
                  <span class="goal-value">{{ form.exercise }} 分钟</span>
                </div>
              </div>
              <div v-if="form.sleep > 0" class="goal-item">
                <span class="goal-icon">&#127769;</span>
                <div class="goal-info">
                  <span class="goal-label">每日睡眠</span>
                  <span class="goal-value">{{ form.sleep }} 小时</span>
                </div>
              </div>
            </template>
          </div>
        </div>

        <div class="tip-card">
          <div class="tip-icon">&#128161;</div>
          <div class="tip-text">
            <strong>目标设定建议：</strong><br>
            世界卫生组织（WHO）建议成年人每周进行至少150分钟中等强度运动，每天步行不少于8000步，每日饮水量1.5-2升（约8杯），每晚保证7-9小时睡眠。
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getGoals, addGoal } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const form = reactive({ weight: 0, steps: 8000, water: 8, exercise: 30, sleep: 8 })

const hasGoals = computed(() => {
  return form.weight > 0 || form.steps > 0 || form.water > 0 || form.exercise > 0 || form.sleep > 0
})

const handleSave = async () => {
  loading.value = true
  try {
    const goals = []
    if (form.weight > 0) goals.push({ goalType: 'weight', targetWeight: form.weight })
    if (form.steps > 0) goals.push({ goalType: 'steps', targetSteps: form.steps })
    if (form.water > 0) goals.push({ goalType: 'water', targetWater: form.water })
    if (form.exercise > 0) goals.push({ goalType: 'exercise', targetExercise: form.exercise })
    if (form.sleep > 0) goals.push({ goalType: 'sleep', targetSleep: form.sleep })

    for (const goal of goals) {
      await addGoal(goal)
    }
    ElMessage.success('目标保存成功！')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    loading.value = false
  }
}

const loadGoals = async () => {
  try {
    const res = await getGoals()
    const list = res.data || []
    list.forEach(g => {
      if (g.goalType === 'weight') form.weight = parseFloat(g.targetWeight) || 0
      if (g.goalType === 'steps') form.steps = parseInt(g.targetSteps) || 8000
      if (g.goalType === 'water') form.water = parseInt(g.targetWater) || 8
      if (g.goalType === 'exercise') form.exercise = parseInt(g.targetExercise) || 30
      if (g.goalType === 'sleep') form.sleep = parseFloat(g.targetSleep) || 8
    })
  } catch { /* ignore */ }
}

onMounted(() => { loadGoals() })
</script>

<style scoped>
.form-hint {
  font-size: 0.76rem;
  color: var(--text-muted);
  margin-top: 4px;
}
.goal-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, rgba(232,245,233,0.5), rgba(224,242,241,0.5));
  border-radius: var(--radius-sm);
}
.goal-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}
.goal-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.goal-label {
  font-size: 0.88rem;
  color: var(--text-secondary);
  font-weight: 500;
}
.goal-value {
  font-size: 0.95rem;
  color: var(--primary-mid);
  font-weight: 700;
}
</style>