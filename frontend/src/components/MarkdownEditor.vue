<template>
  <div class="markdown-editor">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="编辑" name="edit">
        <el-input
          :model-value="modelValue"
          type="textarea"
          :rows="20"
          :placeholder="placeholder"
          @update:model-value="$emit('update:modelValue', $event)"
        />
      </el-tab-pane>
      <el-tab-pane label="预览" name="preview">
        <MarkdownPreview :content="modelValue" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import MarkdownPreview from './MarkdownPreview.vue'

defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '请输入 Markdown 内容...' }
})

defineEmits(['update:modelValue'])

const activeTab = ref('edit')
</script>
