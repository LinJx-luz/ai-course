<template>
  <div class="wechat-review-page">
    <div class="page-header">
      <h2>公众号审核</h2>
      <p>审核学生分享的公众号</p>
    </div>

    <div v-if="loading" class="loading-container">
      <el-spinner></el-spinner>
      <span>加载中...</span>
    </div>

    <div v-else-if="accounts.length === 0" class="empty-container">
      <i class="el-icon-document-checked"></i>
      <p>暂无待审核公众号</p>
    </div>

    <div v-else class="accounts-list">
      <div v-for="account in accounts" :key="account.id" class="account-card">
        <div class="account-header">
          <h3>{{ account.name }}</h3>
          <div class="account-meta">
            <span><i class="el-icon-chat-dot-round"></i> {{ account.accountId || '未提供微信号' }}</span>
            <span><i class="el-icon-folder"></i> {{ account.category || '未分类' }}</span>
            <span><i class="el-icon-time"></i> {{ formatDate(account.createTime) }}</span>
            <span v-if="account.userId"><i class="el-icon-user"></i> 用户ID: {{ account.userId }}</span>
          </div>
        </div>
        
        <div class="account-desc">
          {{ account.description || '暂无简介' }}
        </div>

        <div class="account-reason" v-if="account.recommendReason">
          <div class="reason-label">推荐理由：</div>
          <div class="reason-text">{{ account.recommendReason }}</div>
        </div>

        <div class="account-qrcode" v-if="account.qrCodeUrl">
          <img :src="account.qrCodeUrl" alt="二维码">
        </div>

        <div class="account-actions">
          <el-button type="success" @click="approveAccount(account)" :loading="account.approving">
            <i class="el-icon-check"></i> 通过
          </el-button>
          <el-button type="danger" @click="showRejectDialog(account)">
            <i class="el-icon-close"></i> 拒绝
          </el-button>
        </div>
      </div>
    </div>

    <el-dialog title="拒绝原因" :visible.sync="rejectDialogVisible" width="400px">
      <el-input
        type="textarea"
        v-model="rejectReason"
        placeholder="请输入拒绝原因（可选）"
        :rows="3"
      ></el-input>
      <span slot="footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="rejectAccount" :loading="rejecting">确认拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'WechatReview',
  data() {
    return {
      loading: true,
      accounts: [],
      rejectDialogVisible: false,
      rejectReason: '',
      rejecting: false,
      currentAccount: null
    }
  },
  mounted() {
    this.loadPendingAccounts()
  },
  methods: {
    async loadPendingAccounts() {
      this.loading = true
      try {
        const res = await request.get('/wechat/admin/pending')
        if (res.code === 200) {
          this.accounts = res.data.map(a => ({
            ...a,
            approving: false
          }))
        }
      } catch (error) {
        console.error('加载待审核公众号失败', error)
        this.$message.error('加载失败')
      } finally {
        this.loading = false
      }
    },
    async approveAccount(account) {
      account.approving = true
      try {
        const res = await request.post(`/wechat/admin/review/${account.id}?status=1`)
        if (res.code === 200) {
          this.$message.success('审核通过')
          this.accounts = this.accounts.filter(a => a.id !== account.id)
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      } finally {
        account.approving = false
      }
    },
    showRejectDialog(account) {
      this.currentAccount = account
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },
    async rejectAccount() {
      if (!this.currentAccount) return
      
      this.rejecting = true
      try {
        const res = await request.post(`/wechat/admin/review/${this.currentAccount.id}?status=2`)
        if (res.code === 200) {
          this.$message.success('已拒绝')
          this.accounts = this.accounts.filter(a => a.id !== this.currentAccount.id)
          this.rejectDialogVisible = false
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (error) {
        this.$message.error('操作失败')
      } finally {
        this.rejecting = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.wechat-review-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 5px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.loading-container,
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}

.empty-container i {
  font-size: 60px;
  margin-bottom: 20px;
}

.accounts-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.account-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.account-header h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 10px;
}

.account-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
  flex-wrap: wrap;
}

.account-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.account-desc {
  margin: 15px 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
}

.account-reason {
  margin: 15px 0;
}

.reason-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 5px;
}

.reason-text {
  padding: 10px;
  background: #fafafa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.account-qrcode {
  margin: 15px 0;
  text-align: center;
}

.account-qrcode img {
  max-width: 200px;
  border-radius: 4px;
}

.account-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}
</style>
