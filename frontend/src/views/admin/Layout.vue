<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-sidebar">
      <div class="sidebar-header">
        <i class="el-icon-setting"></i>
        <span>管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <i class="el-icon-data-analysis"></i>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <i class="el-icon-user"></i>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/knowledge">
          <i class="el-icon-connection"></i>
          <span>知识图谱管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/resources">
          <i class="el-icon-folder"></i>
          <span>资源管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <i class="el-icon-bell"></i>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/tech-review">
          <i class="el-icon-star-on"></i>
          <span>前沿技术审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/wechat-review">
          <i class="el-icon-chat-dot-round"></i>
          <span>公众号审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/resource-review">
          <i class="el-icon-document-checked"></i>
          <span>资源贡献审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/roadmap">
          <i class="el-icon-guide"></i>
          <span>学习路线管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/competition">
          <i class="el-icon-trophy"></i>
          <span>竞赛管理</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button type="text" @click="$router.push('/')">
          <i class="el-icon-back"></i> 返回前台
        </el-button>
      </div>
    </el-aside>

    <el-main class="admin-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script>
export default {
  name: 'AdminLayout',
  computed: {
    activeMenu() {
      return this.$route.path
    }
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-sidebar {
  background: #304156;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: white;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5b;
}

.sidebar-menu {
  flex: 1;
  border: none;
  background: transparent;
}

.sidebar-menu .el-menu-item {
  color: #bfcbd9;
  height: 50px;
  line-height: 50px;
}

.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-menu-item.is-active {
  background: #263445;
  color: #409EFF;
}

.sidebar-menu .el-menu-item i {
  margin-right: 10px;
}

.sidebar-footer {
  padding: 15px;
  border-top: 1px solid #3a4a5b;
}

.sidebar-footer .el-button {
  color: #bfcbd9;
  width: 100%;
  justify-content: flex-start;
}

.admin-main {
  background: #f0f2f5;
  padding: 20px;
}
</style>
