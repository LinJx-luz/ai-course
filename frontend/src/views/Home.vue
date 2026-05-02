<template>
  <div class="dashboard">
    <div class="main-content">
      <div class="left-section">
        <div class="assessment-card">
          <div class="card-header">
            <i class="el-icon-data-analysis"></i>
            <span>能力评测</span>
            <el-button type="text" @click="$router.push('/assessment')">查看详情</el-button>
          </div>
          <div class="card-body">
            <div v-if="!isLoggedIn" class="login-prompt">
              <i class="el-icon-user"></i>
              <p>登录后查看你的能力评测</p>
              <el-button type="primary" size="small" @click="$router.push('/login')">立即登录</el-button>
            </div>
            <div v-else class="assessment-content">
              <div class="radar-container">
                <div ref="radarChart" class="radar-chart"></div>
              </div>
              <div class="score-overview">
                <div class="score-item">
                  <div class="score-circle" :style="{ background: scoreGradient }">
                    <span class="score-value">{{ averageScore }}</span>
                  </div>
                  <span class="score-label">综合得分</span>
                </div>
                <div class="rank-info">
                  <div class="rank-item">
                    <span class="rank-num">#{{ userRanking?.overallRank || '-' }}</span>
                    <span class="rank-text">全站排名</span>
                  </div>
                  <div class="rank-item">
                    <span class="rank-num">{{ percentile }}%</span>
                    <span class="rank-text">超越用户</span>
                  </div>
                </div>
              </div>
              <div class="category-scores">
                <div 
                  v-for="category in categories" 
                  :key="category.id" 
                  class="category-item"
                  @click="goToTest(category)"
                >
                  <div class="category-name">
                    <i :class="category.icon" :style="{ color: category.color }"></i>
                    {{ category.name }}
                  </div>
                  <el-progress 
                    :percentage="getCategoryPercentage(category)" 
                    :color="category.color"
                    :stroke-width="8"
                  ></el-progress>
                </div>
              </div>
              <div class="test-entry">
                <el-button type="primary" size="small" @click.stop="$router.push('/assessment')">
                  <i class="el-icon-edit"></i> 开始能力测试
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="ranking-card">
          <div class="card-header">
            <i class="el-icon-trophy"></i>
            <span>排行榜</span>
          </div>
          <div class="card-body">
            <div class="ranking-list">
              <div 
                v-for="(item, index) in topRankings" 
                :key="item.id" 
                class="ranking-item"
              >
                <div class="rank-badge" :class="getRankBadgeClass(index)">
                  {{ index < 3 ? ['🥇', '🥈', '🥉'][index] : index + 1 }}
                </div>
                <div class="user-avatar">
                  <el-avatar :size="32" :src="item.avatar">{{ item.userName?.charAt(0) }}</el-avatar>
                </div>
                <div class="user-info">
                  <span class="user-name">{{ item.userName }}</span>
                </div>
                <div class="user-score">{{ item.totalScore }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="section-card ai-section">
          <div class="card-header">
            <i class="el-icon-cpu"></i>
            <span>AI智能体</span>
          </div>
          <div class="card-body ai-tools">
            <div 
              v-for="(item, index) in aiTools" 
              :key="index"
              class="ai-tool-item"
              @click="handleAIToolClick(item)"
            >
              <div class="ai-tool-icon" :style="{ background: item.gradient }">
                <i :class="item.icon"></i>
              </div>
              <div class="ai-tool-info">
                <div class="ai-tool-name">{{ item.name }}</div>
                <div class="ai-tool-desc">{{ item.desc }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="section-card">
          <div class="card-header">
            <i class="el-icon-trophy"></i>
            <span>学科竞赛</span>
            <el-button type="text" @click="$router.push('/competition')">查看全部</el-button>
          </div>
          <div class="card-body competition-body">
            <div 
              v-for="(item, index) in competitions" 
              :key="item.id || index"
              class="competition-item"
              @click="goToCompetition(item.id)"
            >
              <div class="competition-badge" :class="item.level">
                {{ item.level === 'national' ? '国家级' : item.level === 'provincial' ? '省级' : '校级' }}
              </div>
              <div class="competition-info">
                <div class="competition-name">{{ item.name }}</div>
                <div class="competition-time">
                  <i class="el-icon-time"></i>
                  {{ formatDate(item.competitionStart) }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="section-card">
          <div class="card-header">
            <i class="el-icon-data-line"></i>
            <span>学习统计</span>
          </div>
          <div class="card-body stats-body">
            <div class="stat-item">
              <div class="stat-value">{{ stats.knowledgePoints }}</div>
              <div class="stat-label">已学知识点</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.codeRuns }}</div>
              <div class="stat-label">代码运行次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.studyHours }}</div>
              <div class="stat-label">学习时长(h)</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.quizScore }}</div>
              <div class="stat-label">测验平均分</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import api from '@/api'
