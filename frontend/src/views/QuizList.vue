<template>
  <div class="quiz-list">
    <div class="page-header">
      <h2>在线测验</h2>
      <p class="subtitle">检验你的学习成果</p>
    </div>

    <div class="quiz-container">
      <div v-if="loading" class="loading-container">
        <el-spinner></el-spinner>
      </div>

      <div v-else-if="quizzes.length === 0" class="empty-container">
        <el-empty description="暂无测验"></el-empty>
      </div>

      <div v-else class="quiz-grid">
        <div
          v-for="item in quizzes"
          :key="item.id"
          class="quiz-item"
          @click="startQuiz(item)"
        >
          <div class="quiz-header">
            <h3 class="quiz-title">{{ item.title }}</h3>
            <el-tag size="small">{{ item.questionCount }}题</el-tag>
          </div>
          <p class="quiz-desc" v-if="item.description">{{ item.description }}</p>
          <div class="quiz-meta">
            <span><i class="el-icon-document"></i> 总分: {{ item.totalScore }}分</span>
            <span><i class="el-icon-time"></i> 时长: {{ item.duration }}分钟</span>
          </div>
          <el-button type="primary" size="small" class="start-btn">
            开始测验
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'QuizList',
  data() {
    return {
      loading: true,
      quizzes: []
    }
  },
  mounted() {
    this.loadQuizzes()
  },
  methods: {
    async loadQuizzes() {
      this.loading = true
      try {
        const res = await api.quiz.getList()
        if (res.code === 200) {
          this.quizzes = res.data
        }
      } catch (error) {
        console.error('加载测验失败:', error)
      } finally {
        this.loading = false
      }
    },
    startQuiz(quiz) {
      this.$router.push(`/quiz/${quiz.id}`)
    }
  }
}
</script>

<style scoped>
.quiz-list {
  height: 100%;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #303133;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.quiz-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 200px);
}

.quiz-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.quiz-item {
  padding: 20px;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.quiz-item:hover {
  border-color: #409EFF;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.quiz-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.quiz-title {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.quiz-desc {
  margin: 0 0 12px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.quiz-meta {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 15px;
}

.quiz-meta i {
  margin-right: 4px;
}

.start-btn {
  width: 100%;
}

.loading-container,
.empty-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}
</style>
