<template>
  <div class="test-page">
    <div class="page-header">
      <h2>{{ categoryName }}能力测试</h2>
      <p class="subtitle">检验你的{{ categoryName }}能力水平</p>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <template v-else>
      <div v-if="!testStarted && !testFinished" class="start-section">
        <div class="info-card">
          <div class="info-header">
            <i class="el-icon-document-checked"></i>
            <span>测试说明</span>
          </div>
          <div class="info-content">
            <div class="info-item">
              <i class="el-icon-check"></i>
              <span>选择题 <strong>{{ choiceCount }}</strong> 道，每题 10 分</span>
            </div>
            <div class="info-item">
              <i class="el-icon-check"></i>
              <span>判断题 <strong>{{ judgeCount }}</strong> 道，每题 5 分</span>
            </div>
            <div class="info-item">
              <i class="el-icon-check"></i>
              <span>简答题 <strong>{{ essayCount }}</strong> 道，共 20 分</span>
            </div>
            <div class="info-item">
              <i class="el-icon-warning"></i>
              <span>请认真作答，测试结果将计入能力评测</span>
            </div>
          </div>
          <div class="info-footer">
            <el-button type="primary" size="large" @click="startTest" :loading="creating">
              <i class="el-icon-video-play"></i> 开始测试
            </el-button>
          </div>
        </div>

        <div class="history-section" v-if="historyPapers.length > 0">
          <div class="section-title">
            <i class="el-icon-time"></i>
            历史测试记录
          </div>
          <div class="history-list">
            <div v-for="paper in historyPapers" :key="paper.id" class="history-item">
              <div class="history-info">
                <span class="history-time">{{ formatDate(paper.createTime) }}</span>
                <span class="history-status" :class="getStatusClass(paper.status)">
                  {{ getStatusText(paper.status) }}
                </span>
              </div>
              <div class="history-score">
                <span class="score-value">{{ paper.earnedScore }}</span>
                <span class="score-total">/{{ paper.totalScore }}</span>
              </div>
              <el-button type="text" size="small" @click="viewPaper(paper.id)">
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="testStarted && !testFinished" class="test-section">
        <div class="test-header">
          <div class="progress-info">
            <span>答题进度：{{ answeredCount }}/{{ totalCount }}</span>
            <el-progress :percentage="progressPercent" :stroke-width="10"></el-progress>
          </div>
          <div class="timer">
            <i class="el-icon-time"></i>
            <span>{{ formatTime(elapsedTime) }}</span>
          </div>
        </div>

        <div class="questions-container">
          <div class="question-nav">
            <div class="nav-title">题目导航</div>
            <div class="nav-grid">
              <div 
                v-for="(q, index) in questions" 
                :key="q.answerId"
                class="nav-item"
                :class="{ 
                  active: currentIndex === index,
                  answered: answers[q.questionId] 
                }"
                @click="currentIndex = index"
              >
                {{ index + 1 }}
              </div>
            </div>
          </div>

          <div class="question-content">
            <div class="question-header">
              <el-tag :type="getQuestionTypeTag(currentQuestion.questionType)">
                {{ getQuestionTypeText(currentQuestion.questionType) }}
              </el-tag>
              <span class="question-score">（{{ currentQuestion.score }}分）</span>
              <span class="question-index">第 {{ currentIndex + 1 }}/{{ questions.length }} 题</span>
            </div>

            <div class="question-text">
              {{ currentQuestion.content }}
            </div>

            <div v-if="currentQuestion.questionType === 'choice'" class="options-list">
              <div 
                v-for="(option, optIndex) in parseOptions(currentQuestion.options)" 
                :key="optIndex"
                class="option-item"
                :class="{ selected: answers[currentQuestion.questionId] === option.charAt(0) }"
                @click="selectAnswer(currentQuestion.questionId, option.charAt(0))"
              >
                <span class="option-letter">{{ option.charAt(0) }}</span>
                <span class="option-text">{{ option.substring(3) }}</span>
              </div>
            </div>

            <div v-if="currentQuestion.questionType === 'judge'" class="judge-options">
              <div 
                class="judge-item"
                :class="{ selected: answers[currentQuestion.questionId] === '正确' }"
                @click="selectAnswer(currentQuestion.questionId, '正确')"
              >
                <i class="el-icon-check"></i>
                <span>正确</span>
              </div>
              <div 
                class="judge-item"
                :class="{ selected: answers[currentQuestion.questionId] === '错误' }"
                @click="selectAnswer(currentQuestion.questionId, '错误')"
              >
                <i class="el-icon-close"></i>
                <span>错误</span>
              </div>
            </div>

            <div v-if="currentQuestion.questionType === 'essay'" class="essay-input">
              <el-input
                type="textarea"
                v-model="answers[currentQuestion.questionId]"
                :rows="8"
                placeholder="请在此输入你的答案..."
              ></el-input>
              <div class="word-count">
                已输入 {{ (answers[currentQuestion.questionId] || '').length }} 字
              </div>
            </div>

            <div class="question-actions">
              <el-button 
                :disabled="currentIndex === 0" 
                @click="currentIndex--"
              >
                <i class="el-icon-arrow-left"></i> 上一题
              </el-button>
              <el-button 
                v-if="currentIndex < questions.length - 1"
                type="primary" 
                @click="currentIndex++"
              >
                下一题 <i class="el-icon-arrow-right"></i>
              </el-button>
              <el-button 
                v-else
                type="success" 
                @click="showSubmitDialog"
              >
                <i class="el-icon-check"></i> 提交试卷
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="testFinished" class="result-section">
        <div class="result-card">
          <div class="result-header">
            <div class="result-icon" :class="scoreLevel">
              <i :class="scoreIcon"></i>
            </div>
            <div class="result-title">{{ scoreTitle }}</div>
            <div class="result-score">
              <span class="score-num">{{ paperResult.earnedScore }}</span>
              <span class="score-unit">分</span>
            </div>
          </div>

          <div class="result-stats">
            <div class="stat-item">
              <div class="stat-label">选择题</div>
              <div class="stat-value">
                {{ paperResult.choiceCorrect }}/{{ paperResult.choiceTotal }}
                <span class="stat-rate">({{ paperResult.choiceRate }}%)</span>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-label">判断题</div>
              <div class="stat-value">
                {{ paperResult.judgeCorrect }}/{{ paperResult.judgeTotal }}
                <span class="stat-rate">({{ paperResult.judgeRate }}%)</span>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-label">用时</div>
              <div class="stat-value">{{ formatTime(paperResult.duration) }}</div>
            </div>
          </div>

          <div class="result-actions">
            <el-button type="primary" @click="viewPaperDetail">
              <i class="el-icon-view"></i> 查看答案解析
            </el-button>
            <el-button @click="restartTest">
              <i class="el-icon-refresh"></i> 重新测试
            </el-button>
            <el-button @click="$router.push('/assessment')">
              <i class="el-icon-data-analysis"></i> 返回评测中心
            </el-button>
          </div>
        </div>
      </div>
    </template>

    <el-dialog
      title="确认提交"
      :visible.sync="submitDialogVisible"
      width="400px"
    >
      <div class="submit-dialog">
        <p>你已完成 <strong>{{ answeredCount }}</strong>/{{ totalCount }} 道题目</p>
        <p v-if="answeredCount < totalCount" class="warning">
          还有 <strong>{{ totalCount - answeredCount }}</strong> 道题目未作答
        </p>
        <p>确定要提交试卷吗？</p>
      </div>
      <span slot="footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPaper" :loading="submitting">确认提交</el-button>
      </span>
    </el-dialog>

    <el-dialog
      title="答案解析"
      :visible.sync="detailDialogVisible"
      width="800px"
      custom-class="detail-dialog"
    >
      <div v-if="paperDetail" class="detail-content">
        <div 
          v-for="(q, index) in paperDetail.questions" 
          :key="index"
          class="detail-item"
        >
          <div class="detail-header">
            <el-tag :type="getQuestionTypeTag(q.questionType)">
              {{ getQuestionTypeText(q.questionType) }}
            </el-tag>
            <span class="detail-score">得分：{{ q.earnedScore }}/{{ q.score }}</span>
            <el-tag v-if="q.isCorrect === 1" type="success" size="small">正确</el-tag>
            <el-tag v-else-if="q.isCorrect === 0" type="danger" size="small">错误</el-tag>
          </div>
          <div class="detail-question">{{ q.content }}</div>
          <div v-if="q.questionType === 'choice'" class="detail-options">
            <div v-for="(opt, i) in parseOptions(q.options)" :key="i" class="detail-option">
              {{ opt }}
            </div>
          </div>
          <div class="detail-answer">
            <span class="label">正确答案：</span>
            <span class="value">{{ q.answer }}</span>
          </div>
          <div class="detail-user-answer">
            <span class="label">你的答案：</span>
            <span class="value" :class="{ wrong: q.isCorrect === 0 }">
              {{ q.userAnswer || '未作答' }}
            </span>
          </div>
          <div v-if="q.analysis" class="detail-analysis">
            <span class="label">解析：</span>
            <span class="value">{{ q.analysis }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'TestPage',
  data() {
    return {
      categoryId: null,
      categoryName: '',
      loading: true,
      creating: false,
      submitting: false,
      testStarted: false,
      testFinished: false,
      submitDialogVisible: false,
      detailDialogVisible: false,
      
      choiceCount: 10,
      judgeCount: 10,
      essayCount: 1,
      
      paperId: null,
      questions: [],
      answers: {},
      currentIndex: 0,
      elapsedTime: 0,
      timer: null,
      
      paperResult: {},
      paperDetail: null,
      historyPapers: []
    }
  },
  computed: {
    totalCount() {
      return this.questions.length
    },
    answeredCount() {
      return Object.values(this.answers).filter(a => a && a.trim()).length
    },
    progressPercent() {
      return this.totalCount > 0 ? Math.round(this.answeredCount / this.totalCount * 100) : 0
    },
    currentQuestion() {
      return this.questions[this.currentIndex] || {}
    },
    scoreLevel() {
      const rate = this.paperResult.scoreRate || 0
      if (rate >= 90) return 'excellent'
      if (rate >= 80) return 'good'
      if (rate >= 60) return 'pass'
      return 'fail'
    },
    scoreTitle() {
      const rate = this.paperResult.scoreRate || 0
      if (rate >= 90) return '太棒了！'
      if (rate >= 80) return '表现不错！'
      if (rate >= 60) return '继续加油！'
      return '需要努力！'
    },
    scoreIcon() {
      const rate = this.paperResult.scoreRate || 0
      if (rate >= 90) return 'el-icon-trophy'
      if (rate >= 80) return 'el-icon-medal'
      if (rate >= 60) return 'el-icon-star-on'
      return 'el-icon-warning'
    }
  },
  created() {
    this.categoryId = this.$route.query.categoryId
    this.categoryName = this.$route.query.categoryName || '能力'
    this.loadData()
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    async loadData() {
      try {
        const [countRes, papersRes] = await Promise.all([
          request.get(`/test/questions/count?categoryId=${this.categoryId}`),
          request.get('/test/papers')
        ])
        
        if (countRes.code === 200) {
          const counts = countRes.data
          this.choiceCount = Math.min(10, counts.choice)
          this.judgeCount = Math.min(10, counts.judge)
          this.essayCount = Math.min(1, counts.essay)
        }
        
        if (papersRes.code === 200) {
          this.historyPapers = papersRes.data.filter(p => p.categoryId == this.categoryId)
        }
      } catch (error) {
        console.error('加载数据失败', error)
      } finally {
        this.loading = false
      }
    },
    
    async startTest() {
      this.creating = true
      try {
        const res = await request.post(`/test/paper/create?categoryId=${this.categoryId}&choiceCount=${this.choiceCount}&judgeCount=${this.judgeCount}&essayCount=${this.essayCount}`)
        
        if (res.code === 200) {
          this.paperId = res.data.paperId
          await this.loadPaper()
          this.testStarted = true
          this.startTimer()
        } else {
          this.$message.error(res.message)
        }
      } catch (error) {
        this.$message.error('创建试卷失败')
      } finally {
        this.creating = false
      }
    },
    
    async loadPaper() {
      try {
        const res = await request.get(`/test/paper/${this.paperId}`)
        if (res.code === 200) {
          const paper = res.data
          this.questions = paper.questions || []
        }
      } catch (error) {
        this.$message.error('加载试卷失败')
      }
    },
    
    startTimer() {
      this.timer = setInterval(() => {
        this.elapsedTime++
      }, 1000)
    },
    
    selectAnswer(questionId, answer) {
      this.$set(this.answers, questionId, answer)
    },
    
    parseOptions(options) {
      if (!options) return []
      try {
        const parsed = JSON.parse(options)
        return parsed
      } catch {
        return options.split('\n').filter(o => o.trim())
      }
    },
    
    getQuestionTypeTag(type) {
      const map = {
        choice: 'primary',
        judge: 'success',
        essay: 'warning'
      }
      return map[type] || 'info'
    },
    
    getQuestionTypeText(type) {
      const map = {
        choice: '选择题',
        judge: '判断题',
        essay: '简答题'
      }
      return map[type] || '未知'
    },
    
    formatTime(seconds) {
      const mins = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    
    getStatusClass(status) {
      const map = {
        0: 'pending',
        1: 'processing',
        2: 'finished'
      }
      return map[status] || ''
    },
    
    getStatusText(status) {
      const map = {
        0: '进行中',
        1: '批改中',
        2: '已完成'
      }
      return map[status] || '未知'
    },
    
    showSubmitDialog() {
      this.submitDialogVisible = true
    },
    
    async submitPaper() {
      this.submitting = true
      try {
        const res = await request.post(`/test/paper/${this.paperId}/submit`, this.answers)
        
        if (res.code === 200) {
          clearInterval(this.timer)
          await this.loadResult()
          this.testStarted = false
          this.testFinished = true
          this.submitDialogVisible = false
        } else {
          this.$message.error(res.message)
        }
      } catch (error) {
        this.$message.error('提交失败')
      } finally {
        this.submitting = false
      }
    },
    
    async loadResult() {
      try {
        const res = await request.get(`/test/paper/${this.paperId}/statistics`)
        if (res.code === 200) {
          this.paperResult = res.data
        }
      } catch (error) {
        console.error('加载结果失败', error)
      }
    },
    
    async viewPaperDetail() {
      try {
        const res = await request.get(`/test/paper/${this.paperId}`)
        if (res.code === 200) {
          this.paperDetail = res.data
          this.detailDialogVisible = true
        }
      } catch (error) {
        this.$message.error('加载详情失败')
      }
    },
    
    async viewPaper(paperId) {
      try {
        const res = await request.get(`/test/paper/${paperId}`)
        if (res.code === 200) {
          this.paperDetail = res.data
          this.detailDialogVisible = true
        }
      } catch (error) {
        this.$message.error('加载详情失败')
      }
    },
    
    restartTest() {
      this.testFinished = false
      this.testStarted = false
      this.questions = []
      this.answers = {}
      this.currentIndex = 0
      this.elapsedTime = 0
      this.paperResult = {}
      this.loadData()
    }
  }
}
</script>

<style scoped>
.test-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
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

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
  color: #909399;
}

