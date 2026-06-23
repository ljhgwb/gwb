import request from '@/utils/request'

// ========== 用户 ==========
export const login = (data) => request.post('/user/login', data)
export const register = (data) => request.post('/user/register', data)
export const logout = () => request.post('/user/logout')
export const getUserInfo = () => request.get('/user/info')
export const updateUser = (data) => request.put('/user/profile', data)

// ========== 打卡 ==========
export const submitCheckin = (data) => request.post('/checkin', data)
export const getTodayCheckin = () => request.get('/checkin/today')
export const getCheckinHistory = (params) => request.get('/checkin/history', { params })
export const getCheckinStats = () => request.get('/checkin/stats')
export const getCheckinStreak = () => request.get('/checkin/streak')

// ========== 体重 ==========
export const getWeightList = () => request.get('/weight')
export const addWeight = (data) => request.post('/weight', data)
export const deleteWeight = (id) => request.delete(`/weight/${id}`)
export const getLatestWeight = () => request.get('/weight/latest')

// ========== 作息 ==========
export const getRoutineList = () => request.get('/routine')
export const getTodayRoutine = () => request.get('/routine/today')
export const addRoutine = (data) => request.post('/routine', data)
export const deleteRoutine = (id) => request.delete(`/routine/${id}`)

// ========== 目标 ==========
export const getGoals = () => request.get('/goal')
export const addGoal = (data) => request.post('/goal', data)

// ========== 成就 ==========
export const getAchievementList = () => request.get('/achievement')

// ========== 周报 ==========
export const getWeeklyReport = () => request.get('/report/weekly')

// ========== 健康评分 ==========
export const getHealthScore = () => request.get('/score')

// ========== 健康小贴士 ==========
export const getHealthTip = () => request.get('/health-tip/random')

// ========== 管理员 ==========
export const getAdminUsers = (params) => request.get('/admin/users', { params })
export const getAdminStats = () => request.get('/admin/stats')
export const getTotalUsers = () => request.get('/admin/total-users')
export const deleteAdminUser = (id) => request.delete(`/admin/users/${id}`)
