<template>
  <div class="knowledge-portal">
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <span>加载中...</span>
    </div>

    <template v-else-if="knowledge">
      <div class="portal-header" :style="{ background: getHeaderGradient() }">
        <div class="header-content">
          <el-button icon="el-icon-arrow-left" @click="goBack" class="back-btn">返回图谱</el-button>
          <div class="breadcrumb">
            <span>{{ knowledge.rootName || '人工智能' }}</span>
            <i class="el-icon-arrow-right"></i>
            <span>{{ knowledge.bigModuleName }}</span>
            <i class="el-icon-arrow-right"></i>
            <span>{{ knowledge.smallModuleName }}</span>
          </div>
        </div>
      </div>

      <div class="portal-content">
        <div class="main-portal">
          <div class="portal-title-section">
            <div class="type-badge" :class="knowledge.resourceType || 'document'">
              <i :class="getTypeIcon()"></i>
              {{ getTypeName() }}
            </div>
            <h1 class="portal-title">{{ knowledge.name }}</h1>
            <p class="portal-description">{{ knowledge.description }}</p>
          </div>

          <div class="portal-intro" v-if="knowledge.introduction">
            <div class="section-header">
              <i class="el-icon-reading"></i>
              <h3>内容介绍</h3>
            </div>
            <div class="intro-content" v-html="renderedIntroduction"></div>
          </div>

          <div class="portal-evaluation" v-if="knowledge.evaluation">
            <div class="section-header">
              <i class="el-icon-star-on"></i>
              <h3>评价与建议</h3>
            </div>
            <div class="evaluation-content" v-html="renderedEvaluation"></div>
          </div>

          <div class="resource-links" v-if="externalLinks.length > 0">
            <div class="section-header">
              <i class="el-icon-link"></i>
              <h3>学习资源</h3>
            </div>
            <div class="links-grid">
              <a
                v-for="(link, index) in externalLinks"
                :key="index"
                :href="link.url"
                target="_blank"
                class="resource-card"
                :class="{ 'featured': link.featured }"
              >
                <div class="card-icon">
                  <i :class="link.icon || getDefaultIcon(link.type)"></i>
                </div>
                <div class="card-info">
                  <h4>{{ link.title }}</h4>
                  <p>{{ link.description }}</p>
                  <div class="card-meta">
                    <span class="rating" v-if="link.rating">
                      <i class="el-icon-star-on" v-for="n in 5" :key="n" :class="{ active: n <= link.rating }"></i>
                    </span>
                    <span class="tag" v-if="link.tag">{{ link.tag }}</span>
                  </div>
                </div>
                <div class="card-action">
                  <i class="el-icon-right"></i>
                </div>
              </a>
            </div>
          </div>

          <div class="portal-markdown" v-if="knowledge.content && showMarkdown">
            <div class="section-header">
              <i class="el-icon-document"></i>
              <h3>知识点详解</h3>
            </div>
            <div class="markdown-body" v-html="renderedContent"></div>
          </div>

          <div class="code-section" v-if="knowledge.codeExample">
            <div class="section-header">
              <i class="el-icon-code"></i>
              <h3>代码示例</h3>
              <el-button type="primary" size="small" icon="el-icon-video-play" @click="runCode">运行代码</el-button>
            </div>
            <pre class="code-block"><code>{{ knowledge.codeExample }}</code></pre>
          </div>
        </div>

        <div class="side-portal">
          <div class="info-card">
            <div class="section-header">
              <i class="el-icon-info"></i>
              <h3>学习信息</h3>
            </div>
            <div class="info-list">
              <div class="info-item">
                <span class="label">难度等级</span>
                <el-tag :type="getDifficultyType()" size="small">{{ getDifficultyText() }}</el-tag>
              </div>
              <div class="info-item">
                <span class="label">资源类型</span>
                <el-tag size="small">{{ getTypeName() }}</el-tag>
              </div>
              <div class="info-item">
                <span class="label">预计时长</span>
                <span class="value">{{ knowledge.estimatedTime || 30 }} 分钟</span>
              </div>
              <div class="info-item">
                <span class="label">学习状态</span>
                <el-tag :type="getStatusType()" size="small">{{ getStatusText() }}</el-tag>
              </div>
            </div>
          </div>

          <div class="action-card">
            <el-button type="primary" size="large" :icon="knowledge.studyStatus === 2 ? 'el-icon-check' : 'el-icon-edit'" :disabled="knowledge.studyStatus === 2" @click="markAsLearned" class="action-btn">
              {{ knowledge.studyStatus === 2 ? '已学习完成' : '标记为已学' }}
            </el-button>
            <el-button size="large" icon="el-icon-chat-dot-round" @click="openChatBot" class="action-btn">
              AI助教答疑
            </el-button>
            <el-button size="large" type="success" icon="el-icon-upload2" @click="openSubmitDialog" class="action-btn">
              贡献资源
            </el-button>
          </div>

          <div class="user-resources-card" v-if="approvedResources.length > 0">
            <div class="section-header">
              <i class="el-icon-present"></i>
              <h3>社区贡献资源</h3>
            </div>
            <div class="user-resource-list">
              <div v-for="resource in approvedResources" :key="resource.id" class="user-resource-item">
                <div class="user-resource-header">
                  <h4>{{ resource.title }}</h4>
                  <el-tag size="mini" type="success">已采纳</el-tag>
                </div>
                <p class="user-resource-desc">{{ resource.description }}</p>
                <div class="user-resource-meta">
                  <span class="contributor"><i class="el-icon-user"></i> {{ resource.userName }}</span>
                  <a v-if="resource.url" :href="resource.url" target="_blank" class="resource-link">访问资源 <i class="el-icon-right"></i></a>
                </div>
                <div v-if="resource.content" class="user-resource-content markdown-body" v-html="renderMarkdown(resource.content)"></div>
              </div>
            </div>
          </div>

          <div class="progress-card" v-if="totalCount > 0">
            <div class="section-header">
              <i class="el-icon-data-line"></i>
              <h3>学习进度</h3>
            </div>
            <div class="progress-info">
              <el-progress :percentage="progressPercentage" :color="progressColor" :stroke-width="10"></el-progress>
              <p>{{ completedCount }}/{{ totalCount }} 知识点</p>
            </div>
          </div>

          <div class="related-card" v-if="relatedPoints.length > 0">
            <div class="section-header">
              <i class="el-icon-connection"></i>
              <h3>相关知识点</h3>
            </div>
            <div class="related-list">
              <div v-for="item in relatedPoints" :key="item.id" class="related-item" @click="goToKnowledge(item.id)">
                <i class="el-icon-document"></i>
                <span>{{ item.name }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <el-dialog title="AI课程助教" :visible.sync="chatBotVisible" width="500px" :append-to-body="true" custom-class="chat-dialog">
      <ChatBot v-if="chatBotVisible" :context="knowledge?.name" />
    </el-dialog>

    <el-dialog title="贡献学习资源" :visible.sync="submitDialogVisible" width="700px" :append-to-body="true" custom-class="submit-dialog">
      <el-form :model="submissionForm" label-width="100px" class="submission-form">
        <el-form-item label="资源标题">
          <el-input v-model="submissionForm.title" placeholder="请输入资源标题" maxlength="200" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="资源链接">
          <el-input v-model="submissionForm.url" placeholder="请输入资源链接（可选）" maxlength="500"></el-input>
        </el-form-item>
        <el-form-item label="资源描述">
          <el-input v-model="submissionForm.description" type="textarea" :rows="2" placeholder="请简要描述这个资源" maxlength="500" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="资源内容">
          <el-input v-model="submissionForm.content" type="textarea" :rows="10" placeholder="请输入资源的详细内容（Markdown格式）" maxlength="5000"></el-input>
        </el-form-item>
        <el-form-item label="提交理由">
          <el-input v-model="submissionForm.reason" type="textarea" :rows="2" placeholder="请说明为什么这个资源对学习这个知识点有帮助" maxlength="500" show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitResource" :loading="submitting">提交审核</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import api from '@/api'
import ChatBot from '@/components/ChatBot.vue'

export default {
  name: 'KnowledgePage',
  components: { ChatBot },
  data() {
    return {
      loading: true,
      knowledge: null,
      relatedPoints: [],
      chatBotVisible: false,
      completedCount: 0,
      totalCount: 0,
      externalLinks: [],
      submitDialogVisible: false,
      submitting: false,
      submissionForm: {
        title: '',
        url: '',
        description: '',
        content: '',
        reason: ''
      },
      approvedResources: []
    }
  },
  computed: {
    renderedContent() {
      if (!this.knowledge?.content) return ''
      return this.renderMarkdown(this.knowledge.content)
    },
    renderedIntroduction() {
      if (!this.knowledge?.introduction) return ''
      return this.renderMarkdown(this.knowledge.introduction)
    },
    renderedEvaluation() {
      if (!this.knowledge?.evaluation) return ''
      return this.renderMarkdown(this.knowledge.evaluation)
    },
    showMarkdown() {
      return this.knowledge?.content && !this.knowledge?.introduction
    },
    progressPercentage() {
      if (this.totalCount === 0) return 0
      return Math.round((this.completedCount / this.totalCount) * 100)
    },
    progressColor() {
      if (this.progressPercentage < 30) return '#F56C6C'
      if (this.progressPercentage < 70) return '#E6A23C'
      return '#67C23A'
    }
  },
  watch: {
    '$route.params.id': { immediate: true, handler() { this.loadKnowledge() } }
  },
  methods: {
    async loadKnowledge() {
      this.loading = true
      try {
        const id = this.$route.params.id
        const res = await api.knowledgeGraph.getKnowledgePointDetail(id)
        if (res.code === 200) {
          this.knowledge = res.data
          this.relatedPoints = res.data.relatedPoints || []
          this.completedCount = res.data.completedCount || 0
          this.totalCount = res.data.totalCount || 0
          this.parseExternalLinks()
          this.loadApprovedResources()
        }
      } catch (error) {
        console.error('加载知识点详情失败:', error)
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },
    openSubmitDialog() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      if (!user.id) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      this.submissionForm = {
        title: '',
        url: '',
        description: '',
        content: '',
        reason: ''
      }
      this.submitDialogVisible = true
    },
    async submitResource() {
      if (!this.submissionForm.title) {
        this.$message.warning('请输入资源标题')
        return
      }
      if (!this.submissionForm.content && !this.submissionForm.url) {
        this.$message.warning('请输入资源内容或链接')
        return
      }
      this.submitting = true
      try {
        const res = await api.knowledgeGraph.submitResource({
          knowledgePointId: this.knowledge.id,
          ...this.submissionForm
        })
        if (res.code === 200) {
          this.$message.success('提交成功，等待管理员审核')
          this.submitDialogVisible = false
        } else {
          this.$message.error(res.message || '提交失败')
        }
      } catch (error) {
        this.$message.error('提交失败')
      } finally {
        this.submitting = false
      }
    },
    parseExternalLinks() {
      if (this.knowledge?.externalLinks) {
        try {
          this.externalLinks = JSON.parse(this.knowledge.externalLinks)
        } catch (e) {
          this.externalLinks = []
        }
      }
    },
    async loadApprovedResources() {
      try {
        const res = await api.knowledgeGraph.getApprovedResources(this.knowledge.id)
        if (res.code === 200) {
          this.approvedResources = res.data || []
        }
      } catch (error) {
        console.error('加载已采纳资源失败:', error)
      }
    },
    renderMarkdown(content) {
      marked.setOptions({
        highlight: (code, lang) => {
          if (lang && hljs.getLanguage(lang)) return hljs.highlight(code, { language: lang }).value
          return hljs.highlightAuto(code).value
        },
        breaks: true
      })
      return marked(content)
    },
    getHeaderGradient() {
      const gradients = {
        video: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        project: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
        document: 'linear-gradient(135deg, #ee0979 0%, #ff6a00 100%)',
        tool: 'linear-gradient(135deg, #36d1dc 0%, #5b86e5 100%)',
        course: 'linear-gradient(135deg, #c471ed 0%, #f64f59 100%)',
        default: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      }
      return gradients[this.knowledge?.resourceType] || gradients.default
    },
    getTypeIcon() {
      const icons = {
        video: 'el-icon-video-camera',
        project: 'el-icon-folder-opened',
        document: 'el-icon-document',
        tool: 'el-icon-tools',
        course: 'el-icon-reading'
      }
      return icons[this.knowledge?.resourceType] || 'el-icon-document'
    },
    getTypeName() {
      const names = {
        video: '视频学习',
        project: '项目实战',
        document: '技术文档',
        tool: '开发工具',
        course: '在线课程'
      }
      return names[this.knowledge?.resourceType] || '知识文档'
    },
    getDefaultIcon(type) {
      const icons = { video: 'el-icon-video-camera', project: 'el-icon-folder', doc: 'el-icon-document', tool: 'el-icon-setting' }
      return icons[type] || 'el-icon-link'
    },
    getDifficultyText() {
      const texts = ['', '入门', '基础', '进阶', '高级']
      return texts[this.knowledge?.difficulty] || '基础'
    },
    getDifficultyType() {
      const types = ['', 'success', 'info', 'warning', 'danger']
      return types[this.knowledge?.difficulty] || 'info'
    },
    getStatusText() {
      const texts = ['未学习', '学习中', '已学习']
      return texts[this.knowledge?.studyStatus] || '未学习'
    },
    getStatusType() {
      const types = ['info', 'warning', 'success']
      return types[this.knowledge?.studyStatus] || 'info'
    },
    async markAsLearned() {
      try {
        const res = await api.knowledgeGraph.markPointAsLearned(this.knowledge.id)
        if (res.code === 200) {
          this.$message.success('已标记为已学')
          this.knowledge.studyStatus = 2
          this.completedCount++
        }
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    goBack() { this.$router.push('/knowledge-graph') },
    goToKnowledge(id) { this.$router.push(`/knowledge/${id}`) },
    runCode() {
      if (this.knowledge?.codeExample) {
        localStorage.setItem('runCode', this.knowledge.codeExample)
        this.$router.push('/code')
      }
    },
    openChatBot() { this.chatBotVisible = true }
  }
}
</script>

<style scoped>
.knowledge-portal { min-height: calc(100vh - 60px); background: #f0f2f5; }
.loading-container { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 400px; gap: 16px; color: #909399; }
.loading-spinner { width: 40px; height: 40px; border: 3px solid #e6e6e6; border-top-color: #409EFF; border-radius: 50%; animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.portal-header { padding: 20px 24px; }
.header-content { max-width: 1400px; margin: 0 auto; display: flex; align-items: center; gap: 20px; }
.back-btn { background: rgba(255,255,255,0.2); border: none; color: white; }
.back-btn:hover { background: rgba(255,255,255,0.3); }
.breadcrumb { color: rgba(255,255,255,0.9); font-size: 14px; display: flex; align-items: center; gap: 8px; }

.portal-content { max-width: 1400px; margin: 0 auto; padding: 24px; display: flex; gap: 24px; }
.main-portal { flex: 1; display: flex; flex-direction: column; gap: 20px; }
.side-portal { width: 320px; display: flex; flex-direction: column; gap: 20px; }

.portal-title-section { background: white; border-radius: 12px; padding: 32px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.type-badge { display: inline-flex; align-items: center; gap: 6px; padding: 6px 12px; border-radius: 20px; font-size: 12px; color: white; margin-bottom: 12px; }
.type-badge.video { background: linear-gradient(135deg, #667eea, #764ba2); }
.type-badge.project { background: linear-gradient(135deg, #11998e, #38ef7d); }
.type-badge.document { background: linear-gradient(135deg, #ee0979, #ff6a00); }
.type-badge.tool { background: linear-gradient(135deg, #36d1dc, #5b86e5); }
.type-badge.course { background: linear-gradient(135deg, #c471ed, #f64f59); }
.portal-title { margin: 0 0 12px 0; font-size: 32px; color: #1a1a1a; }
.portal-description { margin: 0; color: #666; font-size: 16px; line-height: 1.6; }

.section-header { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 2px solid #f0f0f0; }
.section-header i { font-size: 20px; color: #409EFF; }
.section-header h3 { margin: 0; font-size: 18px; color: #303133; flex: 1; }
.section-header .el-button { margin-left: auto; }

.portal-intro, .portal-evaluation, .portal-markdown, .resource-links, .code-section { background: white; border-radius: 12px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.intro-content, .evaluation-content { color: #303133; line-height: 1.8; }

.links-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.resource-card { display: flex; align-items: center; gap: 16px; padding: 20px; background: #fafafa; border-radius: 10px; text-decoration: none; color: inherit; transition: all 0.3s; border: 1px solid #f0f0f0; }
.resource-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); border-color: #409EFF; }
.resource-card.featured { background: linear-gradient(135deg, #667eea15, #764ba215); border-color: #667eea; }
.card-icon { width: 48px; height: 48px; display: flex; align-items: center; justify-content: center; background: #409EFF; color: white; border-radius: 10px; font-size: 20px; }
.featured .card-icon { background: linear-gradient(135deg, #667eea, #764ba2); }
.card-info { flex: 1; }
.card-info h4 { margin: 0 0 6px 0; font-size: 16px; color: #303133; }
.card-info p { margin: 0 0 8px 0; font-size: 13px; color: #909399; }
.card-meta { display: flex; align-items: center; gap: 8px; }
.card-meta .rating i { color: #dcdfe6; font-size: 12px; }
.card-meta .rating i.active { color: #f7ba2a; }
.card-meta .tag { background: #ecf5ff; color: #409EFF; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
.card-action { color: #c0c4cc; font-size: 18px; }
.resource-card:hover .card-action { color: #409EFF; }

.markdown-body { color: #303133; line-height: 1.8; }
.markdown-body :deep(h1), .markdown-body :deep(h2), .markdown-body :deep(h3) { margin: 20px 0 12px; color: #1a1a1a; }
.markdown-body :deep(p) { margin: 12px 0; }
.markdown-body :deep(code) { background: #f5f7fa; padding: 2px 6px; border-radius: 4px; color: #e96900; }
.markdown-body :deep(pre) { background: #282c34; padding: 16px; border-radius: 8px; overflow-x: auto; margin: 16px 0; }
.markdown-body :deep(pre code) { background: transparent; color: #abb2bf; }
.markdown-body :deep(ul), .markdown-body :deep(ol) { padding-left: 24px; margin: 12px 0; }
.markdown-body :deep(blockquote) { border-left: 4px solid #409EFF; padding-left: 16px; margin: 16px 0; color: #666; }

.code-block { background: #282c34; padding: 20px; border-radius: 8px; overflow-x: auto; margin: 0; }
.code-block code { color: #abb2bf; font-family: 'Consolas', monospace; font-size: 14px; line-height: 1.6; }

.info-card, .action-card, .progress-card, .related-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.info-list { display: flex; flex-direction: column; gap: 12px; }
.info-item { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
.info-item:last-child { border-bottom: none; }
.info-item .label { color: #909399; font-size: 14px; }
.info-item .value { color: #303133; font-weight: 500; }

.action-btn { width: 100%; margin-bottom: 10px; }
.action-btn:last-child { margin-bottom: 0; }

.progress-info p { margin: 12px 0 0 0; text-align: center; font-size: 13px; color: #909399; }

.related-list { display: flex; flex-direction: column; gap: 8px; }
.related-item { display: flex; align-items: center; gap: 10px; padding: 12px; background: #fafafa; border-radius: 8px; cursor: pointer; color: #606266; transition: all 0.3s; }
.related-item:hover { background: #ecf5ff; color: #409EFF; }

.user-resources-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.user-resource-list { display: flex; flex-direction: column; gap: 16px; }
.user-resource-item { padding: 16px; background: #fafafa; border-radius: 10px; border: 1px solid #ebeef5; }
.user-resource-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.user-resource-header h4 { margin: 0; font-size: 16px; color: #303133; }
.user-resource-desc { margin: 0 0 12px 0; color: #606266; font-size: 14px; line-height: 1.5; }
.user-resource-meta { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.user-resource-meta .contributor { color: #909399; font-size: 13px; display: flex; align-items: center; gap: 4px; }
.user-resource-meta .resource-link { color: #409EFF; font-size: 13px; text-decoration: none; display: flex; align-items: center; gap: 4px; }
.user-resource-meta .resource-link:hover { text-decoration: underline; }
.user-resource-content { margin-top: 12px; padding-top: 12px; border-top: 1px dashed #e4e7ed; }

.submit-dialog .el-dialog__body { padding: 20px 30px; }
.submission-form .el-form-item { margin-bottom: 18px; }

@media (max-width: 1000px) {
  .portal-content { flex-direction: column; }
  .side-portal { width: 100%; }
}
</style>

<style>
.chat-dialog .el-dialog__body { padding: 0; height: 500px; }
</style>
