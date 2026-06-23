<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>&#127942; 成就徽章墙</h1>
        <p>解锁健康生活方式，收集专属荣誉徽章</p>
      </div>
      <div>
        <span class="badge badge-teal" style="font-size:0.9rem;padding:8px 18px;">
          已解锁 <strong>{{ earnedCount }}</strong> / <strong>{{ totalCount }}</strong>
        </span>
      </div>
    </div>

    <div class="card" style="margin-bottom:24px;">
      <div style="display:flex;align-items:center;gap:20px;flex-wrap:wrap;">
        <div style="font-size:3rem;">&#127942;</div>
        <div style="flex:1;">
          <div style="font-weight:700;font-size:1.1rem;margin-bottom:4px;">成就收集进度</div>
          <div class="progress-bar" style="margin-bottom:6px;">
            <div class="progress-fill green" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <div class="progress-label">
            <span class="current">{{ earnedCount }} / {{ totalCount }} 已解锁</span>
            <span class="target">{{ progressPercent }}%</span>
          </div>
        </div>
      </div>
    </div>

    <div class="badge-grid">
      <div v-for="(b, i) in badgeList" :key="b.type" class="badge-card" :class="{ earned: unlockedMap[b.type], locked: !unlockedMap[b.type], 'animate-fade-in-up': true }" :style="{ animationDelay: (i % 6) * 0.1 + 's' }">
        <div class="badge-status">{{ unlockedMap[b.type] ? '&#9989;' : '&#128274;' }}</div>
        <span class="badge-icon" :style="{ color: b.color }">{{ b.icon }}</span>
        <div class="badge-name">{{ b.name }}</div>
        <div class="badge-desc">{{ b.desc }}</div>
      </div>
    </div>

    <div v-if="earnedCount === totalCount" class="tip-card" style="margin-top:24px;background:linear-gradient(135deg, #e8f5e9 0%, #fff9c4 50%, #f3e5f5 100%);">
      <div class="tip-icon">&#127881;</div>
      <div class="tip-text" style="font-weight:700;font-size:1rem;">
        恭喜！你已经解锁了全部 {{ totalCount }} 枚成就徽章，是真正的健康达人！
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAchievementList } from '@/api'

const achievements = ref([])
const unlockedMap = ref({})

const badgeDefinitions = [
  { type: 'FIRST_CHECKIN', name: '初次打卡', icon: '🎉', desc: '完成第一次健康打卡', color: '#4caf7c' },
  { type: 'STREAK_7', name: '三天坚持', icon: '🔥', desc: '连续打卡3天', color: '#ff9800' },
  { type: 'STREAK_30', name: '一周达人', icon: '⭐', desc: '连续打卡7天', color: '#ffc107' },
  { type: 'STREAK_100', name: '半月坚持', icon: '💎', desc: '连续打卡14天', color: '#f44336' },
  { type: 'WEIGHT_GOAL', name: '月度王者', icon: '👑', desc: '连续打卡30天', color: '#9c27b0' },
  { type: 'STEPS_MASTER', name: '万步达人', icon: '🏃', desc: '单日步数超过10000步', color: '#2196f3' },
  { type: 'WATER_MASTER', name: '饮水充足', icon: '💧', desc: '单日饮水达到8杯', color: '#00bcd4' },
  { type: 'EXERCISE_MASTER', name: '运动健将', icon: '⚽', desc: '单日运动超过60分钟', color: '#ff5722' },
  { type: 'SLEEP_MASTER', name: '开心达人', icon: '😊', desc: '累计5天心情为开心', color: '#e91e63' },
  { type: 'PERFECT_DAY', name: '优质睡眠', icon: '😴', desc: '睡眠质量达到"很好"', color: '#3f51b5' },
  { type: 'SCORE_90', name: '月度全勤', icon: '📅', desc: '累计打卡超过30天', color: '#009688' },
  { type: 'MEMBER_30', name: '体重达标', icon: '🏆', desc: '体重达到目标值', color: '#8bc34a' }
]

const totalCount = computed(() => badgeDefinitions.length)

const earnedCount = computed(() => {
  return Object.values(unlockedMap.value).filter(v => v === true).length
})

const progressPercent = computed(() => {
  return Math.round((earnedCount.value / totalCount.value) * 100)
})

const badgeList = computed(() => badgeDefinitions)

onMounted(async () => {
  try {
    const res = await getAchievementList().catch(() => ({ data: [] }))
    const data = res.data || []
    
    data.forEach(a => {
      unlockedMap.value[a.type] = a.unlocked || a.earned
    })
  } catch { /* ignore */ }
})
</script>

<style scoped>
.badge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}
.badge-card {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  padding: 20px;
  text-align: center;
  transition: all var(--transition-normal);
  border: 2px solid var(--border-color);
  position: relative;
}
.badge-card.earned {
  border-color: rgba(46,125,82,0.3);
  background: rgba(46,125,82,0.03);
}
.badge-card.locked {
  opacity: 0.5;
}
.badge-status {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 0.8rem;
}
.badge-icon {
  font-size: 2.8rem;
  display: block;
  margin-bottom: 10px;
}
.badge-name {
  font-size: 1rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 6px;
}
.badge-desc {
  font-size: 0.8rem;
  color: var(--text-secondary);
  line-height: 1.4;
}
</style>