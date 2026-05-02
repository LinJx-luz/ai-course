<template>
  <div class="tech-page">
    <div class="page-header">
      <h2>前沿技术</h2>
      <p class="subtitle">探索AI领域最新技术动态与研究成果</p>
    </div>

    <div class="action-bar">
      <div class="category-tabs">
        <span 
          class="tab-item" 
          :class="{ active: currentCategory === '' }"
          @click="changeCategory('')"
        >
          全部
        </span>
        <span 
          v-for="cat in categories" 
          :key="cat"
          class="tab-item" 
          :class="{ active: currentCategory === cat }"
          @click="changeCategory(cat)"
        >
          {{ cat }}
        </span>
      </div>
      <div class="action-buttons">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索文章"
          prefix-icon="el-icon-search"
          clearable
          style="width: 200px; margin-right: 10px"
          @keyup.enter.native="searchArticles"
        />
        <el-button type="primary" @click="showSubmitDialog">
          <i class="el-icon-edit"></i> 发布文章
        </el-button>
      </div>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <div v-else-if="articles.length === 0" class="empty-container">
      <i class="el-icon-document"></i>
      <p>暂无文章</p>
    </div>

    <div v-else class="articles-list">
      <div 
        v-for="article in articles" 
        :key="article.id" 
        class="article-card"
        @click="showDetail(article)"
      >
        <div class="article-cover" v-if="article.coverUrl">
          <img :src="article.coverUrl" alt="封面">
        </div>
        <div class="article-content">
          <div class="article-header">
            <h3 class="article-title">
              <el-tag v-if="article.isTop === 1" type="danger" size="mini" effect="dark">置顶</el-tag>
              {{ article.title }}
            </h3>
            <div class="article-meta">
              <span class="meta-item">
                <i class="el-icon-folder"></i>
                {{ article.category || '未分类' }}
              </span>
              <span class="meta-item">
                <i class="el-icon-user"></i>
                {{ article.author || '匿名' }}
              </span>
              <span class="meta-item">
                <i class="el-icon-time"></i>
                {{ formatDate(article.publishTime) }}
              </span>
            </div>
          </div>
          <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
          <div class="article-footer">
            <div class="tags">
              <el-tag 
                v-for="tag in parseTags(article.tags)" 
                :key="tag" 
                size="mini" 
                effect="plain"
              >
                {{ tag }}
              </el-tag>
            </div>
            <div class="stats">
              <span class="stat-item">
                <i class="el-icon-view"></i>
                {{ article.viewCount || 0 }}
              </span>
              <span class="stat-item">
                <i class="el-icon-star-on"></i>
                {{ article.likeCount || 0 }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      :title="detailArticle ? detailArticle.title : ''" 
      :visible.sync="detailVisible" 
      width="800px"
      custom-class="detail-dialog"
    >
      <div v-if="detailArticle" class="detail-content">
        <div class="detail-meta">
          <span><i class="el-icon-folder"></i> {{ detailArticle.category || '未分类' }}</span>
          <span><i class="el-icon-user"></i> {{ detailArticle.author || '匿名' }}</span>
          <span><i class="el-icon-time"></i> {{ formatDate(detailArticle.publishTime) }}</span>
          <span v-if="detailArticle.source"><i class="el-icon-link"></i> 来源: {{ detailArticle.source }}</span>
        </div>
        
        <div class="detail-body">
          <div class="content-html" v-html="formatContent(detailArticle.content)"></div>
        </div>

        <div class="detail-footer">
          <el-button type="primary" @click="likeArticle(detailArticle.id)">
            <i class="el-icon-star-on"></i> 点赞 ({{ detailArticle.likeCount || 0 }})
          </el-button>
          <el-button v-if="detailArticle.sourceUrl" type="text" @click="openSource(detailArticle.sourceUrl)">
            查看原文
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog 
      title="发布文章" 
      :visible.sync="submitDialogVisible" 
      width="700px"
    >
      <el-form :model="submitForm" label-width="100px" :rules="submitRules" ref="submitFormRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="submitForm.title" placeholder="请输入文章标题" maxlength="100" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="submitForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="AI技术" value="AI技术"></el-option>
            <el-option label="AI应用" value="AI应用"></el-option>
            <el-option label="AI研究" value="AI研究"></el-option>
            <el-option label="行业动态" value="行业动态"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input 
            type="textarea" 
            v-model="submitForm.summary" 
            placeholder="请输入文章摘要（可选）"
            :rows="2"
            maxlength="300"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input 
            type="textarea" 
            v-model="submitForm.content" 
            placeholder="请输入文章内容，支持Markdown格式"
            :rows="10"
          ></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="submitForm.tags" placeholder="多个标签用逗号分隔，如：GPT,大模型,多模态"></el-input>
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="submitForm.source" placeholder="文章来源（可选）"></el-input>
        </el-form-item>
        <el-form-item label="原文链接">
          <el-input v-model="submitForm.sourceUrl" placeholder="原文地址（可选）"></el-input>
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="submitForm.coverUrl" placeholder="封面图URL（可选）"></el-input>
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="submitForm.isOriginal">
            <el-radio :label="0">转载</el-radio>
            <el-radio :label="1">原创</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div class="submit-tips">
        <i class="el-icon-info"></i>
        发布成功并通过审核后，将获得<span class="highlight">10积分</span>奖励！
      </div>
      <span slot="footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitArticle" :loading="submitting">提交审核</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'TechArticles',
  data() {
    return {
      loading: true,
      articles: [],
      categories: [],
      currentCategory: '',
      searchKeyword: '',
      detailVisible: false,
      detailArticle: null,
      submitDialogVisible: false,
      submitting: false,
      submitForm: {
        title: '',
        category: '',
        summary: '',
        content: '',
        tags: '',
        source: '',
        sourceUrl: '',
        coverUrl: '',
        isOriginal: 0
      },
      submitRules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        category: [{ required: true, message: '请选择分类', trigger: 'change' }],
        content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadArticles()
    this.loadCategories()
  },
  methods: {
    async loadArticles() {
      this.loading = true
      try {
        const params = {}
        if (this.currentCategory) {
          params.category = this.currentCategory
        }
        if (this.searchKeyword) {
          params.keyword = this.searchKeyword
        }
        
        const res = await request.get('/tech/list', { params })
        if (res.code === 200) {
          this.articles = res.data
        }
      } catch (error) {
        console.error('加载文章列表失败', error)
      } finally {
        this.loading = false
      }
    },
    async loadCategories() {
      try {
        const res = await request.get('/tech/categories')
        if (res.code === 200) {
          this.categories = res.data
        }
      } catch (error) {
        console.error('加载分类失败', error)
      }
    },
    changeCategory(category) {
      this.currentCategory = category
      this.loadArticles()
    },
    searchArticles() {
      this.loadArticles()
    },
    showDetail(article) {
      this.detailArticle = article
      this.detailVisible = true
    },
    async likeArticle(id) {
      try {
        const res = await request.post(`/tech/${id}/like`)
        if (res.code === 200) {
          this.$message.success('点赞成功')
          if (this.detailArticle) {
            this.detailArticle.likeCount = (this.detailArticle.likeCount || 0) + 1
          }
          const article = this.articles.find(a => a.id === id)
          if (article) {
            article.likeCount = (article.likeCount || 0) + 1
          }
        }
      } catch (error) {
        this.$message.error('点赞失败')
      }
    },
    showSubmitDialog() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$message.warning('请先登录')
        this.$router.push('/login?redirect=/tech')
        return
      }
      this.submitForm = {
        title: '',
        category: '',
        summary: '',
        content: '',
        tags: '',
        source: '',
        sourceUrl: '',
        coverUrl: '',
        isOriginal: 0
      }
      this.submitDialogVisible = true
    },
    async submitArticle() {
      this.$refs.submitFormRef.validate(async (valid) => {
        if (!valid) return
        
        this.submitting = true
        try {
          const res = await request.post('/tech/submit', this.submitForm)
          if (res.code === 200) {
            this.$message.success('提交成功，等待审核')
            this.submitDialogVisible = false
          } else {
            this.$message.error(res.message || '提交失败')
          }
        } catch (error) {
          if (error.response && error.response.status === 401) {
            this.$message.error('请先登录')
            this.$router.push('/login?redirect=/tech')
          } else {
            this.$message.error('提交失败，请稍后重试')
          }
        } finally {
          this.submitting = false
        }
      })
    },
    parseTags(tags) {
      if (!tags) return []
      return tags.split(',').map(t => t.trim()).filter(t => t)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br>').replace(/##\s*(.+)/g, '<h3>$1</h3>').replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    },
    openSource(url) {
      window.open(url, '_blank')
    }
  }
}
</script>

