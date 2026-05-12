<template>
  <div class="note-editor-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑笔记' : '新建笔记' }}</h2>
      <div>
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </div>
    </div>

    <el-card>
      <!-- AI Actions (edit mode only) -->
      <div v-if="isEdit" class="ai-actions">
        <el-button :loading="aiClassifying" @click="handleAiClassify">
          <el-icon><Folder /></el-icon>AI 分类
        </el-button>
        <el-button :loading="aiTagging" @click="handleAiTag">
          <el-icon><CollectionTag /></el-icon>AI 标签
        </el-button>
        <el-button :loading="aiSummarizing" @click="handleAiSummarize">
          <el-icon><Document /></el-icon>AI 摘要
        </el-button>
        <el-tag v-if="aiResult" type="success" style="margin-left: 8px">{{ aiResult }}</el-tag>
      </div>

      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入笔记标题" size="large" />
        </el-form-item>
        <el-form-item label="分类">
          <el-cascader
            v-model="categoryPath"
            :options="categoryOptions"
            :props="{ value: 'id', label: 'name', checkStrictly: true }"
            placeholder="选择分类（可选）"
            clearable
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="form.tagIds"
            multiple
            filterable
            allow-create
            placeholder="选择或创建标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in allTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <MarkdownEditor v-model="form.content" />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createNote, updateNote, getNote } from '@/api/note'
import { getCategoryTree } from '@/api/category'
import { getTags, createTag } from '@/api/tag'
import { classifyNote, tagNote, summarizeNote } from '@/api/ai'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const categoryOptions = ref([])
const allTags = ref([])
const categoryPath = ref([])
const aiClassifying = ref(false)
const aiTagging = ref(false)
const aiSummarizing = ref(false)
const aiResult = ref('')

const form = reactive({
  title: '',
  content: '',
  tagIds: []
})

function findCategoryPath(list, targetId, path = []) {
  for (const cat of list) {
    const currentPath = [...path, cat.id]
    if (cat.id === targetId) return currentPath
    if (cat.children && cat.children.length > 0) {
      const found = findCategoryPath(cat.children, targetId, currentPath)
      if (found) return found
    }
  }
  return null
}

async function loadData() {
  try {
    const [catRes, tagRes] = await Promise.all([getCategoryTree(), getTags()])
    categoryOptions.value = catRes.data
    allTags.value = tagRes.data.map(t => ({ id: t.id, name: t.name }))
  } catch {}

  if (isEdit.value) {
    const res = await getNote(route.params.id)
    const note = res.data
    form.title = note.title
    form.content = note.content
    form.tagIds = note.tags ? note.tags.map(t => t.id) : []
    if (note.categoryId) {
      categoryPath.value = findCategoryPath(categoryOptions.value, note.categoryId) || []
    }
  }
}

async function handleSave() {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  saving.value = true
  try {
    const categoryId = categoryPath.value.length > 0 ? categoryPath.value[categoryPath.value.length - 1] : null
    const data = { ...form, categoryId }
    if (isEdit.value) {
      await updateNote(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      const res = await createNote(data)
      ElMessage.success('创建成功，AI 正在分析...')
      router.push(`/notes/${res.data.id}`)
    }
  } finally {
    saving.value = false
  }
}

async function handleAiClassify() {
  aiClassifying.value = true
  aiResult.value = ''
  try {
    const res = await classifyNote(route.params.id)
    const data = res.data
    // Auto-fill category path
    const path = findCategoryPath(categoryOptions.value, null)
    // Find matching category
    let targetId = null
    for (const cat of categoryOptions.value) {
      if (cat.name === data.level1) {
        if (cat.children) {
          const child = cat.children.find(c => c.name === data.level2)
          if (child) targetId = child.id
        }
        break
      }
    }
    if (targetId) {
      categoryPath.value = findCategoryPath(categoryOptions.value, targetId) || []
    }
    aiResult.value = `${data.level1}/${data.level2} (置信度: ${(data.confidence * 100).toFixed(0)}%)`
  } catch { aiResult.value = '分类失败' }
  finally { aiClassifying.value = false }
}

async function handleAiTag() {
  aiTagging.value = true
  aiResult.value = ''
  try {
    const res = await tagNote(route.params.id)
    const tags = res.data.tags || []
    aiResult.value = `建议标签: ${tags.join(', ')}`
  } catch { aiResult.value = '标签生成失败' }
  finally { aiTagging.value = false }
}

async function handleAiSummarize() {
  aiSummarizing.value = true
  aiResult.value = ''
  try {
    await summarizeNote(route.params.id)
    aiResult.value = '摘要已生成'
  } catch { aiResult.value = '摘要生成失败' }
  finally { aiSummarizing.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.ai-actions {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
