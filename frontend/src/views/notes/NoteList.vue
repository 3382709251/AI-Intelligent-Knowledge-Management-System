<template>
  <div class="note-list-page">
    <div class="page-header">
      <h2>笔记管理</h2>
      <el-button type="primary" @click="$router.push('/notes/new')">
        <el-icon><Plus /></el-icon>新建笔记
      </el-button>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="query" @submit.prevent="search">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索标题或内容" clearable @clear="search" style="width: 300px" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.categoryId" placeholder="分类筛选" clearable @change="search" style="width: 180px">
            <el-option
              v-for="cat in flatCategories"
              :key="cat.id"
              :label="cat.label"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px">
      <el-empty v-if="notes.length === 0 && !loading" description="暂无笔记，开始写第一条吧" />
      <el-table
        v-else
        v-loading="loading"
        :data="notes"
        style="width: 100%"
        @row-click="(row) => $router.push(`/notes/${row.id}`)"
      >
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="excerpt" label="摘要" min-width="300" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column label="标签" width="180">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags" :key="tag.id" size="small" style="margin-right: 4px">
              {{ tag.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click.stop="$router.push(`/notes/${row.id}/edit`)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button text type="danger" @click.stop>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap" v-if="total > query.size">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadNotes"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listNotes, deleteNote } from '@/api/note'
import { getCategoryTree } from '@/api/category'
import { ElMessage } from 'element-plus'

const notes = ref([])
const loading = ref(false)
const total = ref(0)
const flatCategories = ref([])

const query = reactive({
  keyword: '',
  categoryId: null,
  page: 1,
  size: 20
})

function flattenCategories(list, prefix = '') {
  const result = []
  for (const cat of list) {
    result.push({ id: cat.id, label: prefix + cat.name })
    if (cat.children && cat.children.length > 0) {
      result.push(...flattenCategories(cat.children, prefix + '  '))
    }
  }
  return result
}

async function loadCategories() {
  try {
    const res = await getCategoryTree()
    flatCategories.value = flattenCategories(res.data)
  } catch {}
}

async function loadNotes() {
  loading.value = true
  try {
    const res = await listNotes(query)
    notes.value = res.data.data
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteNote(id)
    ElMessage.success('删除成功')
    loadNotes()
  } catch {}
}

function search() {
  query.page = 1
  loadNotes()
}

onMounted(() => {
  loadCategories()
  loadNotes()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
