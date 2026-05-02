<template>
  <div class="knowledge-detail">
    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
    </div>

    <div v-else class="detail-content">
      <div class="module-info">
        <el-tag :type="getModuleTagType(module?.studyStatus)">
          {{ getStudyStatusText(module?.studyStatus) }}
        </el-tag>
        <span class="module-breadcrumb">
          {{ module?.bigModuleName }} / {{ module?.name }}
        </span>
      </div>

      <div class="content-section" v-if="module?.content">
        <h3>知识点讲解</h3>
        <div class="markdown-content" v-html="renderedContent"></div>
      </div>

      <div class="video-section" v-if="module?.videoUrl">
        <h3>教学视频</h3>
        <div class="video-container">
          <iframe
            :src="module.videoUrl"
            frameborder="0"
            allowfullscreen
          ></iframe>
        </div>
      </div>

      <div class="action-section">
        <el-button
          type="success"
          :disabled="module?.studyStatus === 2"
          @click="markAsLearned"
        >
          {{ module?.studyStatus === 2 ? '已学习完成' : '标记为已学' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import api from '@/api'

export default {
  name: 'KnowledgeDetail',
  props: {
    moduleId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      loading: true,
      module: null
    }
  },
  computed: {
    renderedContent() {
      if (!this.module?.content) return ''
      marked.setOptions({
        highlight: function(code, lang) {
          if (lang && hljs.getLanguage(lang)) {
            return hljs.highlight(code, { language: lang }).value
          }
          return hljs.highlightAuto(code).value
        },
        breaks: true
      })
      return marked(this.module.content)
    }
  },
  watch: {
    moduleId: {
      immediate: true,
      handler() {
        this.loadModule()
      }
    }
  },
  methods: {
    async loadModule() {
      this.loading = true
      try {
        const res = await api.knowledgeGraph.getSmallModuleDetail(this.moduleId)
        if (res.code === 200) {
          this.module = res.data
        }
      } catch (error) {
        console.error('加载知识点详情失败:', error)
      } finally {
        this.loading = false
      }
    },
    async markAsLearned() {
      try {
        const res = await api.knowledgeGraph.markAsLearned(this.moduleId)
        if (res.code === 200) {
          this.$message.success('已标记为已学')
          this.module.studyStatus = 2
          this.$emit('updated')
        }
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    getStudyStatusText(status) {
      const texts = ['未学习', '学习中', '已学习']
      return texts[status] || '未学习'
    },
    getModuleTagType(status) {
      const types = ['info', 'warning', 'success']
      return types[status] || 'info'
    }
  }
}
</script>

<style scoped>
.knowledge-detail {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
}

.module-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.module-breadcrumb {
  color: #909399;
  font-size: 14px;
}

.content-section,
.video-section {
  margin-bottom: 24px;
}

.content-section h3,
.video-section h3 {
  margin-bottom: 16px;
  color: #303133;
  font-size: 18px;
  border-left: 4px solid #409EFF;
  padding-left: 12px;
}

.markdown-content {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  line-height: 1.8;
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3) {
  margin: 20px 0 10px;
  color: #303133;
}

.markdown-content :deep(p) {
  margin: 10px 0;
}

.markdown-content :deep(code) {
  background: #e9ecef;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', monospace;
}

.markdown-content :deep(pre) {
  background: #282c34;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
}

.markdown-content :deep(pre code) {
  background: transparent;
  color: #abb2bf;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  padding-left: 24px;
  margin: 10px 0;
}

.video-container {
  position: relative;
  padding-bottom: 56.25%;
  height: 0;
  overflow: hidden;
  border-radius: 8px;
  background: #000;
}

.video-container iframe {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.action-section {
  padding: 20px 0;
  border-top: 1px solid #e6e6e6;
}
</style>
