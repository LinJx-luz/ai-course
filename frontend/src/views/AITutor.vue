<template>
  <div class="ai-tutor-page">
    <div class="page-header">
      <h2>AI课程助教</h2>
      <p class="subtitle">智能问答解惑，助力学习成长</p>
    </div>

    <div class="main-content">
      <div class="chat-container">
        <div class="chat-messages" ref="messagesContainer">
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="welcome-icon">
              <i class="el-icon-service"></i>
            </div>
            <h3>你好！我是AI课程助教</h3>
            <p>我可以帮助你解答人工智能相关的问题，包括：</p>
            <ul>
              <li>人工智能基础概念解释</li>
              <li>机器学习算法原理</li>
              <li>深度学习模型架构</li>
              <li>代码实现问题</li>
              <li>学习路线规划</li>
            </ul>
            <p class="tip">请输入你的问题开始对话</p>
          </div>

          <div 
            v-for="(message, index) in messages" 
            :key="index" 
            class="message-item"
            :class="message.role"
          >
            <div class="message-avatar">
              <i :class="message.role === 'user' ? 'el-icon-user' : 'el-icon-service'"></i>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="formatMessage(message.content)"></div>
            </div>
          </div>

          <div v-if="loading" class="message-item assistant">
            <div class="message-avatar">
              <i class="el-icon-service"></i>
            </div>
            <div class="message-content">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入你的问题..."
            @keyup.ctrl.enter.native="sendMessage"
            :disabled="loading"
          ></el-input>
          <div class="input-actions">
            <span class="tip">Ctrl + Enter 发送</span>
            <el-button 
              type="primary" 
              @click="sendMessage" 
              :loading="loading"
              :disabled="!inputMessage.trim()"
            >
              <i class="el-icon-s-promotion"></i> 发送
            </el-button>
          </div>
        </div>
      </div>

      <div class="side-panel">
        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-lightbulb"></i> 快捷功能
          </div>
          <div class="quick-actions">
            <div class="action-item" @click="askQuickQuestion('解释一下机器学习')">
              <i class="el-icon-book-open"></i>
              <span>机器学习</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('神经网络代码示例')">
              <i class="el-icon-code"></i>
              <span>代码示例</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('我的学习进度')">
              <i class="el-icon-trending-up"></i>
              <span>学习进度</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('推荐练习题')">
              <i class="el-icon-list"></i>
              <span>练习题</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('知识图谱')">
              <i class="el-icon-network"></i>
              <span>知识图谱</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('学习路径')">
              <i class="el-icon-map-location"></i>
              <span>学习路径</span>
            </div>
            <div class="action-item" @click="askQuickQuestion('生成图片')">
              <i class="el-icon-picture"></i>
              <span>生成图片</span>
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-image"></i> 图像生成
          </div>
          <div class="image-prompts">
            <div 
              v-for="(prompt, index) in imagePrompts" 
              :key="index" 
              class="prompt-item"
              @click="askQuestion(prompt.text)"
            >
              <span class="prompt-tag">{{ prompt.tag }}</span>
              <span class="prompt-desc">{{ prompt.desc }}</span>
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-file-text"></i> 文档助手
          </div>
          <div class="doc-actions">
            <div class="doc-action-item" @click="askQuestion('总结')">
              <i class="el-icon-file-edit"></i>
              <span>文档总结</span>
            </div>
            <div class="doc-action-item" @click="askQuestion('翻译')">
              <i class="el-icon-language"></i>
              <span>翻译服务</span>
            </div>
            <div class="doc-action-item" @click="askQuestion('提取要点')">
              <i class="el-icon-list"></i>
              <span>要点提取</span>
            </div>
            <div class="doc-action-item" @click="askQuestion('生成题目')">
              <i class="el-icon-edit-outline"></i>
              <span>出题服务</span>
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-hot-water"></i> 热门问题
          </div>
          <div class="question-list">
            <div 
              v-for="(q, index) in hotQuestions" 
              :key="index" 
              class="question-item"
              @click="askQuestion(q)"
            >
              <i class="el-icon-help"></i>
              {{ q }}
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-code"></i> 代码示例
          </div>
          <div class="code-list">
            <div 
              v-for="(code, index) in codeExamples" 
              :key="index" 
              class="code-item"
              @click="askQuestion(code.prompt)"
            >
              <span class="code-tag">{{ code.tag }}</span>
              <span class="code-desc">{{ code.desc }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/api/request'
import { marked } from 'marked'

export default {
  name: 'AITutor',
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false,
      sessionId: null,
      hotQuestions: [
        '什么是机器学习？',
        '解释一下神经网络的工作原理',
        '什么是深度学习？',
        '如何选择合适的机器学习算法？',
        '什么是自然语言处理？',
        '解释一下卷积神经网络CNN'
      ],
      codeExamples: [
        { tag: '线性回归', desc: 'Python + scikit-learn', prompt: '线性回归代码示例' },
        { tag: '神经网络', desc: 'PyTorch实现', prompt: '神经网络代码示例' },
        { tag: '逻辑回归', desc: '分类问题示例', prompt: '逻辑回归代码示例' },
        { tag: 'K-means', desc: '聚类算法', prompt: 'K-means聚类代码示例' },
        { tag: '决策树', desc: '分类与回归', prompt: '决策树代码示例' },
        { tag: '梯度下降', desc: '优化算法', prompt: '梯度下降代码示例' }
      ],
      imagePrompts: [
        { tag: 'AI机器人', desc: '科幻风格', text: '生成一张人工智能机器人的图片，科幻风格' },
        { tag: '神经网络', desc: '数据可视化', text: '画一个神经网络结构示意图，科技感' },
        { tag: '数据分析', desc: '信息图表', text: '生成一张数据分析图表的图片' },
        { tag: '未来城市', desc: '赛博朋克', text: '画一个赛博朋克风格的未来城市' },
        { tag: 'AI芯片', desc: '科技插画', text: '生成一张AI芯片的科技插画' },
        { tag: '数据流动', desc: '抽象艺术', text: '画一幅数据流动的抽象艺术图' }
      ]
    }
  },
  mounted() {
    this.sessionId = 'session_' + Date.now()
    this.loadHistory()
  },
  methods: {
    async loadHistory() {
      try {
        const res = await request.get('/chat/history', {
          params: { sessionId: this.sessionId }
        })
        if (res.code === 200 && res.data.length > 0) {
          this.messages = res.data.map(h => ({
            role: h.role,
            content: h.content
          }))
        }
      } catch (error) {
        console.log('加载历史记录失败')
      }
    },
    async sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return

      const userMessage = this.inputMessage.trim()
      this.messages.push({
        role: 'user',
        content: userMessage
      })
      this.inputMessage = ''
      this.loading = true

      this.$nextTick(() => {
        this.scrollToBottom()
      })

      try {
        const res = await request.post('/chat/send', {
          message: userMessage,
          sessionId: this.sessionId
        })

        if (res.code === 200) {
          this.messages.push({
            role: 'assistant',
            content: res.data.response || res.data.message || '抱歉，我无法回答这个问题。'
          })
        } else {
          this.messages.push({
            role: 'assistant',
            content: '抱歉，服务暂时不可用，请稍后再试。'
          })
        }
      } catch (error) {
        console.error('发送消息失败', error)
        this.messages.push({
          role: 'assistant',
          content: '抱歉，网络连接出现问题，请稍后再试。'
        })
      } finally {
        this.loading = false
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },
    askQuestion(question) {
      this.inputMessage = question
      this.sendMessage()
    },
    askQuickQuestion(question) {
      this.inputMessage = question
      this.sendMessage()
    },
    formatMessage(content) {
      if (!content) return ''
      try {
        return marked(content, {
          gfm: true,
          breaks: true
        })
      } catch {
        return content.replace(/\n/g, '<br>')
      }
    },
    scrollToBottom() {
      if (this.$refs.messagesContainer) {
        this.$refs.messagesContainer.scrollTop = this.$refs.messagesContainer.scrollHeight
      }
    }
  }
}
</script>

