<template>
  <div class="ai-chat-page">
    <div class="page-header">
      <h2>AI 知识问答</h2>
      <el-button text @click="messages = []">清空对话</el-button>
    </div>

    <el-card class="chat-card">
      <div class="chat-messages" ref="msgContainer">
        <el-empty v-if="messages.length === 0" description="基于你的知识库提问，AI 会从中检索相关内容回答" />
        <div v-for="(msg, idx) in messages" :key="idx" :class="['message', msg.role]">
          <div class="message-avatar">
            <el-avatar :size="32" :icon="msg.role === 'user' ? 'UserFilled' : 'ChatDotRound'" />
          </div>
          <div class="message-content">
            <div class="message-text markdown-body" v-html="renderMarkdown(msg.content)" />
            <div v-if="msg.role === 'assistant' && msg.answer" class="message-text">{{ msg.answer }}</div>
            <div v-if="msg.sources && msg.sources.length" class="message-sources">
              <span style="font-size: 12px; color: #909399">参考来源：</span>
              <el-tag
                v-for="src in msg.sources"
                :key="src.id"
                size="small"
                style="margin: 2px 4px; cursor: pointer"
                @click="$router.push(`/notes/${src.id}`)"
              >
                {{ src.title }}
              </el-tag>
            </div>
          </div>
        </div>
        <div v-if="loading" class="message assistant">
          <el-avatar :size="32" :icon="'ChatDotRound'" />
          <div class="message-content">
            <el-skeleton :rows="2" animated />
          </div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="input"
          type="textarea"
          :rows="3"
          placeholder="输入你的问题，AI 将从知识库中检索相关内容回答..."
          @keyup.enter.exact="handleSend"
        />
        <el-button
          type="primary"
          :disabled="!input.trim() || loading"
          :loading="loading"
          @click="handleSend"
          style="margin-top: 8px; float: right"
        >
          发送
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { chat } from '@/api/ai'
import MarkdownIt from 'markdown-it'

const md = new MarkdownIt({ html: false, breaks: true, linkify: true })

const messages = ref([])
const input = ref('')
const loading = ref(false)
const msgContainer = ref(null)

function renderMarkdown(text) {
  if (!text) return ''
  return md.render(text)
}

function scrollToBottom() {
  nextTick(() => {
    const el = msgContainer.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

async function handleSend() {
  if (!input.value.trim() || loading.value) return
  const question = input.value.trim()
  input.value = ''
  messages.value.push({ role: 'user', content: question })
  scrollToBottom()
  loading.value = true

  try {
    const history = messages.value.slice(-10).map(m => ({ role: m.role, content: m.content }))
    const res = await chat({ message: question, history })
    messages.value.push({
      role: 'assistant',
      content: res.data.answer,
      sources: res.data.sources || []
    })
  } catch {
    messages.value.push({ role: 'assistant', content: '抱歉，AI 服务暂时不可用，请检查 DeepSeek API 配置。' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.chat-card {
  height: calc(100vh - 180px);
  display: flex;
  flex-direction: column;
}
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  min-height: 300px;
}
.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}
.message.user {
  flex-direction: row-reverse;
}
.message-content {
  max-width: 70%;
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
}
.message.user .message-content {
  background: #409eff;
  color: #fff;
}
.message-text {
  line-height: 1.6;
}
.message-sources {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #e6e6e6;
}
.chat-input {
  padding: 16px;
  border-top: 1px solid #e6e6e6;
}
</style>