<style scoped>
.tech-page {
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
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

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.category-tabs {
  display: flex;
  gap: 10px;
}

.tab-item {
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  background: #f5f7fa;
  transition: all 0.3s;
}

.tab-item:hover {
  background: #e6f7ff;
  color: #409eff;
}

.tab-item.active {
  background: #409eff;
  color: #fff;
}

.action-buttons {
  display: flex;
  align-items: center;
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
  gap: 15px;
}

.article-card {
  display: flex;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.article-cover {
  width: 200px;
  min-height: 150px;
  flex-shrink: 0;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.article-header {
  margin-bottom: 10px;
}

.article-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.article-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-summary {
  flex: 1;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tags {
  display: flex;
  gap: 8px;
}

.stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 12px;
}

.detail-dialog .detail-content {
  padding: 20px 0;
}

.detail-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
  color: #909399;
  font-size: 14px;
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-body {
  min-height: 200px;
  line-height: 1.8;
  color: #303133;
}

.content-html {
  white-space: pre-wrap;
}

.content-html h3 {
  margin: 20px 0 10px;
  color: #303133;
  font-size: 16px;
}

.detail-footer {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.submit-tips {
  background: #fdf6ec;
  padding: 10px 15px;
  border-radius: 4px;
  color: #e6a23c;
  font-size: 13px;
  margin-top: 10px;
}

.submit-tips .highlight {
  color: #f56c6c;
  font-weight: bold;
}
</style>
