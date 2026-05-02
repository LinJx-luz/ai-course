<template>
  <div class="ai-translate-page">
    <div class="page-header">
      <h2>🌐 AI翻译助手</h2>
      <p class="subtitle">智能多语言翻译，支持中英日韩等多种语言</p>
    </div>

    <div class="translate-container">
      <div class="language-selector">
        <el-select v-model="sourceLang" placeholder="源语言">
          <el-option label="中文" value="zh"></el-option>
          <el-option label="英文" value="en"></el-option>
          <el-option label="日语" value="ja"></el-option>
          <el-option label="韩语" value="ko"></el-option>
          <el-option label="法语" value="fr"></el-option>
          <el-option label="德语" value="de"></el-option>
          <el-option label="西班牙语" value="es"></el-option>
          <el-option label="俄语" value="ru"></el-option>
        </el-select>
        <el-button icon="el-icon-arrow-right" circle @click="swapLanguages"></el-button>
        <el-select v-model="targetLang" placeholder="目标语言">
          <el-option label="中文" value="zh"></el-option>
          <el-option label="英文" value="en"></el-option>
          <el-option label="日语" value="ja"></el-option>
          <el-option label="韩语" value="ko"></el-option>
          <el-option label="法语" value="fr"></el-option>
          <el-option label="德语" value="de"></el-option>
          <el-option label="西班牙语" value="es"></el-option>
          <el-option label="俄语" value="ru"></el-option>
        </el-select>
      </div>

      <div class="translate-panels">
        <div class="translate-panel">
          <div class="panel-header">
            <span>{{ getLangName(sourceLang) }}</span>
            <el-button size="mini" @click="sourceText = ''" v-if="sourceText">清空</el-button>
          </div>
          <el-input
            v-model="sourceText"
            type="textarea"
            :rows="10"
            :placeholder="'请输入需要翻译的文本...'"
            @input="debouncedTranslate"
          ></el-input>
          <div class="char-count">{{ sourceText.length }} 字符</div>
        </div>

        <div class="translate-panel">
          <div class="panel-header">
            <span>{{ getLangName(targetLang) }}</span>
            <div class="panel-actions">
              <el-button size="mini" icon="el-icon-document-copy" @click="copyTranslation" v-if="translatedText">复制</el-button>
              <el-button size="mini" icon="el-icon-refresh" @click="regenerate" v-if="translatedText">重新翻译</el-button>
            </div>
          </div>
          <div class="translated-content" v-if="translatedText">
            {{ translatedText }}
          </div>
          <div class="empty-state" v-else-if="!loading">
            <i class="el-icon-translate"></i>
            <span>翻译结果将显示在这里</span>
          </div>
          <div class="loading-state" v-if="loading">
            <div class="spinner"></div>
            <span>正在翻译...</span>
          </div>
        </div>
      </div>

      <div class="quick-examples">
        <div class="section-title">💡 快捷翻译示例</div>
        <div class="examples-grid">
          <div class="example-item" @click="useExample('zh', 'en', '人工智能是引领新一轮科技革命和产业变革的战略性技术')">
            <span class="flag">🇨🇳→🇬🇧</span>
            <span>中文→英文</span>
          </div>
          <div class="example-item" @click="useExample('en', 'zh', 'Machine learning is a subset of artificial intelligence that enables systems to learn from data')">
            <span class="flag">🇬🇧→🇨🇳</span>
            <span>英文→中文</span>
          </div>
          <div class="example-item" @click="useExample('zh', 'ja', '深度学习是机器学习的一个分支，使用神经网络模型')">
            <span class="flag">🇨🇳→🇯🇵</span>
            <span>中文→日语</span>
          </div>
          <div class="example-item" @click="useExample('zh', 'ko', '自然语言处理是人工智能的重要应用领域')">
            <span class="flag">🇨🇳→🇰🇷</span>
            <span>中文→韩语</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { request } from '@/api/request'

export default {
  name: 'AITranslate',
  data() {
    return {
      sourceLang: 'zh',
      targetLang: 'en',
      sourceText: '',
      translatedText: '',
      loading: false,
      debounceTimer: null
    }
  },
  methods: {
    getLangName(code) {
      const names = {
        zh: '中文',
        en: 'English',
        ja: '日本語',
        ko: '한국어',
        fr: 'Français',
        de: 'Deutsch',
        es: 'Español',
        ru: 'Русский'
      }
      return names[code] || code
    },
    swapLanguages() {
      const tempLang = this.sourceLang
      this.sourceLang = this.targetLang
      this.targetLang = tempLang

      const tempText = this.sourceText
      this.sourceText = this.translatedText
      this.translatedText = tempText
    },
    debouncedTranslate() {
      if (this.debounceTimer) {
        clearTimeout(this.debounceTimer)
      }
      if (this.sourceText.trim()) {
        this.debounceTimer = setTimeout(() => {
          this.translate()
        }, 500)
      } else {
        this.translatedText = ''
      }
    },
    async translate() {
      if (!this.sourceText.trim() || this.loading) return

      this.loading = true
      const prompt = `将以下${this.getLangName(this.sourceLang)}文本翻译成${this.getLangName(this.targetLang)}：\n\n${this.sourceText}`

      try {
        const res = await request.post('/chat/send', {
          message: prompt,
          sessionId: 'trans_' + Date.now()
        })

        if (res.code === 200) {
          let translated = res.data.response || res.data.message || ''
          translated = translated.replace(/^[\s\S]*?翻译(?:结果)?：?\s*/i, '')
          translated = translated.replace(/^[\s\S]*?译文(?:结果)?：?\s*/i, '')
          this.translatedText = translated.trim()
        }
      } catch (error) {
        console.error('翻译失败', error)
        this.$message.error('翻译失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    regenerate() {
      this.translate()
    },
    copyTranslation() {
      if (!this.translatedText) return
      navigator.clipboard.writeText(this.translatedText).then(() => {
        this.$message.success('已复制到剪贴板')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    },
    useExample(srcLang, tgtLang, text) {
      this.sourceLang = srcLang
      this.targetLang = tgtLang
      this.sourceText = text
      this.translate()
    }
  }
}
</script>

<style scoped>
.ai-translate-page {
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

.translate-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.language-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
  margin-bottom: 20px;
}

.translate-panels {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.translate-panel {
  flex: 1;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 15px;
  position: relative;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: bold;
  color: #303133;
}

.panel-actions {
  display: flex;
  gap: 5px;
}

.char-count {
  position: absolute;
  bottom: 10px;
  right: 15px;
  font-size: 12px;
  color: #909399;
}

.translated-content {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  min-height: 180px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  color: #c0c4cc;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 10px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  gap: 15px;
  color: #909399;
}

.spinner {
  width: 30px;
  height: 30px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #409EFF;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.quick-examples {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.section-title {
  font-weight: bold;
  color: #303133;
  margin-bottom: 15px;
}

.examples-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.example-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.example-item:hover {
  background: #e6f7ff;
}

.flag {
  font-size: 20px;
}
</style>
