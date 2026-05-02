<template>
  <div class="admin-dashboard">
    <h2 class="page-title">数据统计</h2>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: #409EFF;">
          <i class="el-icon-user"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #67C23A;">
          <i class="el-icon-document"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalModules || 0 }}</div>
          <div class="stat-label">知识模块</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #E6A23C;">
          <i class="el-icon-folder"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalResources || 0 }}</div>
          <div class="stat-label">教学资源</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #F56C6C;">
          <i class="el-icon-bell"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalAnnouncements || 0 }}</div>
          <div class="stat-label">公告数量</div>
        </div>
      </div>
    </div>

    <div class="welcome-section">
      <el-card>
        <div slot="header">
          <span>欢迎使用AI智能体学习系统管理后台</span>
        </div>
        <div class="welcome-content">
          <p>您可以在这里管理：</p>
          <ul>
            <li>用户账号 - 查看和管理学生账号</li>
            <li>知识图谱 - 编辑课程知识模块内容</li>
            <li>教学资源 - 上传和管理教学资料</li>
            <li>课程公告 - 发布和管理课程通知</li>
          </ul>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      stats: {}
    }
  },
  mounted() {
    this.loadStatistics()
  },
  methods: {
    async loadStatistics() {
      try {
        const res = await api.admin.getStatistics()
        if (res.code === 200) {
          this.stats = res.data
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.admin-dashboard {
  max-width: 1200px;
}

.page-title {
  margin: 0 0 20px;
  font-size: 24px;
  color: #303133;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: white;
  font-size: 28px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.welcome-section {
  margin-top: 20px;
}

.welcome-content {
  line-height: 1.8;
}

.welcome-content ul {
  padding-left: 20px;
  margin-top: 10px;
}

.welcome-content li {
  margin: 8px 0;
  color: #606266;
}
</style>