<style scoped>
.ai-tutor-page {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.main-content {
  display: flex;
  gap: 20px;
}

.chat-container {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  text-align: center;
  padding: 40px 20px;
  color: #606266;
}

.welcome-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.welcome-icon i {
  font-size: 40px;
  color: #fff;
}

.welcome-message h3 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 15px;
}

.welcome-message ul {
  text-align: left;
  display: inline-block;
  margin: 15px 0;
}

.welcome-message li {
  margin: 8px 0;
}

.welcome-message .tip {
  color: #909399;
  font-size: 13px;
  margin-top: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background: #409EFF;
}

.message-item.assistant .message-avatar {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.message-avatar i {
  font-size: 20px;
  color: #fff;
}

.message-content {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
}

.message-item.user .message-content {
  background: #409EFF;
  color: #fff;
}

.message-item.assistant .message-content {
  background: #f5f7fa;
  color: #303133;
}

.message-text {
  word-break: break-word;
}

.message-text :deep(pre) {
  background: #282c34;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 10px 0;
}

.message-text :deep(code) {
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  background: rgba(0, 0, 0, 0.1);
  padding: 2px 4px;
  border-radius: 3px;
}

.message-text :deep(pre code) {
  background: none;
  padding: 0;
  color: #d4d4d4;
}

.message-text :deep(p) {
  margin: 8px 0;
}

.message-text :deep(h3) {
  margin: 15px 0 10px;
  font-size: 16px;
  color: #303133;
}

.message-text :deep(ul),
.message-text :deep(ol) {
  padding-left: 20px;
  margin: 10px 0;
}

.message-text :deep(li) {
  margin: 5px 0;
}

.message-text :deep(strong) {
  font-weight: 600;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #909399;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.chat-input {
  padding: 15px;
  border-top: 1px solid #ebeef5;
}

.chat-input textarea {
  resize: none;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.input-actions .tip {
  font-size: 12px;
  color: #909399;
}

.side-panel {
  width: 300px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.panel-section {
  background: #fff;
  border-radius: 12px;
  padding: 15px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title i {
  color: #409EFF;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-item:hover {
  background: #409EFF;
  color: #fff;
}

.action-item i {
  font-size: 24px;
  margin-bottom: 5px;
}

.action-item span {
  font-size: 12px;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.question-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 13px;
  color: #606266;
}

.question-item:hover {
  background: #e6f7ff;
  color: #409EFF;
}

.question-item i {
  font-size: 14px;
  flex-shrink: 0;
}

.image-prompts {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.prompt-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.prompt-item:hover {
  background: #fce4ec;
}

.prompt-tag {
  background: #f56c6c;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.prompt-desc {
  font-size: 12px;
  color: #909399;
}

.doc-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.doc-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.doc-action-item:hover {
  background: #67c23a;
  color: #fff;
}

.doc-action-item i {
  font-size: 24px;
  margin-bottom: 5px;
}

.doc-action-item span {
  font-size: 12px;
}

.code-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.code-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.code-item:hover {
  background: #e6f7ff;
}

.code-tag {
  background: #67c23a;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.code-desc {
  font-size: 12px;
  color: #606266;
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  
  .side-panel {
    width: 100%;
  }
  
  .chat-container {
    height: 400px;
  }
  
  .message-content {
    max-width: 85%;
  }
}
</style>