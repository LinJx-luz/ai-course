<template>
  <div class="progress-page">
    <div class="page-header">
      <h2>学习进度</h2>
    </div>

    <div class="progress-container">
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon" style="background: #409EFF;">
            <i class="el-icon-document"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ progress.totalModules || 0 }}</div>
            <div class="stat-label">总模块数</div>
          </div>
        </div>

        <div class="stat-card">
          <div class="stat-icon" style="background: #67C23A;">
            <i class="el-icon-circle-check"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ progress.completedModules || 0 }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </div>

        <div class="stat-card">
          <div class="stat-icon" style="background: #E6A23C;">
            <i class="el-icon-time"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ progress.totalStudyTime || 0 }}</div>
            <div class="stat-label">学习时长(分钟)</div>
          </div>
        </div>
      </div>

      <div class="progress-section">
        <h3>学习进度</h3>
        <el-progress
          :percentage="progress.progress || 0"
          :stroke-width="20"
          :format="formatProgress"
        />
      </div>

      <div class="modules-section">
        <h3>模块学习状态</h3>
        <div v-if="loading" class="loading-container">
          <el-spinner></el-spinner>
        </div>
        <div v-else class="modules-list">
          <div
            v-for="module in modules"
            :key="module.id"
            class="module-item"
            @click="goToModule(module)"
          >
            <div class="module-status">
              <i :class="getStatusIcon(module.studyStatus)" :style="{ color: getStatusColor(module.studyStatus) }"></i>
            </div>
            <div class="module-info">
              <div class="module-name">{{ module.name }}</div>
              <div class="module-category">{{ module.bigModuleName }}</div>
            </div>
            <el-tag :type="getStatusType(module.studyStatus)" size="small">
              {{ getStatusText(module.studyStatus) }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'Progress',
  data() {
    return {
      loading: true,
      progress: {},
      modules: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const [progressRes, modulesRes] = await Promise.all([
          api.progress.getUserProgress(),
          api.knowledgeGraph.getSmallModules()
        ])
        if (progressRes.code === 200) {
          this.progress = progressRes.data
        }
        if (modulesRes.code === 200) {
          this.modules = modulesRes.data
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        this.loading = false
      }
    },
    goToModule(module) {
      this.$router.push(`/knowledge/${module.id}`)
    },
    formatProgress(percentage) {
      return percentage.toFixed(1) + '%'
    },
    getStatusIcon(status) {
      const icons = ['el-icon-remove', 'el-icon-loading', 'el-icon-circle-check']
      return icons[status] || icons[0]
    },
    getStatusColor(status) {
      const colors = ['#909399', '#409EFF', '#67C23A']
      return colors[status] || colors[0]
    },
    getStatusType(status) {
      const types = ['info', 'warning', 'success']
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = ['未学习', '学习中', '已完成']
      return texts[status] || '未学习'
    }
  }
}
</script>

<style scoped>
.progress-page {
  height: 100%;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.progress-container {
  background: white;
  border-radius: 8px;
  padding: 24px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: white;
  font-size: 24px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.progress-section {
  margin-bottom: 30px;
}

.progress-section h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: #303133;
}

.modules-section h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: #303133;
}

.modules-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.module-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.module-item:hover {
  background: #e9ecef;
}

.module-status {
  font-size: 24px;
}

.module-info {
  flex: 1;
}

.module-name {
  font-size: 15px;
  color: #303133;
  margin-bottom: 4px;
}

.module-category {
  font-size: 13px;
  color: #909399;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}
</style>
