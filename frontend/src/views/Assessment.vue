<template>
  <div class="assessment-page">
    <div class="page-header">
      <h2>能力评测中心</h2>
      <p class="subtitle">全方位评估你的AI学习成果</p>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <template v-else>
      <div class="overview-section">
        <div class="radar-card">
          <div class="card-header">
            <i class="el-icon-data-analysis"></i>
            <span>能力雷达图</span>
          </div>
          <div class="radar-container">
            <div ref="radarChart" class="radar-chart"></div>
          </div>
        </div>

        <div class="summary-card">
          <div class="card-header">
            <i class="el-icon-trophy"></i>
            <span>综合评估</span>
          </div>
          <div class="summary-content">
            <div class="overall-score">
              <div class="score-circle" :style="{ background: scoreGradient }">
                <span class="score-value">{{ averageScore }}</span>
                <span class="score-label">综合得分</span>
              </div>
              <div class="level-badge" :class="levelClass">{{ levelText }}</div>
            </div>

            <div class="rank-info">
              <div class="rank-item">
                <span class="rank-label">全站排名</span>
                <span class="rank-value">#{{ userRanking?.overallRank || '-' }}</span>
              </div>
              <div class="rank-item">
                <span class="rank-label">超越用户</span>
                <span class="rank-value">{{ percentile }}%</span>
              </div>
              <div class="rank-item">
                <span class="rank-label">参与人数</span>
                <span class="rank-value">{{ userRanking?.totalUsers || 0 }}</span>
              </div>
            </div>

            <el-button type="primary" icon="el-icon-refresh" @click="refreshAssessment">
              刷新评测数据
            </el-button>
          </div>
        </div>
      </div>

      <div class="categories-section">
        <div class="section-title">
          <i class="el-icon-menu"></i>
          <span>各项能力详情</span>
        </div>
        <div class="categories-grid">
          <div 
            v-for="category in categories" 
            :key="category.id" 
            class="category-card"
            :style="{ borderColor: category.color }"
          >
            <div class="category-header">
              <div class="category-icon" :style="{ background: category.color }">
                <i :class="category.icon"></i>
              </div>
              <div class="category-info">
                <h3>{{ category.name }}</h3>
                <p>{{ category.description }}</p>
              </div>
            </div>
            <div class="category-score">
              <el-progress 
                :percentage="getCategoryPercentage(category)" 
                :color="category.color"
                :stroke-width="12"
              ></el-progress>
              <div class="score-detail">
                <span class="score">{{ category.score || 0 }}</span>
                <span class="max">/100</span>
              </div>
            </div>
            <div class="category-meta">
              <span class="rank">
                <i class="el-icon-trophy"></i>
                排名: #{{ category.rank || '-' }}
              </span>
              <span class="level" :class="getLevelClass(category.score)">
                {{ getLevelText(category.score) }}
              </span>
            </div>
            <div class="category-actions">
              <el-button 
                type="primary" 
                size="small" 
                @click="startTest(category)"
                :style="{ background: category.color, borderColor: category.color }"
              >
                <i class="el-icon-edit"></i> 开始测试
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="ranking-section">
        <div class="section-title">
          <i class="el-icon-s-data"></i>
          <span>排行榜</span>
        </div>
        <div class="ranking-list">
          <div 
            v-for="(item, index) in topRankings" 
            :key="item.id" 
            class="ranking-item"
            :class="{ highlight: item.userId === currentUserId }"
          >
            <div class="rank-badge" :class="getRankBadgeClass(index)">
              {{ index < 3 ? ['🥇', '🥈', '🥉'][index] : index + 1 }}
            </div>
            <div class="user-avatar">
              <el-avatar :size="40" :src="item.avatar">{{ item.userName?.charAt(0) }}</el-avatar>
            </div>
            <div class="user-info">
              <span class="user-name">{{ item.userName }}</span>
              <span class="user-score">综合得分: {{ item.totalScore }}</span>
            </div>
            <div class="user-rank-score">{{ item.totalScore }}</div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import api from '@/api'

