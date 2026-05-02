import Vue from 'vue'
import VueRouter from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import Home from '@/views/Home.vue'
import KnowledgeGraph from '@/views/KnowledgeGraph.vue'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import KnowledgePage from '@/views/KnowledgePage.vue'
import CodeEditor from '@/views/CodeEditor.vue'
import AnnouncementList from '@/views/AnnouncementList.vue'
import AnnouncementDetail from '@/views/AnnouncementDetail.vue'
import ResourceList from '@/views/ResourceList.vue'
import QuizList from '@/views/QuizList.vue'
import QuizDetail from '@/views/QuizDetail.vue'
import Progress from '@/views/Progress.vue'
import Assessment from '@/views/Assessment.vue'
import TestPage from '@/views/TestPage.vue'
import ProfessionalAbility from '@/views/ProfessionalAbility.vue'
import WechatAccounts from '@/views/WechatAccounts.vue'
import TechArticles from '@/views/TechArticles.vue'
import AITutor from '@/views/AITutor.vue'
import AIImage from '@/views/AIImage.vue'
import AIDocument from '@/views/AIDocument.vue'
import AITranslate from '@/views/AITranslate.vue'
import AICode from '@/views/AICode.vue'
import CompetitionList from '@/views/CompetitionList.vue'
import CompetitionDetail from '@/views/CompetitionDetail.vue'
import RoadmapPage from '@/views/RoadmapPage.vue'
import AdminLayout from '@/views/admin/Layout.vue'
import AdminDashboard from '@/views/admin/Dashboard.vue'
import AdminUsers from '@/views/admin/Users.vue'
import AdminKnowledge from '@/views/admin/Knowledge.vue'
import AdminResources from '@/views/admin/Resources.vue'
import AdminAnnouncements from '@/views/admin/Announcements.vue'
import TechReview from '@/views/admin/TechReview.vue'
import WechatReview from '@/views/admin/WechatReview.vue'
import ResourceReview from '@/views/admin/ResourceReview.vue'
import RoadmapAdmin from '@/views/admin/RoadmapAdmin.vue'
import AdminCompetition from '@/views/admin/AdminCompetition.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    component: Login,
    meta: { title: '登录' }
  },
  {
    path: '/register',
    component: Register,
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: '',
        component: Home,
        meta: { title: '首页' }
      },
      {
        path: 'knowledge-graph',
        component: KnowledgeGraph,
        meta: { title: 'AI知识图谱' }
      },
      {
        path: 'knowledge/:id',
        component: KnowledgePage,
        meta: { title: '知识点详情' }
      },
      {
        path: 'code',
        component: CodeEditor,
        meta: { title: '在线代码运行器', requireAuth: true }
      },
      {
        path: 'announcements',
        component: AnnouncementList,
        meta: { title: '课程公告' }
      },
      {
        path: 'announcement/:id',
        component: AnnouncementDetail,
        meta: { title: '公告详情' }
      },
      {
        path: 'resources',
        component: ResourceList,
        meta: { title: '资源中心' }
      },
      {
        path: 'quizzes',
        component: QuizList,
        meta: { title: '在线测验', requireAuth: true }
      },
      {
        path: 'quiz/:id',
        component: QuizDetail,
        meta: { title: '测验详情', requireAuth: true }
      },
      {
        path: 'progress',
        component: Progress,
        meta: { title: '学习进度', requireAuth: true }
      },
      {
        path: 'assessment',
        component: Assessment,
        meta: { title: '能力评测', requireAuth: true }
      },
      {
        path: 'test',
        component: TestPage,
        meta: { title: '能力测试', requireAuth: true }
      },
      {
        path: 'ability/:id',
        component: ProfessionalAbility,
        meta: { title: '能力学习', requireAuth: true }
      },
      {
        path: 'wechat',
        component: WechatAccounts,
        meta: { title: 'AI公众号推荐' }
      },
      { path: 'tech',
        component: TechArticles,
        meta: { title: '前沿技术' }
      },
      {
        path: 'roadmap',
        component: RoadmapPage,
        meta: { title: '学习路线' }
      },
      {
        path: 'ai-tutor',
        component: AITutor,
        meta: { title: 'AI课程助教' }
      },
      {
        path: 'ai-image',
        component: AIImage,
        meta: { title: 'AI图像生成', requireAuth: true }
      },
      {
        path: 'ai-doc',
        component: AIDocument,
        meta: { title: 'AI文档助手', requireAuth: true }
      },
      {
        path: 'ai-translate',
        component: AITranslate,
        meta: { title: 'AI翻译助手', requireAuth: true }
      },
      {
        path: 'ai-code',
        component: AICode,
        meta: { title: 'AI代码助手', requireAuth: true }
      },
      {
        path: 'competition',
        component: CompetitionList,
        meta: { title: '学科竞赛' }
      },
      {
        path: 'competition/:id',
        component: CompetitionDetail,
        meta: { title: '竞赛详情' }
      }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { title: '管理后台', requireAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: AdminDashboard, meta: { title: '数据统计' } },
      { path: 'users', component: AdminUsers, meta: { title: '用户管理' } },
      { path: 'knowledge', component: AdminKnowledge, meta: { title: '知识图谱管理' } },
      { path: 'resources', component: AdminResources, meta: { title: '资源管理' } },
      { path: 'announcements', component: AdminAnnouncements, meta: { title: '公告管理' } },
      { path: 'tech-review', component: TechReview, meta: { title: '前沿技术审核' } },
      { path: 'wechat-review', component: WechatReview, meta: { title: '公众号审核' } },
      { path: 'resource-review', component: ResourceReview, meta: { title: '资源贡献审核' } },
      { path: 'roadmap', component: RoadmapAdmin, meta: { title: '学习路线管理' } },
      { path: 'competition', component: AdminCompetition, meta: { title: '竞赛管理' } }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - AI智能体学习系统` : 'AI智能体学习系统'

  const token = localStorage.getItem('token')
  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null

  if (to.meta.requireAuth && !token) {
    next('/login?redirect=' + encodeURIComponent(to.fullPath))
    return
  }

  if (to.meta.requireAdmin && (!user || user.role !== 1)) {
    next('/')
    return
  }

  next()
})

export default router
