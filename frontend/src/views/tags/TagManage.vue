<template>
  <div class="tag-page">
    <div class="page-header">
      <h2>标签管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>添加标签
      </el-button>
    </div>

    <el-card v-loading="loading">
      <el-empty v-if="tags.length === 0" description="暂无标签" />
      <div v-else class="tag-list">
        <el-tag
          v-for="tag in tags"
          :key="tag.id"
          closable
          size="large"
          @close="handleDelete(tag.id)"
          style="margin: 8px"
        >
          {{ tag.name }}
          <span style="color: #909399">({{ tag.noteCount }})</span>
        </el-tag>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="添加标签" width="400px">
      <el-form @submit.prevent="handleSave">
        <el-form-item label="标签名称">
          <el-input v-model="tagName" placeholder="请输入标签名称" @keyup.enter="handleSave" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTags, createTag, deleteTag } from '@/api/tag'
import { ElMessage } from 'element-plus'

const tags = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const tagName = ref('')

async function loadTags() {
  loading.value = true
  try {
    const res = await getTags()
    tags.value = res.data
  } finally {
    loading.value = false
  }
}

function showAddDialog() {
  tagName.value = ''
  dialogVisible.value = true
}

async function handleSave() {
  if (!tagName.value.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  try {
    await createTag({ name: tagName.value })
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadTags()
  } catch {}
}

async function handleDelete(id) {
  try {
    await deleteTag(id)
    ElMessage.success('删除成功')
    loadTags()
  } catch {}
}

onMounted(loadTags)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.tag-list {
  display: flex;
  flex-wrap: wrap;
}
</style>
