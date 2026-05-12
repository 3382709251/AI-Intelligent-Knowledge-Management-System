<template>
  <div class="category-page">
    <div class="page-header">
      <h2>分类管理</h2>
      <el-button type="primary" @click="showAddDialog(null)">
        <el-icon><Plus /></el-icon>添加一级分类
      </el-button>
    </div>

    <el-card v-loading="loading">
      <el-empty v-if="categories.length === 0" description="暂无分类" />
      <el-table v-else :data="categories" row-key="id" style="width: 100%">
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button text type="primary" @click="showAddDialog(row)">添加子分类</el-button>
            <el-button text @click="showEditDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button text type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
        <!-- Render children -->
        <template v-if="row.children && row.children.length">
          <el-table-column label="子分类" width="100%" />
        </template>
      </el-table>

      <!-- Tree view for nested -->
      <div class="tree-view" v-if="categories.length > 0">
        <el-tree :data="categories" :props="{ children: 'children', label: 'name' }" node-key="id" default-expand-all>
          <template #default="{ data }">
            <span class="tree-node">
              <span>{{ data.name }}</span>
              <span class="tree-actions">
                <el-button text size="small" @click="showAddDialog(data)">添加子分类</el-button>
                <el-button text size="small" @click="showEditDialog(data)">编辑</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDelete(data.id)">
                  <template #reference>
                    <el-button text size="small" type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </span>
            </span>
          </template>
        </el-tree>
      </div>
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="editingCategory ? '编辑分类' : '添加分类'" width="400px">
      <el-form @submit.prevent="handleSaveCategory">
        <el-form-item label="分类名称">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类" v-if="!editingCategory && parentCategory">
          <el-input :model-value="parentCategory.name" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCategory">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { ElMessage } from 'element-plus'

const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingCategory = ref(null)
const parentCategory = ref(null)
const categoryForm = ref({ name: '' })

async function loadCategories() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    categories.value = res.data
  } finally {
    loading.value = false
  }
}

function showAddDialog(parent) {
  editingCategory.value = null
  parentCategory.value = parent
  categoryForm.value = { name: '' }
  dialogVisible.value = true
}

function showEditDialog(cat) {
  editingCategory.value = cat
  parentCategory.value = null
  categoryForm.value = { name: cat.name }
  dialogVisible.value = true
}

async function handleSaveCategory() {
  if (!categoryForm.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (editingCategory.value) {
      await updateCategory(editingCategory.value.id, { name: categoryForm.value.name })
      ElMessage.success('更新成功')
    } else {
      await createCategory({
        name: categoryForm.value.name,
        parentId: parentCategory.value ? parentCategory.value.id : null
      })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch {}
}

async function handleDelete(id) {
  try {
    await deleteCategory(id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch {}
}

onMounted(loadCategories)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.tree-view {
  margin-top: 16px;
}
.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding-right: 16px;
}
.tree-actions {
  flex-shrink: 0;
}
</style>
