<template>
  <div>
    <div class="page-header">
      <div class="page-header-left">
        <h1>用户管理</h1>
        <p>管理系统用户账号</p>
      </div>
    </div>

    <div class="card">
      <div class="card-header"><span class="card-title">&#128100; 用户列表</span></div>
      <div v-if="users.length" class="table-container" style="margin-top:16px;">
        <table>
          <thead><tr><th>ID</th><th>用户名</th><th>昵称</th><th>角色</th><th>注册时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="u in users" :key="u.id">
              <td>{{ u.id }}</td>
              <td>{{ u.username }}</td>
              <td>{{ u.nickname || '--' }}</td>
              <td><span :class="u.role === 'ADMIN' ? 'badge-purple' : 'badge-info'" class="badge-tag">{{ u.role }}</span></td>
              <td>{{ u.createdAt }}</td>
              <td>
                <button v-if="u.role !== 'ADMIN'" class="btn btn-danger btn-sm" @click="handleDelete(u.id)">删除</button>
                <span v-else style="color:var(--text-muted);font-size:12px;">系统账号</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state"><p>暂无用户数据</p></div>

      <!-- 分页 -->
      <div style="margin-top:20px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
        <div style="color:var(--text-muted);font-size:14px;">共 {{ total }} 条</div>
        <div style="display:flex;gap:8px;">
          <button class="btn btn-outline btn-sm" :disabled="currentPage <= 1" @click="currentPage--; loadData()">上一页</button>
          <span style="padding:6px 12px;background:var(--primary-pale);border-radius:var(--radius-sm);">{{ currentPage }} / {{ totalPages }}</span>
          <button class="btn btn-outline btn-sm" :disabled="currentPage >= totalPages" @click="currentPage++; loadData()">下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAdminUsers, deleteAdminUser } from '@/api'
import { ElMessage } from 'element-plus'

const users = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const loadData = async () => {
  try {
    const res = await getAdminUsers({ page: currentPage.value, size: pageSize.value })
    users.value = res.data?.records || res.data || []
    total.value = res.data?.total || 0
  } catch { /* ignore */ }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该用户吗？')) return
  try {
    await deleteAdminUser(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { ElMessage.error(e.message || '删除失败') }
}

onMounted(() => { loadData() })
</script>

<style scoped>
</style>