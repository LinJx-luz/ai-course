<template>
  <div class="ai-code-page">
    <div class="page-header">
      <h2>💻 AI代码助手</h2>
      <p class="subtitle">智能代码补全、代码优化、bug修复</p>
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

      <div class="code-area">
        <div class="editor-section">
          <div class="section-header">
            <span>代码输入</span>
            <div class="editor-actions">
              <el-select v-model="selectedLanguage" size="small">
                <el-option label="Python" value="python"></el-option>
                <el-option label="Java" value="java"></el-option>
                <el-option label="JavaScript" value="javascript"></el-option>
                <el-option label="C++" value="cpp"></el-option>
                <el-option label="Go" value="go"></el-option>
              </el-select>
              <el-button size="small" @click="clearCode">清空</el-button>
            </div>
          </div>
          <div class="code-editor">
            <el-input
              v-model="codeInput"
              type="textarea"
              :rows="12"
              :placeholder="inputPlaceholder"
              class="code-textarea"
            ></el-input>
          </div>
        </div>

        <div class="action-section">
          <el-button type="primary" :loading="loading" @click="processCode">
            <i class="el-icon-arrow-right"></i>
          </el-button>
        </div>

        <div class="result-section">
          <div class="section-header">
            <span>处理结果</span>
            <el-button size="small" icon="el-icon-document-copy" @click="copyResult" v-if="codeOutput">复制</el-button>
          </div>
          <div class="code-output" v-if="codeOutput">
            <pre><code>{{ codeOutput }}</code></pre>
          </div>
          <div class="empty-state" v-else>
            <i class="el-icon-code"></i>
            <span>代码处理结果将显示在这里</span>
          </div>
        </div>
      </div>

      <div v-if="loading" class="loading-indicator">
        <div class="spinner"></div>
        <span>正在处理代码，请稍候...</span>
      </div>

      <div class="quick-actions">
        <div class="section-title">⚡ 快捷功能</div>
        <div class="actions-grid">
          <div class="action-item" @click="useQuickAction('complete', '帮我补全以下Python代码，实现一个快速排序算法')">
            <i class="el-icon-plus"></i>
            <span>代码补全</span>
          </div>
          <div class="action-item" @click="useQuickAction('optimize', '优化以下Python代码，提高性能')">
            <i class="el-icon-lightning"></i>
            <span>代码优化</span>
          </div>
          <div class="action-item" @click="useQuickAction('explain', '解释以下Python代码的功能')">
            <i class="el-icon-question"></i>
            <span>代码解释</span>
          </div>
          <div class="action-item" @click="useQuickAction('debug', '找出以下Python代码中的bug')">
            <i class="el-icon-bug"></i>
            <span>Bug修复</span>
          </div>
          <div class="action-item" @click="useQuickAction('review', '代码审查以下Python代码，给出改进建议')">
            <i class="el-icon-view"></i>
            <span>代码审查</span>
          </div>
          <div class="action-item" @click="useQuickAction('test', '为以下Python代码生成单元测试')">
            <i class="el-icon-test"></i>
            <span>生成测试</span>
          </div>
        </div>
      </div>

      <div class="example-templates">
        <div class="section-title">📚 代码示例模板</div>
        <div class="templates-grid">
          <div class="template-item" @click="loadTemplate('sort')">
            <span class="template-tag">排序算法</span>
            <span class="template-desc">快速排序、归并排序、冒泡排序</span>
          </div>
          <div class="template-item" @click="loadTemplate('search')">
            <span class="template-tag">搜索算法</span>
            <span class="template-desc">二分查找、广度优先、深度优先</span>
          </div>
          <div class="template-item" @click="loadTemplate('dp')">
            <span class="template-tag">动态规划</span>
            <span class="template-desc">斐波那契、背包问题、最长公共子序列</span>
          </div>
          <div class="template-item" @click="loadTemplate('ml')">
            <span class="template-tag">机器学习</span>
            <span class="template-desc">线性回归、神经网络、K-means</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { request } from '@/api/request'

