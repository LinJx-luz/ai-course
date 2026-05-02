<template>
  <div class="tech-review-page">
    <div class="page-header">
      <h2>前沿技术审核</h2>
      <p>审核学生提交的前沿技术文章</p>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <div v-else-if="articles.length === 0" class="empty-container">
      <i class="el-icon-document-checked"></i>
      <p>暂无待审核文章</p>
    </div>

    <div v-else class="articles-list">
      <div v-for="article in articles" :key="article.id" class="article-card">
        <div class="article-header">
          <h3>{{ article.title }}</h3>
          <div class="article-meta">
            <span><i class="el-icon-folder"></i> {{ article.category || '未分类' }}</span>
            <span><i class="el-icon-time"></i> {{ formatDate(article.createTime) }}</span>
            <span v-if="article.userId"><i class="el-icon-user"></i> 用户ID: {{ article.userId }}</span>
          </div>
        </div>
        
        <div class="article-summary">
          {{ article.summary || '暂无摘要' }}
        </div>

        <div class="article-content-preview">
          <div class="preview-label">内容预览：</div>
          <div class="preview-text">{{ article.content ? article.content.substring(0, 300) + '...' : '暂无内容' }}</div>
        </div>

        <div class="article-info">
          <div class="info-item" v-if="article.tags">
            <span class="label">标签：</span>
            <el-tag v-for="tag in parseTags(article.tags)" :key="tag" size="mini" effect="plain">{{ tag }}</el-tag>
          </div>
          <div class="info-item" v-if="article.source">
            <span class="label">来源：</span>{{ article.source }}
          </div>
          <div class="info-item">
            <span class="label">类型：</span>{{ article.isOriginal === 1 ? '原创' : '转载' }}
          </div>
        </div>

        <div class="article-actions">
          <div class="reward-input">
            <span>奖励积分：</span>
            <el-input-number v-model="article.rewardPoints" :min="0" :max="100" size="small"></el-input-number>
          </div>
          <div class="action-buttons">
            <el-button type="success" @click="approveArticle(article)" :loading="article.approving">
              <i class="el-icon-check"></i> 通过
            </el-button>
            <el-button type="danger" @click="showRejectDialog(article)">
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
        <el-button type="danger" @click="rejectArticle" :loading="rejecting">确认拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'TechReview',
  data() {
    return {
      loading: true,
      articles: [],
      rejectDialogVisible: false,
      rejectReason: '',
      rejecting: false,
      currentArticle: null
    }
  },
  mounted() {
    this.loadPendingArticles()
  },
  methods: {
    async loadPendingArticles() {
      this.loading = true
      try {
        const res = await request.get('/tech/admin/pending')
        if (res.code === 200) {
          this.articles = res.data.map(a => ({
            ...a,
            rewardPoints: 10,
            approving: false
          }))
        }
      } catch (error) {
        console.error('加载待审核文章失败', error)
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },
    async approveArticle(article) {
      article.approving = true
      try {
        const res = await request.post(`/tech/admin/approve/${article.id}?rewardPoints=${article.rewardPoints}`)
        if (res.code === 200) {
          this.$message.success(res.data || '审核通过')
          this.articles = this.articles.filter(a => a.id !== article.id)
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      } finally {
        article.approving = false
      }
    },
    showRejectDialog(article) {
      this.currentArticle = article
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },
    async rejectArticle() {
      if (!this.currentArticle) return
      
      this.rejecting = true
      try {
        const params = this.rejectReason ? `?reason=${encodeURIComponent(this.rejectReason)}` : ''
        const res = await request.post(`/tech/admin/reject/${this.currentArticle.id}${params}`)
        if (res.code === 200) {
          this.$message.success('已拒绝')
          this.articles = this.articles.filter(a => a.id !== this.currentArticle.id)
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
    parseTags(tags) {
      if (!tags) return []
      return tags.split(',').map(t => t.trim()).filter(t => t)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.tech-review-page {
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

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.article-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.article-header h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 10px;
}

.article-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.article-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.article-summary {
  margin: 15px 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
}

.article-content-preview {
  margin: 15px 0;
}

.preview-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 5px;
}

.preview-text {
  padding: 10px;
  background: #fafafa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
}

.article-info {
  margin: 15px 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.info-item {
  margin-bottom: 5px;
  font-size: 14px;
  color: #606266;
}

.info-item .label {
  color: #909399;
  margin-right: 5px;
}

.article-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.reward-input {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}

.action-buttons {
  display: flex;
  gap: 10px;
}
</style>
