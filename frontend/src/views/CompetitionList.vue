<template>
  <div class="competition-page">
    <div class="page-header">
      <h2>学科竞赛</h2>
      <p class="subtitle">展示各类学科竞赛信息，助力学生提升专业能力</p>
    </div>

    <div class="filter-section">
      <div class="filter-tabs">
        <div 
          class="filter-tab" 
          :class="{ active: currentLevel === '' }"
          @click="currentLevel = ''; loadData()"
        >
          全部
        </div>
        <div 
          class="filter-tab" 
          :class="{ active: currentLevel === 'national' }"
          @click="currentLevel = 'national'; loadData()"
        >
          国家级
        </div>
        <div 
          class="filter-tab" 
          :class="{ active: currentLevel === 'provincial' }"
          @click="currentLevel = 'provincial'; loadData()"
        >
          省级
        </div>
        <div 
          class="filter-tab" 
          :class="{ active: currentLevel === 'school' }"
          @click="currentLevel = 'school'; loadData()"
        >
          校级
        </div>
      </div>
      <div class="status-filter">
        <el-select v-model="currentStatus" placeholder="竞赛状态" clearable @change="loadData">
          <el-option label="全部状态" value="" />
          <el-option label="即将开始" value="upcoming" />
          <el-option label="报名中" value="registering" />
          <el-option label="进行中" value="ongoing" />
          <el-option label="已结束" value="ended" />
        </el-select>
      </div>
    </div>

    <div v-loading="loading" class="competition-list">
      <div v-if="competitions.length === 0" class="empty-state">
        <i class="el-icon-trophy"></i>
        <p>暂无竞赛信息</p>
      </div>
      
      <div 
        v-for="item in competitions" 
        :key="item.id"
        class="competition-card"
        @click="goToDetail(item.id)"
      >
        <div class="card-header">
          <div class="level-badge" :class="item.level">
            {{ getLevelText(item.level) }}
          </div>
          <div class="status-badge" :class="item.status">
            {{ getStatusText(item.status) }}
          </div>
        </div>
        <h3 class="competition-name">{{ item.name }}</h3>
        <p class="competition-desc">{{ item.description }}</p>
        <div class="competition-meta">
          <div class="meta-item">
            <i class="el-icon-office-building"></i>
            <span>{{ item.organizer || '待定' }}</span>
          </div>
          <div class="meta-item">
            <i class="el-icon-time"></i>
            <span>{{ formatDate(item.competitionStart) }}</span>
          </div>
          <div class="meta-item">
            <i class="el-icon-view"></i>
            <span>{{ item.viewCount || 0 }} 次浏览</span>
          </div>
        </div>
        <div class="card-footer">
          <div class="time-info">
            <template v-if="item.status === 'registering'">
              <span class="time-label">报名截止：</span>
              <span class="time-value">{{ formatDate(item.registrationEnd) }}</span>
            </template>
            <template v-else-if="item.status === 'upcoming'">
              <span class="time-label">报名开始：</span>
              <span class="time-value">{{ formatDate(item.registrationStart) }}</span>
            </template>
            <template v-else-if="item.status === 'ongoing'">
              <span class="time-label">比赛进行中</span>
            </template>
            <template v-else>
              <span class="time-label">已结束</span>
            </template>
          </div>
          <el-button type="primary" size="small" plain>
            查看详情 <i class="el-icon-arrow-right"></i>
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="total > pageSize" class="pagination-section">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'CompetitionList',
  data() {
    return {
      loading: false,
      competitions: [],
      currentLevel: '',
      currentStatus: '',
      pageNum: 1,
      pageSize: 12,
      total: 0
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
        if (this.currentLevel) {
          params.level = this.currentLevel
        }
        if (this.currentStatus) {
          params.status = this.currentStatus
        }
        
        const res = await request.get('/competition/page', { params })
        if (res.code === 200) {
          this.competitions = res.data.records
          this.total = res.data.total
        }
      } catch (error) {
        console.error('加载竞赛列表失败', error)
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pageNum = page
      this.loadData()
    },
    goToDetail(id) {
      this.$router.push(`/competition/${id}`)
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
    }
  }
}
</script>

<style scoped>
.competition-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  color: #606266;
  background: #f5f7fa;
}

.filter-tab:hover {
  background: #e6f7ff;
}

.filter-tab.active {
  background: #409EFF;
  color: #fff;
}

.status-filter {
  width: 150px;
}

.competition-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  min-height: 400px;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
  color: #909399;
}

.empty-state i {
  font-size: 64px;
  margin-bottom: 16px;
}

.competition-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
}

.competition-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.level-badge {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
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
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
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

.competition-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  line-height: 1.4;
}

.competition-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.competition-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #EBEEF5;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.meta-item i {
  color: #409EFF;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-info {
  font-size: 13px;
}

.time-label {
  color: #909399;
}

.time-value {
  color: #409EFF;
  font-weight: 500;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
