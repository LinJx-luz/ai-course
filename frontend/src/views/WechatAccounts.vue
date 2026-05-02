<template>
  <div class="wechat-page">
    <div class="page-header">
      <h2>AI公众号推荐</h2>
      <p class="subtitle">精选优质AI公众号，助力学习成长</p>
    </div>

    <div class="action-bar">
      <div class="category-tabs">
        <span 
          class="tab-item" 
          :class="{ active: currentCategory === '' }"
          @click="changeCategory('')"
        >
          全部
        </span>
        <span 
          v-for="cat in categories" 
          :key="cat"
          class="tab-item" 
          :class="{ active: currentCategory === cat }"
          @click="changeCategory(cat)"
        >
          {{ cat }}
        </span>
      </div>
      <el-button type="primary" @click="showShareDialog">
        <i class="el-icon-plus"></i> 分享公众号
      </el-button>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <div v-else-if="accounts.length === 0" class="empty-container">
      <i class="el-icon-document"></i>
      <p>暂无公众号推荐</p>
    </div>

    <div v-else class="accounts-grid">
      <div 
        v-for="account in accounts" 
        :key="account.id" 
        class="account-card"
        @click="showDetail(account)"
      >
        <div class="card-header">
          <div class="account-avatar">
            <i class="el-icon-chat-dot-round"></i>
          </div>
          <div class="account-info">
            <h3 class="account-name">
              {{ account.name }}
              <el-tag v-if="account.isOfficial === 1" type="danger" size="mini">官方推荐</el-tag>
              <el-tag v-else type="success" size="mini">用户分享</el-tag>
            </h3>
            <p class="account-id">微信号: {{ account.accountId || '未提供' }}</p>
          </div>
        </div>
        
        <div class="card-body">
          <p class="account-desc">{{ account.description || '暂无简介' }}</p>
          <div class="account-category">
            <el-tag size="small" effect="plain">{{ account.category || '未分类' }}</el-tag>
          </div>
        </div>

        <div class="card-footer">
          <div class="stat-item">
            <i class="el-icon-view"></i>
            <span>{{ account.viewCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <i class="el-icon-star-on"></i>
            <span>{{ account.likeCount || 0 }}</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      :title="detailAccount ? detailAccount.name : ''" 
      :visible.sync="detailVisible" 
      width="500px"
      custom-class="detail-dialog"
    >
      <div v-if="detailAccount" class="detail-content">
        <div class="detail-qrcode" v-if="detailAccount.qrCodeUrl">
          <img :src="detailAccount.qrCodeUrl" alt="二维码">
          <p>扫码关注</p>
        </div>
        <div class="detail-qrcode placeholder" v-else>
          <i class="el-icon-chat-dot-round"></i>
          <p>暂无二维码</p>
        </div>
        
        <div class="detail-info">
          <div class="info-item">
            <span class="label">微信号：</span>
            <span class="value">{{ detailAccount.accountId || '未提供' }}</span>
          </div>
          <div class="info-item">
            <span class="label">分类：</span>
            <span class="value">{{ detailAccount.category || '未分类' }}</span>
          </div>
          <div class="info-item">
            <span class="label">简介：</span>
            <span class="value">{{ detailAccount.description || '暂无简介' }}</span>
          </div>
          <div class="info-item" v-if="detailAccount.recommendReason">
            <span class="label">推荐理由：</span>
            <span class="value">{{ detailAccount.recommendReason }}</span>
          </div>
        </div>

        <div class="detail-actions">
          <el-button type="primary" @click="likeAccount(detailAccount.id)">
            <i class="el-icon-star-on"></i> 点赞 ({{ detailAccount.likeCount || 0 }})
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog 
      title="分享公众号" 
      :visible.sync="shareDialogVisible" 
      width="500px"
    >
      <el-form :model="shareForm" label-width="100px" :rules="shareRules" ref="shareFormRef">
        <el-form-item label="公众号名称" prop="name">
          <el-input v-model="shareForm.name" placeholder="请输入公众号名称"></el-input>
        </el-form-item>
        <el-form-item label="微信号" prop="accountId">
          <el-input v-model="shareForm.accountId" placeholder="请输入微信号"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="shareForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="AI资讯" value="AI资讯"></el-option>
            <el-option label="AI技术" value="AI技术"></el-option>
            <el-option label="AI应用" value="AI应用"></el-option>
            <el-option label="AI教程" value="AI教程"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input 
            type="textarea" 
            v-model="shareForm.description" 
            placeholder="请输入公众号简介"
            :rows="3"
          ></el-input>
        </el-form-item>
        <el-form-item label="推荐理由">
          <el-input 
            type="textarea" 
            v-model="shareForm.recommendReason" 
            placeholder="请输入推荐理由"
            :rows="3"
          ></el-input>
        </el-form-item>
        <el-form-item label="二维码链接">
          <el-input v-model="shareForm.qrCodeUrl" placeholder="请输入二维码图片链接（可选）"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="shareDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShare" :loading="submitting">提交分享</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'WechatAccounts',
  data() {
    return {
      loading: true,
      accounts: [],
      categories: [],
      currentCategory: '',
      detailVisible: false,
      detailAccount: null,
      shareDialogVisible: false,
      submitting: false,
      shareForm: {
        name: '',
        accountId: '',
        category: '',
        description: '',
        recommendReason: '',
        qrCodeUrl: ''
      },
      shareRules: {
        name: [{ required: true, message: '请输入公众号名称', trigger: 'blur' }],
        category: [{ required: true, message: '请选择分类', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadAccounts()
    this.loadCategories()
  },
  methods: {
    async loadAccounts() {
      this.loading = true
      try {
        const url = this.currentCategory 
          ? `/wechat/list?category=${encodeURIComponent(this.currentCategory)}`
          : '/wechat/list'
        const res = await request.get(url)
        if (res.code === 200) {
          this.accounts = res.data
        }
      } catch (error) {
        console.error('加载公众号列表失败', error)
      } finally {
        this.loading = false
      }
    },
    async loadCategories() {
      try {
        const res = await request.get('/wechat/categories')
        if (res.code === 200) {
          this.categories = res.data
        }
      } catch (error) {
        console.error('加载分类失败', error)
      }
    },
    changeCategory(category) {
      this.currentCategory = category
      this.loadAccounts()
    },
    showDetail(account) {
      this.detailAccount = account
      this.detailVisible = true
    },
    async likeAccount(id) {
      try {
        const res = await request.post(`/wechat/${id}/like`)
        if (res.code === 200) {
          this.$message.success('点赞成功')
          if (this.detailAccount) {
            this.detailAccount.likeCount = (this.detailAccount.likeCount || 0) + 1
          }
          const account = this.accounts.find(a => a.id === id)
          if (account) {
            account.likeCount = (account.likeCount || 0) + 1
          }
        }
      } catch (error) {
        this.$message.error('点赞失败')
      }
    },
    showShareDialog() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$message.warning('请先登录')
        this.$router.push('/login?redirect=/wechat')
        return
      }
      this.shareForm = {
        name: '',
        accountId: '',
        category: '',
        description: '',
        recommendReason: '',
        qrCodeUrl: ''
      }
      this.shareDialogVisible = true
    },
    async submitShare() {
      this.$refs.shareFormRef.validate(async (valid) => {
        if (!valid) return
        
        this.submitting = true
        try {
          const res = await request.post('/wechat/share', this.shareForm)
          if (res.code === 200) {
            this.$message.success('分享成功，等待审核')
            this.shareDialogVisible = false
          } else {
            this.$message.error(res.message || '分享失败')
          }
        } catch (error) {
          if (error.response && error.response.status === 401) {
            this.$message.error('请先登录')
            this.$router.push('/login?redirect=/wechat')
          } else {
            this.$message.error('分享失败，请稍后重试')
          }
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style scoped>
.wechat-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.page-header {
  margin-bottom: 20px;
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

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.category-tabs {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.tab-item {
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  background: #f5f7fa;
  transition: all 0.3s;
}

.tab-item:hover {
  background: #e6f7ff;
  color: #409EFF;
}

.tab-item.active {
  background: #409EFF;
  color: #fff;
}

.loading-container,
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: #909399;
}

.loading-container i,
.empty-container i {
  font-size: 48px;
  margin-bottom: 15px;
}

.accounts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.account-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
}

.account-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.account-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #409EFF, #67C23A);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.account-avatar i {
  font-size: 24px;
  color: #fff;
}

.account-info {
  flex: 1;
  min-width: 0;
}

.account-name {
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.account-id {
  font-size: 12px;
  color: #909399;
}

.card-body {
  margin-bottom: 15px;
}

.account-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.account-category {
  margin-top: 10px;
}

.card-footer {
  display: flex;
  gap: 20px;
  padding-top: 15px;
  border-top: 1px solid #EBEEF5;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #909399;
}

.stat-item i {
  font-size: 16px;
}

.detail-content {
  text-align: center;
}

.detail-qrcode {
  margin-bottom: 20px;
}

.detail-qrcode img {
  width: 200px;
  height: 200px;
  border-radius: 8px;
  border: 1px solid #EBEEF5;
}

.detail-qrcode.placeholder {
  width: 200px;
  height: 200px;
  margin: 0 auto 20px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.detail-qrcode.placeholder i {
  font-size: 60px;
  margin-bottom: 10px;
}

.detail-info {
  text-align: left;
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 12px;
  font-size: 14px;
}

.info-item .label {
  color: #909399;
  margin-right: 10px;
}

.info-item .value {
  color: #303133;
}

.detail-actions {
  padding-top: 15px;
  border-top: 1px solid #EBEEF5;
}
</style>
