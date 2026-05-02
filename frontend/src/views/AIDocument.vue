<template>
  <div class="ai-doc-page">
    <div class="page-header">
      <h2>📄 AI文档助手</h2>
      <p class="subtitle">智能文档分析、总结、翻译、提取要点</p>
    </div>

    <div class="main-content">
      <div class="function-tabs">
        <div
          v-for="tab in tabs"
          :key="tab.key"
          class="tab-item"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <i :class="tab.icon"></i>
          <span>{{ tab.name }}</span>
        </div>
      </div>

      <div class="content-area">
        <div class="input-section">
          <el-input
            v-model="inputContent"
            type="textarea"
            :rows="8"
            :placeholder="inputPlaceholder"
          ></el-input>
          <div class="action-bar">
            <el-button type="primary" :loading="loading" @click="processDocument">
              {{ activeTab === 'translate' ? '翻译' : '处理' }}
            </el-button>
            <el-button @click="clearContent">清空</el-button>
          </div>
        </div>

        <div v-if="loading" class="loading-indicator">
          <div class="spinner"></div>
          <span>正在处理，请稍候...</span>
        </div>

        <div v-if="result" class="result-section">
          <div class="result-header">
            <span class="result-title">{{ tabs.find(t => t.key === activeTab).name }}结果</span>
            <el-button size="mini" @click="copyResult">复制结果</el-button>
          </div>
          <div class="result-content" v-html="formattedResult"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { request } from '@/api/request'
import { marked } from 'marked'

export default {
  name: 'AIDocument',
  data() {
    return {
      activeTab: 'summarize',
      inputContent: '',
      result: '',
      loading: false,
      tabs: [
        { key: 'summarize', name: '文档总结', icon: 'el-icon-document-copy' },
        { key: 'translate', name: '翻译服务', icon: 'el-icon-s-promotion' },
        { key: 'keypoints', name: '要点提取', icon: 'el-icon-info' },
        { key: 'questions', name: '生成题目', icon: 'el-icon-edit-outline' }
      ]
    }
  },
  computed: {
    inputPlaceholder() {
      const placeholders = {
        summarize: '请输入需要总结的文档内容...\n\n例如：机器学习是人工智能的一个分支，它使用统计技术让计算机系统能够从数据中"学习"，而不需要明确的程序代码。机器学习算法通过分析大量数据来识别模式并做出预测。',
        translate: '请输入需要翻译的内容...\n\n支持语言：中英文、日语、韩语等',
        keypoints: '请输入需要提取要点的文档内容...\n\n例如：请提取以下内容的核心知识点。',
        questions: '请输入文档内容，系统将根据内容生成测试题目...\n\n例如：神经网络是一种模拟生物神经系统的计算模型...'
      }
      return placeholders[this.activeTab]
    },
    formattedResult() {
      if (!this.result) return ''
      try {
        return marked(this.result, { gfm: true, breaks: true })
      } catch {
        return this.result.replace(/\n/g, '<br>')
      }
    }
  },
  methods: {
    async processDocument() {
      if (!this.inputContent.trim() || this.loading) return

      this.loading = true
      this.result = ''

      const messages = {
        summarize: '总结以下文档内容：',
        translate: '翻译以下内容：',
        keypoints: '提取以下文档的关键要点：',
        questions: '根据以下文档内容生成测试题目：'
      }

      try {
        const res = await request.post('/chat/send', {
          message: messages[this.activeTab] + this.inputContent,
          sessionId: 'doc_' + Date.now()
        })

        if (res.code === 200) {
          this.result = res.data.response || res.data.message || ''
        }
      } catch (error) {
        console.error('处理文档失败', error)
        this.$message.error('处理失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    clearContent() {
      this.inputContent = ''
      this.result = ''
    },
    copyResult() {
      if (!this.result) return
      navigator.clipboard.writeText(this.result).then(() => {
        this.$message.success('已复制到剪贴板')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    }
  }
}
</script>

<style scoped>
.ai-doc-page {
  padding: 20px;
  max-width: 1000px;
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

.function-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  background: #fff;
  padding: 15px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  color: #606266;
}

.tab-item:hover {
  background: #f5f7fa;
}

.tab-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.tab-item i {
  font-size: 28px;
  margin-bottom: 8px;
}

.tab-item span {
  font-size: 14px;
}

.content-area {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.input-section {
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.loading-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  gap: 15px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #409EFF;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.result-section {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.result-title {
  font-weight: bold;
  color: #303133;
}

.result-content {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  line-height: 1.8;
  max-height: 400px;
  overflow-y: auto;
}

.result-content :deep(pre) {
  background: #282c34;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
}

.result-content :deep(code) {
  font-family: Consolas, Monaco, monospace;
}
</style>
