<template>
  <div class="ai-image-page">
    <div class="page-header">
      <h2>🖼️ AI图像生成</h2>
      <p class="subtitle">输入文字描述，AI为你生成精美图片</p>
    </div>

    <div class="main-content">
      <div class="chat-container">
        <div class="chat-messages" ref="messagesContainer">
          <div v-if="!generatedImage" class="welcome-message">
            <h3>欢迎使用AI图像生成</h3>
            <p>输入你想要的图片描述，AI将为你生成独特的图像作品</p>
            <div class="tips">
              <div class="tip-title">💡 提示词技巧：</div>
              <ul>
                <li>描述越具体，生成效果越好</li>
                <li>可以指定风格：写实、动漫、油画、水彩等</li>
                <li>可以指定场景和光线效果</li>
              </ul>
            </div>
            <div class="style-tags">
              <span class="tag" @click="addStyle('写实风格')">写实</span>
              <span class="tag" @click="addStyle('动漫风格')">动漫</span>
              <span class="tag" @click="addStyle('油画风格')">油画</span>
              <span class="tag" @click="addStyle('水彩风格')">水彩</span>
              <span class="tag" @click="addStyle('3D渲染')">3D</span>
              <span class="tag" @click="addStyle('赛博朋克')">赛博朋克</span>
              <span class="tag" @click="addStyle('像素风格')">像素风</span>
              <span class="tag" @click="addStyle('水墨风格')">水墨</span>
            </div>
          </div>

          <div v-if="loading" class="loading-indicator">
            <div class="spinner"></div>
            <span>正在生成图片，请稍候...</span>
          </div>

          <div v-if="generatedImage" class="result-container">
            <div class="image-wrapper">
              <img :src="generatedImage" alt="AI生成的图片" />
            </div>
            <div class="image-actions">
              <el-button type="primary" @click="downloadImage">下载图片</el-button>
              <el-button @click="regenerate">重新生成</el-button>
              <el-button @click="clearImage">清空</el-button>
            </div>
            <div class="prompt-info">
              <strong>提示词：</strong>{{ currentPrompt }}
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputPrompt"
            type="textarea"
            :rows="3"
            placeholder="描述你想要生成的图片，例如：一只可爱的机器猫在草地上玩耍，动漫风格，温暖的光线"
            @keyup.enter.ctrl="generateImage"
          ></el-input>
          <div class="input-actions">
            <span class="tip">按 Ctrl + Enter 生成图片</span>
            <el-button type="primary" :loading="loading" @click="generateImage">
              生成图片
            </el-button>
          </div>
        </div>
      </div>

      <div class="side-panel">
        <div class="panel-section">
          <div class="section-title">
            <i class="el-icon-star-on"></i> 推荐提示词
          </div>
          <div class="prompt-list">
            <div class="prompt-item" @click="usePrompt('画一个科幻风格的AI人工智能机器人，银色金属外壳，蓝色LED眼睛')">
              <i class="el-icon-robot"></i>
              <span>AI机器人</span>
            </div>
            <div class="prompt-item" @click="usePrompt('画一个神经网络结构图，蓝色发光效果，科技感背景')">
              <i class="el-icon-connection"></i>
              <span>神经网络</span>
            </div>
            <div class="prompt-item" @click="usePrompt('画一个未来城市的夜景，赛博朋克风格，霓虹灯光')">
              <i class="el-icon-s-home"></i>
              <span>未来城市</span>
            </div>
            <div class="prompt-item" @click="usePrompt('画一片星空下的薰衣草田，夕阳余晖，梦幻氛围')">
              <i class="el-icon-sunny"></i>
              <span>梦幻风景</span>
            </div>
            <div class="prompt-item" @click="usePrompt('画一只穿着古装的可爱熊猫，水墨画风格')">
              <i class="el-icon-picture-outline"></i>
              <span>水墨熊猫</span>
            </div>
            <div class="prompt-item" @click="usePrompt('画一个AI芯片的特写，电路板纹理，绿色科技感')">
              <i class="el-icon-cpu"></i>
              <span>AI芯片</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { request } from '@/api/request'

export default {
  name: 'AIImage',
  data() {
    return {
      inputPrompt: '',
      currentPrompt: '',
      generatedImage: '',
      loading: false
    }
  },
  methods: {
    addStyle(style) {
      this.inputPrompt = this.inputPrompt ? this.inputPrompt + '，' + style : style
    },
    usePrompt(prompt) {
      this.inputPrompt = prompt
      this.generateImage()
    },
    async generateImage() {
      if (!this.inputPrompt.trim() || this.loading) return

      this.loading = true
      this.currentPrompt = this.inputPrompt
      this.generatedImage = ''

      try {
        const res = await request.post('/chat/send', {
          message: '生成图片：' + this.inputPrompt,
          sessionId: 'image_' + Date.now()
        })

        if (res.code === 200) {
          const response = res.data.response || res.data.message || ''
          const imgMatch = response.match(/!\[.*?\]\((.*?)\)/) || response.match(/(https?:\/\/.*\.(?:png|jpg|jpeg|gif|webp))/i)
          if (imgMatch) {
            this.generatedImage = imgMatch[1] || imgMatch[0]
          } else {
            this.$message.warning('未检测到图片，请尝试更具体的描述')
          }
        }
      } catch (error) {
        console.error('生成图片失败', error)
        this.$message.error('生成图片失败，请稍后重试')
      } finally {
        this.loading = false
        this.$nextTick(() => {
          if (this.$refs.messagesContainer) {
            this.$refs.messagesContainer.scrollTop = this.$refs.messagesContainer.scrollHeight
          }
        })
      }
    },
    regenerate() {
      this.generateImage()
    },
    clearImage() {
      this.generatedImage = ''
      this.currentPrompt = ''
      this.inputPrompt = ''
    },
    downloadImage() {
      if (!this.generatedImage) return
      const link = document.createElement('a')
      link.href = this.generatedImage
      link.download = 'ai_image_' + Date.now() + '.png'
      link.click()
    }
  }
}
</script>

<style scoped>
.ai-image-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 20px;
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

.main-content {
  display: flex;
  gap: 20px;
}

.chat-container {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  height: calc(100vh - 200px);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  text-align: center;
  padding: 40px 20px;
}

.welcome-message h3 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 10px;
}

.welcome-message p {
  color: #909399;
  margin-bottom: 20px;
}

.tips {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 15px 20px;
  text-align: left;
  margin-bottom: 20px;
}

.tip-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.tips ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
}

.tips li {
  margin: 5px 0;
}

.style-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.tag {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 20px;
  cursor: pointer;
  transition: transform 0.3s;
}

.tag:hover {
  transform: scale(1.05);
}

.loading-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  gap: 15px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #409EFF;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.result-container {
  text-align: center;
}

.image-wrapper {
  background: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.image-wrapper img {
  max-width: 100%;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.image-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-bottom: 15px;
}

.prompt-info {
  color: #606266;
  font-size: 14px;
}

.chat-input {
  padding: 15px;
  border-top: 1px solid #ebeef5;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.input-actions .tip {
  font-size: 12px;
  color: #909399;
}

.side-panel {
  width: 280px;
}

.panel-section {
  background: #fff;
  border-radius: 12px;
  padding: 15px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title i {
  color: #f56c6c;
}

.prompt-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.prompt-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.prompt-item:hover {
  background: #e6f7ff;
}

.prompt-item i {
  font-size: 20px;
  color: #409EFF;
}
</style>
