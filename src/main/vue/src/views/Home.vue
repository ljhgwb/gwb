<template>
  <div>
    <!-- Hero Section -->
    <div class="hero-section">
      <h1>&#127807; 个人健康打卡管理系统</h1>
      <p>记录每一天 · 看见进步 · 拥抱健康生活</p>
      <button v-if="!todayCheckin" class="btn" @click="$router.push('/checkin')">&#9989; 立即打卡</button>
      <button v-else class="btn" @click="$router.push('/checkin')" style="background:rgba(255,255,255,0.22);color:#fff;margin-top:8px;border:1px solid rgba(255,255,255,0.3);">&#9989; 修改今日记录</button>
      <div class="hero-stats">
        <div class="hero-stat">
          <div class="stat-num">{{ totalUsers || '--' }}</div>
          <div class="stat-label">注册用户</div>
        </div>
        <div class="hero-stat">
          <div class="stat-num">&#127807;</div>
          <div class="stat-label">健康生活</div>
        </div>
        <div class="hero-stat">
          <div class="stat-num">&#128170;</div>
          <div class="stat-label">坚持打卡</div>
        </div>
        <div class="hero-stat">
          <div class="stat-num">&#128200;</div>
          <div class="stat-label">数据可视化</div>
        </div>
      </div>
    </div>

    <!-- 今日状态卡片 -->
    <div class="today-card" :class="{ checked: !!todayCheckin }" id="todayCard">
      <div class="check-status" id="todayCheckStatus">{{ todayCheckin ? '&#9989;' : '&#9200;' }}</div>
      <h2 id="todayCheckTitle">{{ todayCheckin ? '今日已打卡！' : '今天还没打卡哦' }}</h2>
      <p id="todayCheckDesc">
        <template v-if="todayCheckin">
          心情：{{ moodLabels[todayCheckin.mood] || '一般' }}<br>
          运动 {{ todayCheckin.exerciseDuration || 0 }}分钟 · 饮水 {{ todayCheckin.water || 0 }}ml · 步数 {{ todayCheckin.steps || 0 }}
        </template>
        <template v-else>快来记录今天的健康数据吧！</template>
      </p>
      <button v-if="!todayCheckin" class="btn btn-lg" @click="$router.push('/checkin')" style="background:rgba(255,255,255,0.22);color:#fff;margin-top:8px;border:1px solid rgba(255,255,255,0.3);">&#9989; 立即打卡</button>
      <button v-else class="btn btn-lg" @click="$router.push('/checkin')" style="background:rgba(255,255,255,0.22);color:#fff;margin-top:8px;border:1px solid rgba(255,255,255,0.3);">&#9998; 修改今日记录</button>
    </div>

    <!-- 统计卡片 + 健康评分 -->
    <div class="grid-2" style="margin-bottom:28px;">
      <!-- 健康评分环 -->
      <div class="health-score-card">
        <div style="font-size:0.9rem;font-weight:700;color:var(--text-secondary);margin-bottom:8px;">&#11088; 综合健康评分</div>
        <div class="score-ring" id="scoreRing">
          <svg width="160" height="160" viewBox="0 0 160 160">
            <circle class="bg" cx="80" cy="80" r="70"/>
            <circle class="fill" id="scoreCircle" cx="80" cy="80" r="70"
                    stroke="url(#scoreGradient)" stroke-dasharray="440" stroke-dashoffset="440"
                    :style="{ strokeDashoffset: 440 - (healthScore / 100 * 440) }"/>
            <defs>
              <linearGradient id="scoreGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#2e7d52"/>
                <stop offset="50%" stop-color="#4caf7c"/>
                <stop offset="100%" stop-color="#00897b"/>
              </linearGradient>
            </defs>
          </svg>
          <div class="score-value">
            <span id="scoreNum">{{ healthScore }}</span>
            <span class="label">分</span>
          </div>
        </div>
        <div class="score-grade" id="scoreGrade" style="background:var(--primary-pale);color:var(--primary-mid);">{{ scoreGrade }}</div>
        <div style="font-size:0.76rem;color:var(--text-muted);margin-top:8px;">
          连续打卡 <strong>{{ currentStreak }}</strong> 天 | 累计 <strong>{{ totalCheckins }}</strong> 天
        </div>
      </div>

      <!-- 统计卡片组 -->
      <div style="display:flex;flex-direction:column;gap:16px;">
        <div class="stat-card animate-fade-in-up stagger-1 clickable" @click="$router.push('/checkin')">
          <div class="stat-icon green">&#128293;</div>
          <div class="stat-info">
            <div class="stat-value" id="totalCheckinDays">{{ totalCheckins }}<span class="unit">天</span></div>
            <div class="stat-label">累计打卡</div>
            <div class="stat-delta positive" id="streakInfo">&#128170; 连续 {{ currentStreak }} 天</div>
          </div>
        </div>
        <div class="stat-card animate-fade-in-up stagger-2 clickable" @click="$router.push('/weight')">
          <div class="stat-icon teal">&#9878;</div>
          <div class="stat-info">
            <div class="stat-value" id="latestWeight">{{ latestWeight ? latestWeight.toFixed(1) : '--' }}</div>
            <div class="stat-label">最新体重</div>
            <div class="stat-delta neutral" id="bmiInfo">{{ bmiInfo }}</div>
          </div>
        </div>
        <div v-if="latestAchievement" class="stat-card animate-fade-in-up stagger-3 clickable" @click="$router.push('/achievements')">
          <div class="stat-icon purple">&#127942;</div>
          <div class="stat-info">
            <div class="stat-value stat-value-sm" id="latestBadgeName">{{ latestAchievement.icon }} {{ latestAchievement.name }}</div>
            <div class="stat-label" id="badgeCountInfo">最新解锁成就 · 共 {{ earnedAchievements.length }}/{{ totalAchievements }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 本周概览 -->
    <div class="card" style="margin-bottom:24px;" id="weekOverviewCard">
      <div class="card-header">
        <div class="card-title"><span class="icon">&#128197;</span> 本周健康概览</div>
        <button class="btn btn-ghost btn-sm" @click="$router.push('/report')">查看周报 &#10132;</button>
      </div>
      <div class="stats-grid-4">
        <div style="text-align:center;padding:10px;">
          <div class="stat-value" id="weekDays" style="font-size:1.8rem;color:var(--primary-mid);">{{ weekData.checkinDays || 0 }}<span style="font-size:0.7rem;">天</span></div>
          <div style="font-size:0.76rem;color:var(--text-muted);">打卡天数</div>
        </div>
        <div style="text-align:center;padding:10px;">
          <div class="stat-value" id="weekAvgEx" style="font-size:1.8rem;color:#f4511e;">{{ Math.round(weekData.avgExercise || 0) }}<span style="font-size:0.7rem;">min</span></div>
          <div style="font-size:0.76rem;color:var(--text-muted);">日均运动</div>
        </div>
        <div style="text-align:center;padding:10px;">
          <div class="stat-value" id="weekAvgWater" style="font-size:1.8rem;color:#1e88e5;">{{ Math.round(weekData.avgWater || 0) }}<span style="font-size:0.7rem;">ml</span></div>
          <div style="font-size:0.76rem;color:var(--text-muted);">日均饮水</div>
        </div>
        <div style="text-align:center;padding:10px;">
          <div class="stat-value" id="weekAvgSteps" style="font-size:1.8rem;color:#43a047;">{{ Math.round(weekData.avgSteps || 0) }}<span style="font-size:0.7rem;">步</span></div>
          <div style="font-size:0.76rem;color:var(--text-muted);">日均步数</div>
        </div>
      </div>
    </div>

    <!-- 健康小贴士 -->
    <div class="tip-card" style="margin-bottom:24px;" id="dailyTip">
      <div class="tip-icon">&#128161;</div>
      <div class="tip-text" id="tipText">{{ randomTip }}</div>
    </div>

    <!-- 功能入口卡片 -->
    <div class="page-header">
      <div class="page-header-left">
        <h1>核心功能</h1>
        <p>全方位管理您的健康数据</p>
      </div>
    </div>

    <div class="grid-3">
      <router-link to="/checkin" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-1" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#9989;</div>
          <div class="card-title">每日打卡</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">记录心情、运动、饮水与步数，养成健康好习惯。</p>
        </div>
      </router-link>
      <router-link to="/weight" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-2" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#9878;</div>
          <div class="card-title">体重管理</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">追踪体重变化趋势，BMI指数分析，科学身材管理。</p>
        </div>
      </router-link>
      <router-link to="/routine" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-3" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#127769;</div>
          <div class="card-title">作息饮食</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">睡眠质量监测，三餐饮食管理，改善生活规律。</p>
        </div>
      </router-link>
    </div>

    <div class="grid-3" style="margin-top:20px;">
      <router-link to="/goals" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-4" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#127919;</div>
          <div class="card-title">健康目标</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">设定专属目标，体重/步数/饮水/运动个性化管理。</p>
        </div>
      </router-link>
      <router-link to="/achievements" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-5" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#127942;</div>
          <div class="card-title">成就徽章</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">解锁12枚健康成就徽章，记录每一个里程碑。</p>
        </div>
      </router-link>
      <router-link to="/report" style="text-decoration:none;color:inherit;">
        <div class="card animate-fade-in-up stagger-6" style="cursor:pointer;">
          <div style="font-size:2.8rem;margin-bottom:14px;">&#128200;</div>
          <div class="card-title">健康周报</div>
          <p style="color:var(--text-secondary);font-size:0.86rem;">每周自动生成健康数据报告，全面了解身体状况。</p>
        </div>
      </router-link>
    </div>

    <router-link to="/checkin" class="fab" id="fabBtn" title="快速打卡">&#9989;</router-link>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserInfo, getTodayCheckin, getCheckinStats, getWeightList, getAchievementList, getCheckinHistory, getWeeklyReport, getHealthTip, getTotalUsers } from '@/api'

const userInfo = ref(null)
const todayCheckin = ref(null)
const totalCheckins = ref(0)
const currentStreak = ref(0)
const achievementsCount = ref(0)
const healthScore = ref(0)
const latestWeight = ref(null)
const bmiInfo = ref('--')
const earnedAchievements = ref([])
const totalAchievements = ref(0)
const latestAchievement = ref(null)
const weekData = ref({ checkinDays: 0, avgExercise: 0, avgWater: 0, avgSteps: 0 })
const totalUsers = ref('--')

const moodLabels = { happy: '😊开心', normal: '😐一般', sad: '😢难过', excited: '😆兴奋', tired: '😫疲惫', angry: '😠生气' }

const tips = [
  '每天喝8杯水（约2升），保持身体水分平衡，促进新陈代谢。',
  '建议每天饮用1500-2000ml水，保持身体水分平衡。',
  '适度运动每周3-5次，每次30分钟以上，有益心血管健康。',
  '保持良好心态，积极乐观面对生活，是健康的基石。',
  '定期体检，早发现、早预防、早治疗。',
  '每天保持7-8小时睡眠，有助于身体恢复和免疫力提升。'
]
const randomTip = computed(() => tips[Math.floor(Math.random() * tips.length)])

const scoreGrade = computed(() => {
  const score = healthScore.value
  if (score >= 90) return '优秀'
  if (score >= 80) return '良好'
  if (score >= 70) return '中等'
  if (score >= 60) return '及格'
  return '需努力'
})

onMounted(async () => {
  try {
    const [userRes, todayRes, statsRes, weightRes, achieveRes, historyRes, weekRes, tipRes] = await Promise.all([
      getUserInfo().catch(() => ({ data: null })),
      getTodayCheckin().catch(() => ({ data: null })),
      getCheckinStats().catch(() => ({ data: {} })),
      getWeightList().catch(() => ({ data: [] })),
      getAchievementList().catch(() => ({ data: [] })),
      getCheckinHistory().catch(() => ({ data: [] })),
      getWeeklyReport().catch(() => ({ data: {} })),
      getHealthTip().catch(() => ({ data: { content: tips[0] } }))
    ])
    userInfo.value = userRes.data
    todayCheckin.value = todayRes.data
    totalCheckins.value = statsRes.data?.totalCheckins || 0
    currentStreak.value = statsRes.data?.currentStreak || 0
    achievementsCount.value = statsRes.data?.achievementsCount || 0
    healthScore.value = Math.round(statsRes.data?.totalScore || 0)

    const weights = weightRes.data || []
    if (weights.length > 0) {
      const latest = weights[weights.length - 1]
      latestWeight.value = parseFloat(latest.weight)
      if (latest.bmi) {
        const bmi = parseFloat(latest.bmi)
        const bmiCat = bmi < 18.5 ? '偏瘦' : bmi < 24 ? '正常' : bmi < 28 ? '偏胖' : '肥胖'
        bmiInfo.value = `BMI ${bmi.toFixed(1)} · ${bmiCat}`
      }
    }

    const achievements = achieveRes.data || []
    earnedAchievements.value = achievements.filter(a => a.earned || a.unlocked)
    totalAchievements.value = achievements.length
    if (earnedAchievements.value.length > 0) {
      latestAchievement.value = earnedAchievements.value[earnedAchievements.value.length - 1]
    }

    // 处理周报数据 - 后端返回WeeklyReportVO结构
    const weekReport = weekRes.data || {}
    weekData.value = {
      checkinDays: weekReport.checkinDays || 0,
      avgExercise: parseFloat(weekReport.avgExercise) || 0,
      avgWater: parseFloat(weekReport.avgWater) || 0,
      avgSteps: parseFloat(weekReport.avgSteps) || 0
    }
    
    // 修复健康评分 - 从healthScore.totalScore获取
    if (weekReport.healthScore?.totalScore) {
      healthScore.value = Math.round(weekReport.healthScore.totalScore)
    } else if (statsRes.data?.totalScore) {
      healthScore.value = Math.round(statsRes.data.totalScore)
    }

    // 加载注册用户总数（所有登录用户可见）
    const totalUsersRes = await getTotalUsers().catch(() => ({ data: null }))
    if (totalUsersRes?.data) {
      totalUsers.value = totalUsersRes.data
    }
  } catch { /* ignore */ }
})
</script>

<style scoped>
/* 组件样式继承全局 */
</style>