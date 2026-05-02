<template>
  <div class="resource-review-page">
    <div class="page-header">
      <h2>资源贡献审核</h2>
      <p>审核用户提交的学习资源</p>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <div v-else-if="submissions.length === 0" class="empty-container">
      <i class="el-icon-document-checked"></i>
      <p>暂无待审核资源</p>
    </div>

    <div v-else class="submissions-list">
      <div v-for="submission in submissions" :key="submission.id" class="submission-card">
        <div class="submission-header">
          <h3>{{ submission.title }}</h3>
          <div class="submission-meta">
            <span><i class="el-icon-folder"></i> 知识点: {{ submission.knowledgePointName || 'ID: ' + submission.knowledgePointId }}</span>
            <span><i class="el-icon-time"></i> {{ formatDate(submission.createTime) }}</span>
            <span v-if="submission.userName"><i class="el-icon-user"></i> {{ submission.userName }}</span>
            <span v-else-if="submission.userId"><i class="el-icon-user"></i> 用户ID: {{ submission.userId }}</span>
          </div>
        </div>

        <div class="submission-desc" v-if="submission.description">
          <div class="desc-label">资源描述：</div>
          <div class="desc-text">{{ submission.description }}</div>
        </div>

        <div class="submission-link" v-if="submission.url">
          <div class="link-label">资源链接：</div>
          <a :href="submission.url" target="_blank" class="resource-url">{{ submission.url }}</a>
        </div>

        <div class="submission-reason" v-if="submission.reason">
          <div class="reason-label">提交理由：</div>
          <div class="reason-text">{{ submission.reason }}</div>
        </div>

        <div class="submission-content-preview" v-if="submission.content">
          <div class="preview-label">资源内容：</div>
          <div class="preview-text">{{ submission.content.substring(0, 500) }}{{ submission.content.length > 500 ? '...' : '' }}</div>
        </div>

        <div class="submission-actions">
          <div class="action-buttons">
            <el-button type="success" @click="approveSubmission(submission)" :loading="submission.approving">
              <i class="el-icon-check"></i> 采纳
            </el-button>
            <el-button type="danger" @click="showRejectDialog(submission)">
              <i class="el-icon-close"></i> 拒绝
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog title="拒绝原因" :visible.sync="rejectDialogVisible" width="400px">
      <el-input
        type="textarea"
        v-model="rejectReason"
        placeholder="请输入拒绝原因（可选）"
        :rows="3"
      ></el-input>
      <span slot="footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="rejectSubmission" :loading="rejecting">确认拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { marked } from 'marked'
import api from '@/api'

export default {
  name: 'ResourceReview',
  data() {
    return {
      loading: true,
      submissions: [],
      rejectDialogVisible: false,
      rejectReason: '',
      rejecting: false,
      currentSubmission: null
    }
  },
  mounted() {
    this.loadPendingSubmissions()
  },
  methods: {
    async loadPendingSubmissions() {
      this.loading = true
      try {
        const res = await api.knowledgeGraph.getPendingSubmissions()
        if (res.code === 200) {
          this.submissions = res.data.map(s => ({
            ...s,
            approving: false
          }))
        }
      } catch (error) {
        console.error('加载待审核资源失败', error)
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },
    async approveSubmission(submission) {
      submission.approving = true
      try {
        const res = await api.knowledgeGraph.reviewResource(submission.id, 1, '')
        if (res.code === 200) {
          this.$message.success('已采纳该资源')
          this.submissions = this.submissions.filter(s => s.id !== submission.id)
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      } finally {
        submission.approving = false
      }
    },
    showRejectDialog(submission) {
      this.currentSubmission = submission
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },
    async rejectSubmission() {
      if (!this.currentSubmission) return

      this.rejecting = true
      try {
        const res = await api.knowledgeGraph.reviewResource(this.currentSubmission.id, 2, this.rejectReason)
        if (res.code === 200) {
          this.$message.success('已拒绝')
          this.submissions = this.submissions.filter(s => s.id !== this.currentSubmission.id)
          this.rejectDialogVisible = false
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      } finally {
        this.rejecting = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    renderMarkdown(content) {
      marked.setOptions({ breaks: true })
      return marked(content)
    }
  }
}
</script>

<style scoped>
.resource-review-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 5px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.loading-container,
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}

.empty-container i {
  font-size: 60px;
  margin-bottom: 20px;
}

.submissions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.submission-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.submission-header h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 10px;
}

.submission-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.submission-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.submission-desc,
.submission-reason {
  margin: 15px 0;
}

.desc-label,
.reason-label,
.link-label,
.preview-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 5px;
}

.desc-text,
.reason-text {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.resource-url {
  display: block;
  padding: 10px;
  background: #ecf5ff;
  border-radius: 4px;
  font-size: 14px;
  color: #409EFF;
  text-decoration: none;
  word-break: break-all;
}

.resource-url:hover {
  text-decoration: underline;
}

.submission-content-preview {
  margin: 15px 0;
}

.preview-text {
  padding: 10px;
  background: #fafafa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
  max-height: 200px;
  overflow-y: auto;
}

.submission-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.action-buttons {
  display: flex;
  gap: 10px;
}
</style>