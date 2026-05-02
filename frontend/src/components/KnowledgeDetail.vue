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
        <el-tag v-if="moduleType === 'point' && module?.difficulty" type="warning" size="small">
          {{ getDifficultyText(module?.difficulty) }}
        </el-tag>
        <span class="module-breadcrumb">
          <template v-if="moduleType === 'point'">
            {{ module?.smallModuleName || '知识点' }}
          </template>
          <template v-else>
            {{ module?.bigModuleName }} / {{ module?.name }}
          </template>
        </span>
      </div>

      <div class="content-section" v-if="module?.content">
        <h3>知识点讲解</h3>
        <div class="markdown-content" v-html="renderedContent"></div>
      </div>

      <div class="video-section" v-if="module?.videoUrl">
        <h3>{{ module?.videoTitle || '教学视频' }}</h3>
        <div class="video-container">
          <iframe
            :src="module.videoUrl"
            frameborder="0"
            allowfullscreen
          ></iframe>
        </div>
      </div>

      <div class="resource-section" v-if="module?.resourceUrl">
        <h3>相关资源</h3>
        <el-link :href="module.resourceUrl" target="_blank" type="primary">
          <i class="el-icon-link"></i> 点击查看资源
        </el-link>
      </div>

      <div class="knowledge-points-section" v-if="moduleType === 'small' && knowledgePoints.length > 0">
        <h3>知识点列表</h3>
        <div class="points-list">
          <div
            v-for="point in knowledgePoints"
            :key="point.id"
            class="point-item"
            :class="{ 'completed': point.studyStatus === 2 }"
            @click="viewKnowledgePoint(point)"
          >
            <div class="point-info">
              <span class="point-name">{{ point.name }}</span>
              <el-tag size="mini" :type="getDifficultyTagType(point.difficulty)">
                {{ getDifficultyText(point.difficulty) }}
              </el-tag>
            </div>
            <el-tag size="mini" :type="getModuleTagType(point.studyStatus)">
              {{ getStudyStatusText(point.studyStatus) }}
            </el-tag>
          </div>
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
    },
    moduleType: {
      type: String,
      default: 'small'
    }
  },
  data() {
    return {
      loading: true,
      module: null,
      knowledgePoints: []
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
        if (this.moduleType === 'point') {
          const res = await api.knowledgeGraph.getKnowledgePointDetail(this.moduleId)
          if (res.code === 200) {
            this.module = res.data
          }
        } else {
          const res = await api.knowledgeGraph.getSmallModuleDetail(this.moduleId)
          if (res.code === 200) {
            this.module = res.data
            this.loadKnowledgePoints()
          }
        }
      } catch (error) {
        console.error('加载知识点详情失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadKnowledgePoints() {
      try {
        const res = await api.knowledgeGraph.getKnowledgePoints(this.moduleId)
        if (res.code === 200) {
          this.knowledgePoints = res.data || []
        }
      } catch (error) {
        console.error('加载知识点列表失败:', error)
      }
    },
    viewKnowledgePoint(point) {
      this.$emit('close')
      this.$nextTick(() => {
        this.$parent.currentModule = { ...point, type: 'point' }
        this.$parent.drawerVisible = true
      })
    },
    async markAsLearned() {
      try {
        const knowledgePointId = this.moduleType === 'point' ? this.moduleId : null
        const res = await api.knowledgeGraph.markAsLearned(this.moduleId, knowledgePointId)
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
    },
    getDifficultyText(difficulty) {
      const texts = ['', '入门', '基础', '进阶', '高级']
      return texts[difficulty] || ''
    },
    getDifficultyTagType(difficulty) {
      const types = ['', 'success', 'primary', 'warning', 'danger']
      return types[difficulty] || 'info'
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
.video-section,
.resource-section,
.knowledge-points-section {
  margin-bottom: 24px;
}

.content-section h3,
.video-section h3,
.resource-section h3,
.knowledge-points-section h3 {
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

.points-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.point-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.point-item:hover {
  background: #e6f0ff;
}

.point-item.completed {
  background: #f0f9eb;
}

.point-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.point-name {
  font-weight: 500;
  color: #303133;
}

.action-section {
  padding: 20px 0;
  border-top: 1px solid #e6e6e6;
}
</style>