export default {
  name: 'Assessment',
  data() {
    return {
      loading: true,
      radarData: [],
      categories: [],
      userRanking: null,
      topRankings: [],
      averageScore: 0,
      radarChart: null
    }
  },
  computed: {
    currentUserId() {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr).id : null
    },
    levelText() {
      const score = this.averageScore
      if (score >= 90) return '优秀'
      if (score >= 80) return '良好'
      if (score >= 70) return '中等'
      if (score >= 60) return '及格'
      return '待提升'
    },
    levelClass() {
      const score = this.averageScore
      if (score >= 90) return 'excellent'
      if (score >= 80) return 'good'
      if (score >= 70) return 'medium'
      if (score >= 60) return 'pass'
      return 'improve'
    },
    scoreGradient() {
      const score = this.averageScore
      if (score >= 90) return 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      if (score >= 80) return 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
      if (score >= 70) return 'linear-gradient(135deg, #F2994A 0%, #F2C94C 100%)'
      if (score >= 60) return 'linear-gradient(135deg, #eb3349 0%, #f45c43 100%)'
      return 'linear-gradient(135deg, #606c88 0%, #3f4c6b 100%)'
    },
    percentile() {
      if (!this.userRanking || !this.userRanking.totalUsers) return 0
      return Math.max(0, 100 - Math.round((this.userRanking.overallRank / this.userRanking.totalUsers) * 100))
    }
  },
  watch: {
    radarData: {
      handler() {
        this.$nextTick(() => {
          this.initRadarChart()
        })
      },
      deep: true
    },
    categories: {
      handler() {
        this.$nextTick(() => {
          this.initRadarChart()
        })
      },
      deep: true
    }
  },
  mounted() {
    this.loadAssessment()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.radarChart) {
      this.radarChart.dispose()
    }
  },
  methods: {
    async loadAssessment() {
      this.loading = true
      try {
        const res = await api.assessment.getOverview()
        if (res.code === 200) {
          this.radarData = res.data.radarData || []
          this.categories = res.data.assessment?.categories || []
          this.userRanking = res.data.ranking?.userRanking
          this.topRankings = res.data.ranking?.topRankings || []
          this.averageScore = Math.round(res.data.assessment?.averageScore || 0)
          
          if (this.radarData.length === 0 && this.categories.length === 0) {
            this.loadDefaultData()
          }
        } else {
          this.loadDefaultData()
        }
      } catch (error) {
        console.error('加载评测数据失败:', error)
        this.loadDefaultData()
      } finally {
        this.$nextTick(() => {
          this.initRadarChart()
        })
        this.loading = false
      }
    },
    loadDefaultData() {
      this.categories = [
        { id: 1, name: '专业知识能力', description: 'AI基础理论、算法原理', icon: 'el-icon-reading', color: '#409EFF', score: 0 },
        { id: 2, name: '实践应用能力', description: '解决实际问题能力', icon: 'el-icon-s-platform', color: '#67C23A', score: 0 },
        { id: 3, name: '高阶创新能力', description: '创新思维与复杂问题', icon: 'el-icon-magic-stick', color: '#E6A23C', score: 0 },
        { id: 4, name: '综合素养能力', description: '团队协作与沟通表达', icon: 'el-icon-user', color: '#F56C6C', score: 0 },
        { id: 5, name: 'AI应用能力', description: 'AI工具解决实际问题', icon: 'el-icon-cpu', color: '#909399', score: 0 },
        { id: 6, name: 'AI安全与伦理', description: 'AI安全风险与伦理', icon: 'el-icon-warning', color: '#b37feb', score: 0 }
      ]
      this.topRankings = [
        { id: 1, userName: '张三', totalScore: 92 },
        { id: 2, userName: '李四', totalScore: 88 },
        { id: 3, userName: '王五', totalScore: 85 },
        { id: 4, userName: '赵六', totalScore: 82 },
        { id: 5, userName: '钱七', totalScore: 78 }
      ]
    },
    initRadarChart() {
      if (this.radarChart) {
        this.radarChart.dispose()
      }

      if (!this.$refs.radarChart) {
        console.log('radarChart ref not found, retrying...')
        setTimeout(() => this.initRadarChart(), 100)
        return
      }

      this.radarChart = echarts.init(this.$refs.radarChart)

      let indicator = []
      let values = []

      if (this.radarData && this.radarData.length > 0) {
        indicator = this.radarData.map(item => ({
          name: item.name,
          max: item.max || 100
        }))
        values = this.radarData.map(item => item.value || 0)
      } else if (this.categories && this.categories.length > 0) {
        indicator = this.categories.map(cat => ({
          name: cat.name,
          max: 100
        }))
        values = this.categories.map(cat => cat.score || 0)
      }

      if (indicator.length === 0) {
        console.log('No data for radar chart')
        return
      }

      this.$nextTick(() => {
        if (!this.$refs.radarChart || this.$refs.radarChart.clientWidth === 0) {
          console.log('Chart container not ready, retrying...')
          setTimeout(() => this.initRadarChart(), 200)
          return
        }

        const option = {
          tooltip: {
            trigger: 'item'
          },
          radar: {
            indicator: indicator,
            radius: '65%',
            axisName: {
              color: '#303133',
              fontSize: 12,
              fontWeight: 'bold'
            },
            splitArea: {
              areaStyle: {
                color: ['rgba(64, 158, 255, 0.1)', 'rgba(64, 158, 255, 0.05)']
              }
            },
            axisLine: {
              lineStyle: {
                color: 'rgba(64, 158, 255, 0.3)'
              }
            },
            splitLine: {
              lineStyle: {
                color: 'rgba(64, 158, 255, 0.3)'
              }
            }
          },
          series: [{
            type: 'radar',
            data: [{
              value: values,
              name: '能力值',
              symbol: 'circle',
              symbolSize: 8,
              lineStyle: {
                width: 3,
                color: '#409EFF'
              },
              areaStyle: {
                color: 'rgba(64, 158, 255, 0.3)'
              },
              itemStyle: {
                color: '#409EFF'
              }
            }]
          }]
        }

        this.radarChart.setOption(option)
      })
    },
    handleResize() {
      if (this.radarChart) {
        this.radarChart.resize()
      }
    },
    getCategoryPercentage(category) {
      if (!category.score) return 0
      return Math.round(category.score)
    },
    getLevelClass(score) {
      if (!score) return 'improve'
      if (score >= 90) return 'excellent'
      if (score >= 80) return 'good'
      if (score >= 70) return 'medium'
      if (score >= 60) return 'pass'
      return 'improve'
    },
    getLevelText(score) {
      if (!score) return '未评测'
      if (score >= 90) return '优秀'
      if (score >= 80) return '良好'
      if (score >= 70) return '中等'
      if (score >= 60) return '及格'
      return '待提升'
    },
    getRankBadgeClass(index) {
      if (index === 0) return 'gold'
      if (index === 1) return 'silver'
      if (index === 2) return 'bronze'
      return 'normal'
    },
    async refreshAssessment() {
      try {
        await api.assessment.refresh()
        this.$message.success('评测数据已更新')
        this.loadAssessment()
      } catch (error) {
        this.$message.error('更新失败')
      }
    },
    startTest(category) {
      if (category.id === 1) {
        this.$router.push('/ability/1')
      } else {
        this.$router.push({
          path: '/test',
          query: {
            categoryId: category.id,
            categoryName: category.name
          }
        })
      }
    }
  }
}
</script>