export default {
  name: 'AICode',
  data() {
    return {
      activeTab: 'complete',
      selectedLanguage: 'python',
      codeInput: '',
      codeOutput: '',
      loading: false,
      tabs: [
        { key: 'complete', name: '代码补全', icon: 'el-icon-plus' },
        { key: 'optimize', name: '代码优化', icon: 'el-icon-lightning' },
        { key: 'explain', name: '代码解释', icon: 'el-icon-question' },
        { key: 'debug', name: 'Bug修复', icon: 'el-icon-bug' },
        { key: 'review', name: '代码审查', icon: 'el-icon-view' },
        { key: 'test', name: '生成测试', icon: 'el-icon-test' }
      ],
      templates: {
        sort: `# 快速排序算法
def quick_sort(arr):
    if len(arr) <= 1:
        return arr
    pivot = arr[len(arr) // 2]
    left = [x for x in arr if x < pivot]
    middle = [x for x in arr if x == pivot]
    right = [x for x in arr if x > pivot]
    return quick_sort(left) + middle + quick_sort(right)

# 请帮我补全或优化这段代码`,
        search: `# 二分查找算法
def binary_search(arr, target):
    left, right = 0, len(arr) - 1
    while left <= right:
        mid = (left + right) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            left = mid + 1
        else:
            right = mid - 1
    return -1

# 请帮我解释这段代码`,
        dp: `# 斐波那契数列（动态规划）
def fibonacci(n):
    if n <= 1:
        return n
    dp = [0] * (n + 1)
    dp[1] = 1
    for i in range(2, n + 1):
        dp[i] = dp[i-1] + dp[i-2]
    return dp[n]

# 请用动态规划优化这段代码`,
        ml: `# 线性回归实现
import numpy as np

class LinearRegression:
    def __init__(self, learning_rate=0.01, n_iterations=1000):
        self.lr = learning_rate
        self.n_iterations = n_iterations
        self.weights = None
        self.bias = None

    def fit(self, X, y):
        n_samples, n_features = X.shape
        self.weights = np.zeros(n_features)
        self.bias = 0

        for _ in range(self.n_iterations):
            y_pred = np.dot(X, self.weights) + self.bias
            dw = (1/n_samples) * np.dot(X.T, (y_pred - y))
            db = (1/n_samples) * np.sum(y_pred - y)
            self.weights -= self.lr * dw
            self.bias -= self.lr * db

    def predict(self, X):
        return np.dot(X, self.weights) + self.bias

# 请帮我审查这段代码`
      }
    }
  },
  computed: {
    inputPlaceholder() {
      return '请输入需要处理的代码...\n\n支持语言：Python、Java、JavaScript、C++、Go等'
    }
  },
  methods: {
    async processCode() {
      if (!this.codeInput.trim() || this.loading) return

      this.loading = true
      this.codeOutput = ''

      const prompts = {
        complete: '请补全以下代码：\n\n' + this.codeInput,
        optimize: '请优化以下代码，提高性能和可读性：\n\n' + this.codeInput,
        explain: '请详细解释以下代码的功能和工作原理：\n\n' + this.codeInput,
        debug: '请找出以下代码中的bug并修复：\n\n' + this.codeInput,
        review: '请审查以下代码并给出改进建议：\n\n' + this.codeInput,
        test: '请为以下代码生成单元测试：\n\n' + this.codeInput
      }

      try {
        const res = await request.post('/chat/send', {
          message: prompts[this.activeTab],
          sessionId: 'code_' + Date.now()
        })

        if (res.code === 200) {
          let output = res.data.response || res.data.message || ''
          output = output.replace(/^```[\w]*\n?/, '').replace(/\n?```$/, '')
          output = output.replace(/^Python\n?/, '').replace(/^Java\n?/, '').replace(/^JavaScript\n?/, '')
          this.codeOutput = output.trim()
        }
      } catch (error) {
        console.error('处理代码失败', error)
        this.$message.error('处理失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    clearCode() {
      this.codeInput = ''
      this.codeOutput = ''
    },
    copyResult() {
      if (!this.codeOutput) return
      navigator.clipboard.writeText(this.codeOutput).then(() => {
        this.$message.success('已复制到剪贴板')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    },
    useQuickAction(action, prompt) {
      this.activeTab = action
      if (this.codeInput) {
        this.processCode()
      } else {
        this.$message.info('请先输入代码')
      }
    },
    loadTemplate(type) {
      this.codeInput = this.templates[type] || ''
    }
  }
}
</script>

<style scoped>
.ai-code-page {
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

.main-content {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.function-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  color: #606266;
  background: #f5f7fa;
}

.tab-item:hover {
  background: #e6f7ff;
}

.tab-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.tab-item i {
  font-size: 24px;
  margin-bottom: 5px;
}

.tab-item span {
  font-size: 12px;
}

.code-area {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.editor-section,
.result-section {
  flex: 1;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 15px;
}

.action-section {
  display: flex;
  align-items: center;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: bold;
  color: #303133;
}

.editor-actions {
  display: flex;
  gap: 10px;
}

.code-editor {
  position: relative;
}

.code-textarea :deep(textarea) {
  font-family: Consolas, Monaco, 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
}

.code-output {
  background: #282c34;
  padding: 15px;
  border-radius: 8px;
  max-height: 300px;
  overflow: auto;
}

.code-output pre {
  margin: 0;
}

.code-output code {
  font-family: Consolas, Monaco, 'Courier New', monospace;
  font-size: 14px;
  color: #abb2bf;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  color: #c0c4cc;
  background: #f5f7fa;
  border-radius: 8px;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 10px;
}

.loading-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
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

.quick-actions,
.example-templates {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.section-title {
  font-weight: bold;
  color: #303133;
  margin-bottom: 15px;
}

.actions-grid,
.templates-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-item:hover {
  background: #667eea;
  color: #fff;
}

.action-item i {
  font-size: 24px;
  margin-bottom: 8px;
}

.action-item span {
  font-size: 12px;
}

.template-item {
  display: flex;
  flex-direction: column;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.template-item:hover {
  background: #e6f7ff;
}

.template-tag {
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.template-desc {
  font-size: 12px;
  color: #909399;
}
</style>
