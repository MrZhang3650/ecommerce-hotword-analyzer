import { useAdminStore } from '@/stores/admin'
import { createRouter, createWebHistory } from 'vue-router'

/** 管理员端路由（普通用户禁止访问） */
const ADMIN_ONLY_PATHS = new Set([
  '/index',
  '/welcome',
  '/admin',
  '/data-management',
  '/log-view',
  '/system-monitor',
])

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
    },
    {
      path: '/index',
      name: 'Index',
      redirect: '/welcome',
      component: () => import('../views/Index.vue'),
      children: [
        {
          // 当 /user/:id/profile 匹配成功
          // UserProfile 将被渲染到 User 的 <router-view> 内部
          path: '/welcome',
          name: 'welcome',
          component: () => import('../views/WelcomeVUE.vue'),
        },
        {
          path: '/admin',
          name: 'Admin',
          component: () => import('../views/admin/list.vue'),
        },
        {
          path: '/data-management',
          name: 'DataManagement',
          component: () => import('../views/admin/DataManagement.vue'),
        },
        {
          path: '/log-view',
          name: 'LogView',
          component: () => import('../views/admin/LogView.vue'),
        },
        {
          path: '/system-monitor',
          name: 'SystemMonitor',
          component: () => import('../views/admin/SystemMonitor.vue'),
        },
      ]
    },
    {
      path: '/user',
      name: 'UserShell',
      redirect: '/user/collection',
      component: () => import('../views/UserIndex.vue'),
      children: [
        {
          path: 'collection',
          name: 'UserDataCollection',
          component: () => import('../views/user/DataCollection.vue'),
        },
        {
          path: 'preprocess',
          name: 'UserDataPreprocess',
          component: () => import('../views/user/DataPreprocess.vue'),
        },
        {
          path: 'cluster',
          name: 'UserCluster',
          component: () => import('../views/user/DataCluster.vue'),
        },
        {
          path: 'visualization',
          name: 'UserVisualization',
          component: () => import('../views/user/DataVisualization.vue'),
        },
        {
          path: 'association',
          name: 'UserAssociation',
          component: () => import('../views/user/DataRelation.vue'),
        },
        {
          path: 'account',
          name: 'UserAccount',
          component: () => import('../views/user/UserAccount.vue'),
        },
      ],
    },
  ]
})

function isAdminRole(role: string) {
  return role !== 'user'
}

router.beforeEach(async (to, from) => {
  if (to.path === '/login') {
    return true
  }
  const adminStore = useAdminStore()
  const token = adminStore.getToken
  if (!token) {
    return { path: '/login' }
  }

  const role = adminStore.admin.role
  const adminSide = isAdminRole(role)
  const userSidePath = to.path.startsWith('/user')
  const adminSidePath = ADMIN_ONLY_PATHS.has(to.path)

  if (adminSide) {
    if (userSidePath) {
      return { path: '/welcome' }
    }
    return true
  }

  if (adminSidePath) {
    return { path: '/user/collection' }
  }
  return true
})

export default router