.start-section {
  max-width: 600px;
  margin: 0 auto;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.info-header {
  background: linear-gradient(135deg, #409EFF, #67C23A);
  color: #fff;
  padding: 20px;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.info-content {
  padding: 20px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #EBEEF5;
  color: #606266;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item i {
  color: #67C23A;
  font-size: 18px;
}

.info-item i.el-icon-warning {
  color: #E6A23C;
}

.info-footer {
  padding: 20px;
  text-align: center;
  background: #f5f7fa;
}

.history-section {
  margin-top: 30px;
}

.section-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.history-list {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  border-bottom: 1px solid #EBEEF5;
}

.history-item:last-child {
  border-bottom: none;
}

.history-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.history-time {
  font-size: 13px;
  color: #909399;
}

.history-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.history-status.finished {
  background: #f0f9eb;
  color: #67C23A;
}

.history-status.processing {
  background: #fdf6ec;
  color: #E6A23C;
}

.history-status.pending {
  background: #f4f4f5;
  color: #909399;
}

.history-score {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
}

.score-total {
  font-size: 14px;
  color: #909399;
  font-weight: normal;
}

.test-section {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.test-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #EBEEF5;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.progress-info .el-progress {
  width: 200px;
}

.timer {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.questions-container {
  display: flex;
  min-height: 500px;
}

.question-nav {
  width: 200px;
  border-right: 1px solid #EBEEF5;
  padding: 20px;
  background: #fafafa;
}

.nav-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 15px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
}

.nav-item {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s;
}

.nav-item:hover {
  border-color: #409EFF;
  color: #409EFF;
}

.nav-item.active {
  background: #409EFF;
  border-color: #409EFF;
  color: #fff;
}

.nav-item.answered {
  background: #67C23A;
  border-color: #67C23A;
  color: #fff;
}

.question-content {
  flex: 1;
  padding: 30px;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.question-score {
  color: #909399;
  font-size: 14px;
}

.question-index {
  margin-left: auto;
  color: #909399;
  font-size: 14px;
}

.question-text {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
  margin-bottom: 25px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  border: 2px solid #EBEEF5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #409EFF;
  background: #ecf5ff;
}

.option-item.selected {
  border-color: #409EFF;
  background: #ecf5ff;
}

.option-letter {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #409EFF;
  border-radius: 50%;
  color: #409EFF;
  font-weight: bold;
}

.option-item.selected .option-letter {
  background: #409EFF;
  color: #fff;
}

.option-text {
  flex: 1;
  color: #606266;
}

.judge-options {
  display: flex;
  gap: 20px;
}

.judge-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 30px;
  border: 2px solid #EBEEF5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.judge-item:hover {
  border-color: #409EFF;
}

.judge-item.selected {
  border-color: #409EFF;
  background: #ecf5ff;
}

.judge-item i {
  font-size: 32px;
  color: #909399;
}

.judge-item.selected i {
  color: #409EFF;
}

.judge-item span {
  font-size: 16px;
  color: #606266;
}

.essay-input {
  margin-bottom: 20px;
}

.word-count {
  text-align: right;
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.question-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

.result-section {
  display: flex;
  justify-content: center;
  padding: 50px 0;
}

.result-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 40px;
  text-align: center;
  max-width: 500px;
  width: 100%;
}

.result-header {
  margin-bottom: 30px;
}

.result-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.result-icon.excellent {
  background: linear-gradient(135deg, #FFD700, #FFA500);
}

.result-icon.good {
  background: linear-gradient(135deg, #67C23A, #85CE61);
}

.result-icon.pass {
  background: linear-gradient(135deg, #409EFF, #66B1FF);
}

.result-icon.fail {
  background: linear-gradient(135deg, #F56C6C, #F78989);
}

.result-icon i {
  font-size: 40px;
  color: #fff;
}

.result-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 10px;
}

.result-score {
  font-size: 48px;
  font-weight: bold;
  color: #409EFF;
}

.score-unit {
  font-size: 20px;
  color: #909399;
  font-weight: normal;
}

.result-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
  border-top: 1px solid #EBEEF5;
  border-bottom: 1px solid #EBEEF5;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.stat-rate {
  font-size: 14px;
  color: #909399;
  font-weight: normal;
}

.result-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.submit-dialog {
  text-align: center;
  padding: 20px 0;
}

.submit-dialog .warning {
  color: #E6A23C;
}

.detail-dialog .detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-item {
  padding: 20px;
  border-bottom: 1px solid #EBEEF5;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.detail-score {
  color: #909399;
  font-size: 14px;
}

.detail-question {
  font-size: 16px;
  line-height: 1.6;
  color: #303133;
  margin-bottom: 15px;
}

.detail-options {
  margin-bottom: 15px;
  padding-left: 20px;
}

.detail-option {
  padding: 5px 0;
  color: #606266;
}

.detail-answer,
.detail-user-answer,
.detail-analysis {
  margin-bottom: 10px;
  font-size: 14px;
}

.detail-answer .label,
.detail-user-answer .label,
.detail-analysis .label {
  color: #909399;
}

.detail-answer .value {
  color: #67C23A;
  font-weight: bold;
}

.detail-user-answer .value {
  color: #409EFF;
}

.detail-user-answer .value.wrong {
  color: #F56C6C;
}

.detail-analysis .value {
  color: #606266;
}
</style>