import request from '@/api/request'

export default {
  name: 'Home',
  data() {
    return {
      isLoggedIn: false,
      radarData: [],
      categories: [],
      userRanking: null,
      topRankings: [],
      averageScore: 0,
      radarChart: null,
      competitions: [],
      aiTools: [
        { name: '在线代码运行', desc: '支持Python/Java在线编程', icon: 'el-icon-edit', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', route: '/code' },
        { name: 'AI课程助教', desc: '智能问答解惑', icon: 'el-icon-service', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', route: '/ai-tutor' },
        { name: 'AI图像生成', desc: '文字描述生成图像', icon: 'el-icon-picture', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', route: '/ai-image' },
        { name: 'AI文档助手', desc: '智能文档分析总结', icon: 'el-icon-document', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', route: '/ai-doc' },
        { name: 'AI翻译助手', desc: '多语言智能翻译', icon: 'el-icon-s-management', gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', route: '/ai-translate' },
        { name: 'AI代码助手', desc: '代码补全与优化', icon: 'el-icon-s-platform', gradient: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)', route: '/ai-code' }
      ],
      stats: {
        knowledgePoints: 0,
        codeRuns: 0,
        studyHours: 0,
        quizScore: 0
      }
    }
  },
  computed: {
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
  mounted() {
    this.checkLogin()
    this.loadStats()
    this.loadCompetitions()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.radarChart) {
      this.radarChart.dispose()
    }
  },
  methods: {
    checkLogin() {
      const token = localStorage.getItem('token')
      this.isLoggedIn = !!token
      this.loadAssessment()
    },
    async loadAssessment() {
      try {
        const res = await api.assessment.getOverview()
        if (res && res.code === 200) {
          this.radarData = res.data?.radarData || []
          this.categories = res.data?.assessment?.categories || []
          this.userRanking = res.data?.ranking?.userRanking
          this.topRankings = res.data?.ranking?.topRankings || []
          this.averageScore = Math.round(res.data?.assessment?.averageScore || 0)
          
          if (this.radarData.length === 0 && this.categories.length === 0) {
            this.showDefaultData()
          }
        } else {
          this.showDefaultData()
        }
      } catch (error) {
        console.log('加载评测数据失败，使用默认数据', error)
        this.showDefaultData()
      }
      
      this.$nextTick(() => {
        this.initRadarChart()
      })
    },
    showDefaultData() {
      this.radarData = []
      this.categories = [
        { id: 1, name: '专业知识能力', icon: 'el-icon-reading', color: '#409EFF' },
        { id: 2, name: '实践应用能力', icon: 'el-icon-s-platform', color: '#67C23A' },
        { id: 3, name: '高阶创新能力', icon: 'el-icon-magic-stick', color: '#E6A23C' },
        { id: 4, name: '综合素养能力', icon: 'el-icon-user', color: '#F56C6C' },
        { id: 5, name: 'AI应用能力', icon: 'el-icon-cpu', color: '#909399' },
        { id: 6, name: 'AI安全与伦理', icon: 'el-icon-warning', color: '#b37feb' }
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
      this.$nextTick(() => {
        if (!this.$refs.radarChart) {
          console.log('radarChart ref not found, retrying...')
          setTimeout(() => this.initRadarChart(), 100)
          return
        }

        if (this.radarChart) {
          this.radarChart.dispose()
        }

        this.radarChart = echarts.init(this.$refs.radarChart)

        let indicator = []
        let values = []

        if (this.radarData && this.radarData.length > 0) {
          indicator = this.radarData.map(item => ({
            name: item.name,
            max: item.max || 100
          }))
          values = this.radarData.map(item => {
            const val = item.value
            if (val === null || val === undefined) return 0
            return typeof val === 'number' ? val : parseFloat(val) || 0
          })
        } else if (this.categories && this.categories.length > 0) {
          indicator = this.categories.map(cat => ({
            name: cat.name,
            max: 100
          }))
          values = this.categories.map(() => 0)
        }

        if (indicator.length === 0) {
          console.log('No radar data to display')
          return
        }

        console.log('Radar chart data:', { indicator, values })

      const option = {
        tooltip: {
          trigger: 'item'
        },
        radar: {
          indicator: indicator,
          radius: '60%',
          axisName: {
            color: '#303133',
            fontSize: 10
          },
          splitArea: {
            areaStyle: {
              color: ['rgba(64, 158, 255, 0.1)', 'rgba(64, 158, 255, 0.05)']
            }
          }
        },
        series: [{
          type: 'radar',
          data: [{
            value: values,
            name: '能力值',
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: {
              width: 2,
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
    getRankBadgeClass(index) {
      if (index === 0) return 'gold'
      if (index === 1) return 'silver'
      if (index === 2) return 'bronze'
      return 'normal'
    },
    goToTest(category) {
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
    },
    handleAIToolClick(item) {
      if (item.route) {
        const authRequiredRoutes = ['/code', '/ai-tutor', '/ai-image', '/ai-doc', '/ai-translate', '/ai-code']
        if (authRequiredRoutes.includes(item.route)) {
          const token = localStorage.getItem('token')
          if (!token) {
            this.$message.warning('请先登录')
            this.$router.push('/login?redirect=' + item.route)
            return
          }
          this.$router.push(item.route)
        } else {
          this.$message.info('功能开发中，敬请期待')
        }
      }
    },
    async loadStats() {
      try {
        const res = await api.progress.getUserProgress()
        if (res && res.code === 200) {
          this.stats = {
            knowledgePoints: res.data?.completedPoints || 0,
            codeRuns: res.data?.codeRuns || 0,
            studyHours: Math.floor((res.data?.totalStudyTime || 0) / 60),
            quizScore: res.data?.avgScore || 0
          }
        } else {
          this.showDefaultStats()
        }
      } catch (error) {
        console.log('加载统计数据失败，使用默认数据')
        this.showDefaultStats()
      }
    },
    showDefaultStats() {
      this.stats = {
        knowledgePoints: 0,
        codeRuns: 0,
        studyHours: 0,
        quizScore: 0
      }
    },
    async loadCompetitions() {
      try {
        const res = await request.get('/competition/list', { params: { pageSize: 4 } })
        if (res.code === 200) {
          this.competitions = res.data.slice(0, 4)
        }
      } catch (error) {
        console.log('加载竞赛数据失败')
      }
    },
    goToCompetition(id) {
      if (id) {
        this.$router.push(`/competition/${id}`)
      } else {
        this.$router.push('/competition')
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '待定'
      const date = new Date(dateStr)
      return `${date.getFullYear()}年${date.getMonth() + 1}月`
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.main-content {
  display: flex;
  gap: 20px;
}

.left-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-section {
  width: 380px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-card,
.assessment-card,
.ranking-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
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

.card-header .el-button {
  margin-left: auto;
}

.card-body {
  padding: 16px;
}

.login-prompt {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.login-prompt i {
  font-size: 48px;
  margin-bottom: 16px;
}

.login-prompt p {
  margin-bottom: 16px;
}

.assessment-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.radar-container {
  display: flex;
  justify-content: center;
}

.radar-chart {
  width: 280px;
  height: 280px;
}

.score-overview {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.score-item {
  text-align: center;
}

.score-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 8px;
}

.score-value {
  font-size: 24px;
  font-weight: bold;
}

.score-label {
  font-size: 12px;
  color: #909399;
}

.rank-info {
  flex: 1;
  display: flex;
  gap: 24px;
}

.rank-item {
  text-align: center;
}

.rank-num {
  display: block;
  font-size: 20px;
  font-weight: 600;
  color: #409EFF;
}

.rank-text {
  font-size: 12px;
  color: #909399;
}

.category-scores {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-name {
  width: 120px;
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 6px;
}

.category-name i {
  font-size: 16px;
}

.category-item .el-progress {
  flex: 1;
}

.category-item {
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: background 0.3s;
}

.category-item:hover {
  background: #f5f7fa;
}

.test-entry {
  text-align: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  margin-top: 12px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.3s;
}

.ranking-item:hover {
  background: #f5f7fa;
}

.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
}

.rank-badge.gold { background: linear-gradient(135deg, #FFD700, #FFA500); }
.rank-badge.silver { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); }
.rank-badge.bronze { background: linear-gradient(135deg, #CD7F32, #8B4513); }
.rank-badge.normal { background: #f4f4f5; color: #909399; font-size: 12px; }

.user-info {
  flex: 1;
}

.user-name {
  font-size: 14px;
  color: #303133;
}

.user-score {
  font-size: 16px;
  font-weight: 600;
  color: #409EFF;
}

.competition-body {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.competition-item {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.competition-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 8px;
}

.competition-badge.national {
  background: #fef0f0;
  color: #f56c6c;
}

.competition-badge.provincial {
  background: #ecf5ff;
  color: #409eff;
}

.competition-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
}

.competition-time {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.ai-tools {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.ai-tool-item {
  padding: 14px;
  border-radius: 10px;
  background: #f5f7fa;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.ai-tool-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.ai-tool-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  margin-bottom: 10px;
}

.ai-tool-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.ai-tool-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stats-body {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  text-align: center;
}

.stat-item {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #409EFF;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
  }
  
  .right-section {
    width: 100%;
  }
  
  .competition-body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .ai-tools {
    grid-template-columns: 1fr;
  }
  
  .score-overview {
    flex-direction: column;
  }
  
  .rank-info {
    width: 100%;
    justify-content: space-around;
  }
}
</style>
