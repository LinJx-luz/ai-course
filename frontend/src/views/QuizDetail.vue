<template>
  <div class="quiz-detail">
    <div class="back-btn">
      <el-button type="text" @click="$router.back()">
        <i class="el-icon-arrow-left"></i> 返回列表
      </el-button>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
    </div>

    <div v-else class="quiz-content">
      <div class="quiz-header">
        <h2>{{ quiz.title }}</h2>
        <div class="quiz-info">
          <span>共 {{ questions.length }} 题</span>
          <span>总分 {{ quiz.totalScore }} 分</span>
          <span>时长 {{ quiz.duration }} 分钟</span>
        </div>
      </div>

      <div class="questions-container">
        <div
          v-for="(question, index) in questions"
          :key="question.id"
          class="question-item"
        >
          <div class="question-header">
            <span class="question-number">第 {{ index + 1 }} 题</span>
            <span class="question-score">({{ question.score }}分)</span>
          </div>
          <div class="question-text">{{ question.questionText }}</div>
          <div class="options-list">
            <div
              v-for="option in parseOptions(question.options)"
              :key="option.key"
              class="option-item"
              :class="{ selected: answers[question.id] === option.key }"
              @click="selectAnswer(question.id, option.key)"
            >
              <span class="option-key">{{ option.key }}</span>
              <span class="option-value">{{ option.value }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="submit-section">
        <el-button type="primary" size="large" @click="submitQuiz" :loading="submitting">
          提交答卷
        </el-button>
      </div>
    </div>

    <el-dialog
      title="测验结果"
      :visible.sync="resultDialogVisible"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="result-content">
        <div class="score-circle">
          <span class="score">{{ result.score }}</span>
          <span class="total">/{{ result.totalScore }}</span>
        </div>
        <div class="result-info">
          <p>正确: {{ result.correctCount }} 题</p>
          <p>错误: {{ result.totalCount - result.correctCount }} 题</p>
        </div>
      </div>
      <span slot="footer">
        <el-button @click="resultDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="$router.push('/quizzes')">返回列表</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'QuizDetail',
  data() {
    return {
      loading: true,
      submitting: false,
      quiz: null,
      questions: [],
      answers: {},
      resultDialogVisible: false,
      result: {
        score: 0,
        totalScore: 0,
        correctCount: 0,
        totalCount: 0
      }
    }
  },
  mounted() {
    this.loadQuiz()
  },
  methods: {
    async loadQuiz() {
      this.loading = true
      try {
        const quizId = this.$route.params.id
        const [quizRes, questionsRes] = await Promise.all([
          api.quiz.getDetail(quizId),
          api.quiz.getQuestions(quizId)
        ])
        if (quizRes.code === 200) {
          this.quiz = quizRes.data
        }
        if (questionsRes.code === 200) {
          this.questions = questionsRes.data
        }
      } catch (error) {
        this.$message.error('加载测验失败')
      } finally {
        this.loading = false
      }
    },
    parseOptions(optionsStr) {
      if (!optionsStr) return []
      try {
        return JSON.parse(optionsStr)
      } catch {
        return []
      }
    },
    selectAnswer(questionId, key) {
      this.$set(this.answers, questionId, key)
    },
    async submitQuiz() {
      const unanswered = this.questions.filter(q => !this.answers[q.id])
      if (unanswered.length > 0) {
        try {
          await this.$confirm(`还有 ${unanswered.length} 题未作答，确定要提交吗？`, '提示', {
            confirmButtonText: '确定提交',
            cancelButtonText: '继续作答',
            type: 'warning'
          })
        } catch {
          return
        }
      }

      this.submitting = true
      try {
        const res = await api.quiz.submit(this.$route.params.id, this.answers)
        if (res.code === 200) {
          this.result = res.data
          this.resultDialogVisible = true
        }
      } catch (error) {
        this.$message.error('提交失败')
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.quiz-detail {
  height: 100%;
}

.back-btn {
  margin-bottom: 15px;
}

.quiz-content {
  background: white;
  border-radius: 8px;
  padding: 24px;
}

.quiz-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e6e6e6;
}

.quiz-header h2 {
  margin: 0 0 12px;
  font-size: 22px;
  color: #303133;
}

.quiz-info {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
}

.question-item {
  padding: 20px;
  margin-bottom: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.question-number {
  font-weight: bold;
  color: #303133;
}

.question-score {
  color: #909399;
  font-size: 13px;
}

.question-text {
  font-size: 15px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 16px;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: white;
  border: 1px solid #e6e6e6;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #409EFF;
}

.option-item.selected {
  border-color: #409EFF;
  background: #ecf5ff;
}

.option-key {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  border-radius: 50%;
  font-size: 13px;
  font-weight: bold;
}

.option-item.selected .option-key {
  background: #409EFF;
  color: white;
}

.option-value {
  flex: 1;
  font-size: 14px;
  color: #606266;
}

.submit-section {
  text-align: center;
  padding: 20px;
}

.result-content {
  text-align: center;
  padding: 20px;
}

.score-circle {
  width: 120px;
  height: 120px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.score {
  font-size: 36px;
  font-weight: bold;
}

.total {
  font-size: 18px;
}

.result-info p {
  margin: 8px 0;
  font-size: 15px;
  color: #606266;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}
</style>
