<template>
  <div class="learning-page">
    <h2>学习总结</h2>

    <el-row :gutter="20" v-loading="loading">
      <el-col :span="8">
        <el-card>
          <el-statistic title="累计笔记" :value="stats.totalNotes" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <el-statistic title="连续学习天数" :value="stats.currentStreak">
            <template #suffix>天</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <el-statistic title="最长连续记录" :value="stats.longestStreak">
            <template #suffix>天</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>本周趋势 ({{ stats.thisWeekNotes }} 篇)</template>
          <div class="chart-placeholder">
            <div v-for="(w, idx) in stats.weeklyTrend" :key="idx" class="bar-item">
              <div class="bar-label">{{ w.week }}</div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: barWidth(w.count) + '%' }">
                  <span v-if="w.count > 0">{{ w.count }}</span>
                </div>
              </div>
            </div>
            <el-empty v-if="!stats.weeklyTrend || stats.weeklyTrend.length === 0" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>分类分布</template>
          <div class="chart-placeholder">
            <div v-for="cat in stats.categoryDistribution" :key="cat.name" class="bar-item">
              <div class="bar-label">{{ cat.name }}</div>
              <div class="bar-track">
                <div class="bar-fill cat-bar" :style="{ width: catPercent(cat.count) + '%' }">
                  <span v-if="cat.count > 0">{{ cat.count }}</span>
                </div>
              </div>
            </div>
            <el-empty v-if="!stats.categoryDistribution || stats.categoryDistribution.length === 0" description="暂无分类数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLearningStats } from '@/api/learning'

const loading = ref(false)
const stats = reactive({
  totalNotes: 0,
  currentStreak: 0,
  longestStreak: 0,
  thisWeekNotes: 0,
  weeklyTrend: [],
  categoryDistribution: []
})

function barWidth(count) {
  const max = Math.max(...stats.weeklyTrend.map(w => w.count), 1)
  return Math.round((count / max) * 100)
}

function catPercent(count) {
  const max = Math.max(...stats.categoryDistribution.map(c => c.count), 1)
  return Math.round((count / max) * 100)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getLearningStats()
    Object.assign(stats, res.data)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.chart-placeholder {
  min-height: 200px;
}
.bar-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.bar-label {
  width: 60px;
  font-size: 12px;
  color: #909399;
  text-align: right;
  margin-right: 8px;
  flex-shrink: 0;
}
.bar-track {
  flex: 1;
  height: 22px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  background: #409eff;
  border-radius: 4px;
  display: flex;
  align-items: center;
  padding-left: 6px;
  font-size: 12px;
  color: #fff;
  min-width: 0;
  transition: width 0.5s ease;
}
.cat-bar {
  background: #67c23a;
}
</style>
