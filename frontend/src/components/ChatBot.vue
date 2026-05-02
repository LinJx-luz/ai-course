<template>
  <div class="chat-bot">
    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(message, index) in messages"
        :key="index"
        :class="['message', message.role]"
      >
        <div class="message-avatar">
          <i :class="message.role === 'user' ? 'el-icon-user-solid' : 'el-icon-cpu'"></i>
        </div>
        <div class="message-content">
          <div class="message-text" v-html="formatMessage(message.content)"></div>
        </div>
      </div>
      <div v-if="loading" class="message assistant">
        <div class="message-avatar">
          <i class="el-icon-cpu"></i>
        </div>
        <div class="message-content">
          <div class="message-text loading">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <el-input
        v-model="inputMessage"
        placeholder="输入你的问题..."
        @keyup.enter.native="sendMessage"
        :disabled="loading"
      >
        <el-button slot="append" @click="sendMessage" :loading="loading">
          发送
        </el-button>
      </el-input>
    </div>
  </div>
</template>

<script>
import api from '@/api'
import { marked } from 'marked'

export default {
  name: 'ChatBot',
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false,
      sessionId: this.generateSessionId()
    }
  },
  mounted() {
    this.messages.push({
      role: 'assistant',
      content: '你好！我是AI课程助教，有什么可以帮助你的吗？你可以问我关于人工智能、机器学习、深度学习等方面的问题。'
    })
  },
  methods: {
    async sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return

      const userMessage = this.inputMessage.trim()
      this.messages.push({
        role: 'user',
        content: userMessage
      })
      this.inputMessage = ''
      this.scrollToBottom()

      this.loading = true
      try {
        const res = await api.chat.send({
          message: userMessage,
          sessionId: this.sessionId
        })
        if (res.code === 200) {
          this.messages.push({
            role: 'assistant',
            content: res.data.response
          })
          this.sessionId = res.data.sessionId
        }
      } catch (error) {
        this.messages.push({
          role: 'assistant',
          content: '抱歉，我遇到了一些问题，请稍后再试。'
        })
      } finally {
        this.loading = false
        this.scrollToBottom()
      }
    },
    formatMessage(content) {
      if (!content) return ''
      try {
        return marked(content)
      } catch {
        return content.replace(/\n/g, '<br>')
      }
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },
    generateSessionId() {
      return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    }
  }
}
</script>

<style scoped>
.chat-bot {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f7fa;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: #409EFF;
  color: white;
}

.message.assistant .message-avatar {
  background: #67C23A;
  color: white;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  font-size: 14px;
}

.message.user .message-text {
  background: #409EFF;
  color: white;
  border-top-right-radius: 4px;
}

.message.assistant .message-text {
  background: white;
  color: #303133;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-text.loading {
  display: flex;
  gap: 4px;
  padding: 16px;
}

.message-text.loading span {
  width: 8px;
  height: 8px;
  background: #409EFF;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out;
}

.message-text.loading span:nth-child(1) {
  animation-delay: -0.32s;
}

.message-text.loading span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input {
  padding: 16px;
  background: white;
  border-top: 1px solid #e6e6e6;
}

.message-text :deep(pre) {
  background: #282c34;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 8px 0;
}

.message-text :deep(code) {
  font-family: 'Consolas', monospace;
  font-size: 13px;
}

.message-text :deep(p) {
  margin: 8px 0;
}
</style>