<style scoped>
.assessment-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #303133;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  gap: 16px;
  color: #909399;
}

.overview-section {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
}

.radar-card,
.summary-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.radar-card {
  flex: 1;
}

.summary-card {
  width: 380px;
}

.card-header {
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-header i {
  color: #409EFF;
}

.radar-container {
  padding: 20px;
}

.radar-chart {
  width: 100%;
  height: 350px;
}

.summary-content {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.overall-score {
  text-align: center;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 12px;
}

.score-value {
  font-size: 36px;
  font-weight: bold;
}

.score-label {
  font-size: 12px;
  opacity: 0.9;
}

.level-badge {
  display: inline-block;
  padding: 6px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.level-badge.excellent { background: #f0f9eb; color: #67C23A; }
.level-badge.good { background: #ecf5ff; color: #409EFF; }
.level-badge.medium { background: #fdf6ec; color: #E6A23C; }
.level-badge.pass { background: #fef0f0; color: #F56C6C; }
.level-badge.improve { background: #f4f4f5; color: #909399; }

.rank-info {
  display: flex;
  justify-content: space-around;
  width: 100%;
  padding: 16px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.rank-item {
  text-align: center;
}

.rank-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.rank-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.categories-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.section-title i {
  color: #409EFF;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.category-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  border-left: 4px solid;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.category-header {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.category-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.category-info h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  color: #303133;
}

.category-info p {
  margin: 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.category-score {
  margin-bottom: 12px;
}

.score-detail {
  text-align: right;
  margin-top: 8px;
}

.score-detail .score {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.score-detail .max {
  font-size: 14px;
  color: #909399;
}

.category-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.category-meta .rank {
  font-size: 12px;
  color: #909399;
}

.category-meta .rank i {
  color: #E6A23C;
}

.category-meta .level {
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.category-meta .level.excellent { background: #f0f9eb; color: #67C23A; }
.category-meta .level.good { background: #ecf5ff; color: #409EFF; }
.category-meta .level.medium { background: #fdf6ec; color: #E6A23C; }
.category-meta .level.pass { background: #fef0f0; color: #F56C6C; }
.category-meta .level.improve { background: #f4f4f5; color: #909399; }

.category-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  text-align: center;
}

.ranking-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-radius: 8px;
  transition: background 0.3s;
}

.ranking-item:hover {
  background: #f5f7fa;
}

.ranking-item.highlight {
  background: #ecf5ff;
}

.rank-badge {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
}

.rank-badge.gold { background: linear-gradient(135deg, #FFD700, #FFA500); }
.rank-badge.silver { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); }
.rank-badge.bronze { background: linear-gradient(135deg, #CD7F32, #8B4513); }
.rank-badge.normal { background: #f4f4f5; color: #909399; font-size: 14px; }

.user-info {
  flex: 1;
}

.user-name {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.user-score {
  font-size: 12px;
  color: #909399;
}

.user-rank-score {
  font-size: 20px;
  font-weight: 600;
  color: #409EFF;
}

@media (max-width: 1200px) {
  .overview-section {
    flex-direction: column;
  }
  
  .summary-card {
    width: 100%;
  }
  
  .categories-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .categories-grid {
    grid-template-columns: 1fr;
  }
}
</style>
