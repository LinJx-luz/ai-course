<template>
  <div class="competition-detail-page">
    <div v-loading="loading" class="detail-container">
      <template v-if="competition">
        <div class="back-nav">
          <el-button type="text" @click="goBack">
            <i class="el-icon-arrow-left"></i> 返回竞赛列表
          </el-button>
        </div>

        <div class="detail-header">
          <div class="header-badges">
            <span class="level-badge" :class="competition.level">
              {{ getLevelText(competition.level) }}
            </span>
            <span class="status-badge" :class="competition.status">
              {{ getStatusText(competition.status) }}
            </span>
          </div>
          <h1 class="competition-title">{{ competition.name }}</h1>
          <div class="competition-organizer">
            <i class="el-icon-office-building"></i>
            主办单位：{{ competition.organizer || '待定' }}
          </div>
        </div>

        <div class="detail-body">
          <div class="main-content">
            <div class="section-card">
              <div class="section-header">
                <i class="el-icon-document"></i>
                <span>竞赛简介</span>
              </div>
              <div class="section-body">
                <p>{{ competition.description }}</p>
              </div>
            </div>

            <div class="section-card" v-if="competition.content">
              <div class="section-header">
                <i class="el-icon-tickets"></i>
                <span>竞赛内容</span>
              </div>
              <div class="section-body markdown-content" v-html="renderMarkdown(competition.content)"></div>
            </div>

            <div class="section-card" v-if="competition.requirements">
              <div class="section-header">
                <i class="el-icon-warning"></i>
                <span>参赛要求</span>
              </div>
              <div class="section-body markdown-content" v-html="renderMarkdown(competition.requirements)"></div>
            </div>

            <div class="section-card" v-if="competition.awards">
              <div class="section-header">
                <i class="el-icon-trophy"></i>
                <span>奖项设置</span>
              </div>
              <div class="section-body markdown-content" v-html="renderMarkdown(competition.awards)"></div>
            </div>
          </div>

          <div class="side-info">
            <div class="info-card">
              <div class="info-title">时间安排</div>
              <div class="info-item">
                <span class="info-label">报名开始</span>
                <span class="info-value">{{ formatDate(competition.registrationStart) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">报名截止</span>
                <span class="info-value">{{ formatDate(competition.registrationEnd) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">比赛开始</span>
                <span class="info-value">{{ formatDate(competition.competitionStart) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">比赛结束</span>
                <span class="info-value">{{ formatDate(competition.competitionEnd) }}</span>
              </div>
            </div>

            <div class="info-card">
              <div class="info-title">统计信息</div>
              <div class="info-item">
                <span class="info-label">浏览次数</span>
                <span class="info-value">{{ competition.viewCount || 0 }} 次</span>
              </div>
            </div>

            <div class="action-card" v-if="competition.status === 'registering'">
              <div class="action-title">立即报名</div>
              <p class="action-desc">报名截止时间：{{ formatDate(competition.registrationEnd) }}</p>
              <el-button type="primary" size="large" block>
                <i class="el-icon-edit"></i> 立即报名
              </el-button>
            </div>

            <div class="action-card ended" v-else-if="competition.status === 'ended'">
              <div class="action-title">竞赛已结束</div>
              <p class="action-desc">感谢您的关注，请期待下一届比赛</p>
            </div>

            <div class="action-card upcoming" v-else-if="competition.status === 'upcoming'">
              <div class="action-title">即将开始</div>
              <p class="action-desc">报名开始时间：{{ formatDate(competition.registrationStart) }}</p>
              <el-button type="info" size="large" block disabled>
                敬请期待
              </el-button>
            </div>

            <div class="action-card ongoing" v-else-if="competition.status === 'ongoing'">
              <div class="action-title">比赛进行中</div>
              <p class="action-desc">比赛结束时间：{{ formatDate(competition.competitionEnd) }}</p>
              <el-button type="success" size="large" block>
                <i class="el-icon-video-play"></i> 进入比赛
              </el-button>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'CompetitionDetail',
  data() {
    return {
      loading: false,
      competition: null
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      const id = this.$route.params.id
      if (!id) {
        this.$message.error('竞赛ID不存在')
        this.goBack()
        return
      }
      
      this.loading = true
      try {
        const res = await request.get(`/competition/${id}`)
        if (res.code === 200) {
          this.competition = res.data
        } else {
          this.$message.error(res.message || '加载失败')
        }
      } catch (error) {
        console.error('加载竞赛详情失败', error)
        this.$message.error('加载竞赛详情失败')
      } finally {
        this.loading = false
      }
    },
    goBack() {
      this.$router.push('/competition')
    },
    getLevelText(level) {
      const map = {
        national: '国家级',
        provincial: '省级',
        school: '校级'
      }
      return map[level] || level
    },
    getStatusText(status) {
      const map = {
        upcoming: '即将开始',
        registering: '报名中',
        ongoing: '进行中',
        ended: '已结束'
      }
      return map[status] || status
    },
    formatDate(dateStr) {
      if (!dateStr) return '待定'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    },
    renderMarkdown(content) {
      if (!content) return ''
      return content
        .replace(/## (.*)/g, '<h3>$1</h3>')
        .replace(/### (.*)/g, '<h4>$1</h4>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n\n/g, '</p><p>')
        .replace(/\n/g, '<br>')
        .replace(/^/, '<p>')
        .replace(/$/, '</p>')
    }
  }
}
</script>

<style scoped>
.competition-detail-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.back-nav {
  margin-bottom: 16px;
}

.detail-header {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.header-badges {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.level-badge {
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
}

.level-badge.national {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  color: #fff;
}

.level-badge.provincial {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.level-badge.school {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
}

.status-badge {
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 14px;
}

.status-badge.upcoming {
  background: #fdf6ec;
  color: #E6A23C;
}

.status-badge.registering {
  background: #f0f9eb;
  color: #67C23A;
}

.status-badge.ongoing {
  background: #ecf5ff;
  color: #409EFF;
}

.status-badge.ended {
  background: #f4f4f5;
  color: #909399;
}

.competition-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.competition-organizer {
  font-size: 14px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 8px;
}

.competition-organizer i {
  color: #409EFF;
}

.detail-body {
  display: flex;
  gap: 20px;
}

.main-content {
  flex: 1;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  border-bottom: 1px solid #EBEEF5;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.section-header i {
  color: #409EFF;
}

.section-body {
  padding: 20px;
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
}

.markdown-content ::v-deep h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 20px 0 12px;
}

.markdown-content ::v-deep h4 {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 16px 0 8px;
}

.markdown-content ::v-deep p {
  margin-bottom: 12px;
}

.markdown-content ::v-deep strong {
  color: #303133;
}

.side-info {
  width: 300px;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.info-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #EBEEF5;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.info-label {
  color: #909399;
  font-size: 14px;
}

.info-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.action-card {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border-radius: 12px;
  padding: 24px;
  color: #fff;
  text-align: center;
}

.action-card.ended {
  background: linear-gradient(135deg, #909399 0%, #606266 100%);
}

.action-card.upcoming {
  background: linear-gradient(135deg, #E6A23C 0%, #F56C6C 100%);
}

.action-card.ongoing {
  background: linear-gradient(135deg, #67C23A 0%, #409EFF 100%);
}

.action-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.action-desc {
  font-size: 13px;
  opacity: 0.9;
  margin-bottom: 16px;
}

.action-card .el-button {
  background: #fff;
  color: #409EFF;
  border: none;
}

@media (max-width: 992px) {
  .detail-body {
    flex-direction: column;
  }
  
  .side-info {
    width: 100%;
  }
}
</style>
