<template>
  <div class="archive-page">
    <h2>时间归档</h2>

    <el-card v-loading="loading">
      <el-empty v-if="!loading && archiveList.length === 0" description="暂无笔记" />
      <el-timeline v-else>
        <el-timeline-item
          v-for="item in archiveList"
          :key="`${item.year}-${item.month}`"
          :timestamp="`${item.year}年${item.month}月`"
          placement="top"
          type="primary"
          size="large"
        >
          <el-card shadow="hover" class="month-card" @click="toggleMonth(item)">
            <div class="month-header">
              <span>{{ item.count }} 篇笔记</span>
              <el-icon :class="{ rotated: expandedMonth === `${item.year}-${item.month}` }">
                <ArrowRight />
              </el-icon>
            </div>
          </el-card>

          <el-collapse-transition>
            <div v-if="expandedMonth === `${item.year}-${item.month}`" class="month-notes">
              <el-table :data="item.notes" size="small" style="width: 100%">
                <el-table-column prop="title" label="标题">
                  <template #default="{ row }">
                    <el-link type="primary" @click="$router.push(`/notes/${row.id}`)">
                      {{ row.title }}
                    </el-link>
                  </template>
                </el-table-column>
                <el-table-column prop="categoryName" label="分类" width="120" />
                <el-table-column prop="createTime" label="创建时间" width="170" />
              </el-table>
            </div>
          </el-collapse-transition>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArchive, getMonthNotes } from '@/api/archive'

const loading = ref(false)
const archiveList = ref([])
const expandedMonth = ref('')

async function loadArchive() {
  loading.value = true
  try {
    const res = await getArchive()
    archiveList.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function toggleMonth(item) {
  const key = `${item.year}-${item.month}`
  if (expandedMonth.value === key) {
    expandedMonth.value = ''
  } else {
    if (!item.notes) {
      const res = await getMonthNotes(item.year, item.month)
      item.notes = res.data.notes || []
    }
    expandedMonth.value = key
  }
}

onMounted(loadArchive)
</script>

<style scoped>
.month-card {
  cursor: pointer;
}
.month-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.month-header .el-icon {
  transition: transform 0.3s;
}
.month-header .el-icon.rotated {
  transform: rotate(90deg);
}
.month-notes {
  margin-top: 8px;
}
</style>
