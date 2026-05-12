<template>
  <div class="markdown-preview markdown-body" v-html="renderedHtml"></div>
</template>

<script setup>
import { computed } from 'vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

const md = new MarkdownIt({
  html: false,
  breaks: true,
  linkify: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(str, { language: lang }).value
      } catch {}
    }
    return ''
  }
})

const props = defineProps({
  content: { type: String, default: '' }
})

const renderedHtml = computed(() => md.render(props.content || ''))
</script>

<style scoped>
.markdown-body {
  padding: 16px;
  line-height: 1.7;
}
</style>
