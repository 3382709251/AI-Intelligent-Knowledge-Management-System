<template>
  <div class="note-detail-page">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>返回
      </el-button>
      <div>
        <el-button @click="$router.push(`/notes/${note.id}/edit`)">编辑</el-button>
        <el-popconfirm title="确定删除？" @confirm="handleDelete">
          <template #reference>
            <el-button type="danger">删除</el-button>
          </template>
        </el-popconfirm>
      </div>
    </div>

    <el-card v-loading="loading">
      <template #header>
        <div class="note-header">
          <h1>{{ note.title }}</h1>
          <div class="note-meta">
            <el-tag v-if="note.categoryName" style="margin-right: 8px">{{ note.categoryName }}</el-tag>
            <el-tag v-for="tag in note.tags" :key="tag.id" type="info" size="small" style="margin-right: 4px">
              {{ tag.name }}
            </el-tag>
            <span class="meta-time">更新于 {{ note.updateTime }}</span>
          </div>
        </div>
      </template>

      <MarkdownPreview :content="note.content" />
    </el-card>

    <!-- AI Summary Panel -->
    <el-card v-if="aiSummary" style="margin-top: 16px">
      <template #header>
        <span><el-icon><Document /></el-icon> AI 摘要</span>
        <el-button text size="small" style="float: right" @click="loadSummary">刷新</el-button>
      </template>
      <el-collapse v-model="activeSummaryTab">
        <el-collapse-item title="一句话摘要" name="one">
          <p>{{ aiSummary.oneLine }}</p>
        </el-collapse-item>
        <el-collapse-item title="简短摘要" name="short">
          <p>{{ aiSummary.shortSummary }}</p>
        </el-collapse-item>
        <el-collapse-item title="详细总结" name="detailed">
          <p>{{ aiSummary.detailedSummary }}</p>
        </el-collapse-item>
      </el-collapse>
    </el-card>
    <el-card v-else-if="!loading" style="margin-top: 16px">
      <el-empty description="暂无 AI 摘要">
        <el-button type="primary" @click="generateSummary">生成 AI 摘要</el-button>
      </el-empty>
    </el-card>

    <!-- Knowledge Relations Panel -->
    <el-card v-if="relations.length > 0" style="margin-top: 16px">
      <template #header>
        <span><el-icon><Connection /></el-icon> 知识关联</span>
        <el-button text size="small" style="float: right" @click="loadRelations">刷新</el-button>
      </template>
      <div v-for="rel in relations" :key="rel.targetNoteId" class="relation-item">
        <el-tag :type="relationTagType(rel.relationType)" size="small">{{ relationLabel(rel.relationType) }}</el-tag>
        <el-link type="primary" @click="$router.push(`/notes/${rel.targetNoteId}`)" style="margin-left: 8px">
          {{ rel.targetTitle }}
        </el-link>
      </div>
    </el-card>
    <el-card v-else-if="!loading" style="margin-top: 16px">
      <el-empty description="暂无知识关联">
        <el-button type="primary" :loading="genRelationsLoading" @click="handleGenRelations">检测知识关联</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNote, deleteNote } from '@/api/note'
import { getSummary, summarizeNote, getRelations, detectRelations } from '@/api/ai'
import MarkdownPreview from '@/components/MarkdownPreview.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activeSummaryTab = ref(['one'])
const aiSummary = ref(null)
const relations = ref([])
const genRelationsLoading = ref(false)

const note = ref({
  id: null,
  title: '',
  content: '',
  categoryId: null,
  categoryName: '',
  tags: [],
  updateTime: ''
})

function relationLabel(type) {
  const map = { prerequisite: '前置', follow_up: '后置', similar: '相似', application: '应用', comparison: '对比' }
  return map[type] || type
}

function relationTagType(type) {
  const map = { prerequisite: 'warning', follow_up: 'success', similar: '', application: 'primary', comparison: 'info' }
  return map[type] || ''
}

async function loadNote() {
  loading.value = true
  try {
    const res = await getNote(route.params.id)
    note.value = res.data
  } finally {
    loading.value = false
  }
}

async function loadSummary() {
  try {
    const res = await getSummary(route.params.id)
    aiSummary.value = res.data
  } catch {}
}

async function loadRelations() {
  try {
    const res = await getRelations(route.params.id)
    relations.value = res.data || []
  } catch {}
}

async function generateSummary() {
  try {
    await summarizeNote(route.params.id)
    ElMessage.success('摘要已生成')
    loadSummary()
  } catch {}
}

async function handleGenRelations() {
  genRelationsLoading.value = true
  try {
    await detectRelations(route.params.id)
    ElMessage.success('知识关联已生成')
    loadRelations()
  } catch { ElMessage.error('关联检测失败') }
  finally { genRelationsLoading.value = false }
}

async function handleDelete() {
  try {
    await deleteNote(note.value.id)
    ElMessage.success('删除成功')
    router.push('/notes')
  } catch {}
}

onMounted(() => {
  loadNote().then(() => { loadSummary(); loadRelations() })
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.note-header h1 {
  margin: 0 0 12px 0;
}
.note-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
.meta-time {
  color: #909399;
  font-size: 13px;
  margin-left: 12px;
}
.relation-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}
.relation-item:last-child {
  border-bottom: none;
}
</style>
