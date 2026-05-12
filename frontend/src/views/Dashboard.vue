<template>
  <div class="dashboard">
    <h2>仪表盘</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <el-statistic title="笔记总数" :value="stats.noteCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="分类数" :value="stats.categoryCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="标签数" :value="stats.tagCount" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="知识关联" :value="stats.relationCount" />
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>最近笔记</span>
          <el-button text type="primary" @click="$router.push('/notes')">查看全部</el-button>
        </div>
      </template>
      <el-empty v-if="recentNotes.length === 0" description="暂无笔记，去写第一条吧">
        <el-button type="primary" @click="$router.push('/notes/new')">新建笔记</el-button>
      </el-empty>
      <el-table v-else :data="recentNotes" style="width: 100%">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="categoryName" label="分类" width="150" />
        <el-table-column prop="updateTime" label="更新时间" width="170" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button text type="primary" @click="$router.push(`/notes/${row.id}`)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDashboardStats } from '@/api/dashboard'

const stats = reactive({
  noteCount: 0,
  categoryCount: 0,
  tagCount: 0,
  relationCount: 0
})

const recentNotes = ref([])

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    const data = res.data
    stats.noteCount = data.noteCount
    stats.categoryCount = data.categoryCount
    stats.tagCount = data.tagCount
    stats.relationCount = data.relationCount
    recentNotes.value = data.recentNotes || []
  } catch {}
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
