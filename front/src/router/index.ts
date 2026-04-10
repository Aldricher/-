import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import Cookies from 'js-cookie'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import SkyLayout from '@sky/layout/index.vue'

NProgress.configure({ showSpinner: false })

const routes: RouteRecordRaw[] = [
  // Root
  { path: '/', redirect: '/index' },

  // ── hmdp routes ──────────────────────────────────────────
  {
    path: '/login',
    name: 'HmdpLogin',
    component: () => import('@hmdp/views/login/LoginPage.vue')
  },
  {
    path: '/register',
    component: () => import('@hmdp/views/register/RegisterPage.vue')
  },
  {
    path: '/index',
    name: 'HmdpIndex',
    component: () => import('@hmdp/views/index.vue')
  },
  { path: '/shopList', component: () => import('@hmdp/views/shop/ShopList.vue') },
  { path: '/blogDetail/:id?', component: () => import('@hmdp/views/blog/BlogDetail.vue') },
  { path: '/blogEdit', component: () => import('@hmdp/views/blog/BlogEdit.vue') },
  { path: '/InfoHtml', component: () => import('@hmdp/views/info/InfoHtml.vue') },
  { path: '/InfoEdit', component: () => import('@hmdp/views/info/InfoEdit.vue') },
  { path: '/InfoOther/:id?', component: () => import('@hmdp/views/info/InfoOther.vue') },
  { path: '/shopDetail/:id?', component: () => import('@hmdp/views/shop/ShopDetail.vue') },
  { path: '/takeout', component: () => import('@hmdp/views/takeout/TakeoutPage.vue') },
  { path: '/hotel', component: () => import('@hmdp/views/hotel/HotelPage.vue') },
  { path: '/homestay', component: () => import('@hmdp/views/homestay/HomestayPage.vue') },
  { path: '/attraction', component: () => import('@hmdp/views/attraction/AttractionPage.vue') },
  { path: '/movie', component: () => import('@hmdp/views/movie/MoviePage.vue') },
  { path: '/message', component: () => import('@hmdp/views/message/MessageCenter.vue') },
  { path: '/message/chat/:userId', component: () => import('@hmdp/views/message/PrivateChat.vue') },
  { path: '/message/shop/:shopId', component: () => import('@hmdp/views/message/ShopMessage.vue') },

  // ── sky-admin routes (all prefixed with /admin) ───────────
  {
    path: '/admin/login',
    component: () => import('@sky/views/login/index.vue'),
    meta: { title: '商家后台管理', hidden: true, notNeedAuth: true }
  },
  {
    path: '/admin/404',
    component: () => import('@sky/views/404.vue'),
    meta: { title: '404', hidden: true, notNeedAuth: true }
  },
  {
    path: '/admin',
    component: SkyLayout,
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@sky/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'dashboard', affix: true }
      },
      {
        path: 'statistics',
        component: () => import('@sky/views/statistics/index.vue'),
        meta: { title: '数据统计', icon: 'icon-statistics' }
      },
      {
        path: 'order',
        component: () => import('@sky/views/orderDetails/index.vue'),
        meta: { title: '订单管理', icon: 'icon-order' }
      },
      {
        path: 'setmeal',
        component: () => import('@sky/views/setmeal/index.vue'),
        meta: { title: '套餐管理', icon: 'icon-combo' }
      },
      {
        path: 'dish',
        component: () => import('@sky/views/dish/index.vue'),
        meta: { title: '菜品管理', icon: 'icon-dish' }
      },
      {
        path: 'dish/add',
        component: () => import('@sky/views/dish/addDishtype.vue'),
        meta: { title: '添加菜品', hidden: true }
      },
      {
        path: 'category',
        component: () => import('@sky/views/category/index.vue'),
        meta: { title: '分类管理', icon: 'icon-category' }
      },
      {
        path: 'employee',
        component: () => import('@sky/views/employee/index.vue'),
        meta: { title: '员工管理', icon: 'icon-employee' }
      },
      {
        path: 'employee/add',
        component: () => import('@sky/views/employee/addEmployee.vue'),
        meta: { title: '添加员工', hidden: true }
      },
      {
        path: 'setmeal/add',
        component: () => import('@sky/views/setmeal/addSetmeal.vue'),
        meta: { title: '添加套餐', hidden: true }
      },
      {
        path: 'ai',
        component: () => import('@sky/views/ai/index.vue'),
        meta: { title: 'AI 助手', icon: 'icon-user' }
      },
      {
        path: 'message',
        component: () => import('@sky/views/message/index.vue'),
        meta: { title: '消息管理', icon: 'icon-inform' }
      }
    ]
  },

  // Fallback
  { path: '/:pathMatch(.*)*', redirect: '/index' }
]

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
  routes
})

// hmdp routes that require auth
const hmdpAuthRoutes = ['/InfoEdit', '/blogEdit', '/blogDetail', '/InfoOther', '/message']

router.beforeEach((to, _from, next) => {
  NProgress.start()

  if (to.path.startsWith('/admin')) {
    // sky-admin guard: check cookie token
    if (Cookies.get('token') || to.meta.notNeedAuth) {
      next()
    } else {
      next('/admin/login')
    }
    return
  }

  // hmdp guard: check pinia store token
  const needsAuth = hmdpAuthRoutes.some((r) => to.path.startsWith(r))
  if (needsAuth) {
    // lazy import to avoid pinia-not-initialized error
    import('@hmdp/stores/modules/user').then(({ useUserStore }) => {
      const store = useUserStore()
      if (!store.token) {
        next('/login')
      } else {
        next()
      }
    })
    return
  }

  next()
})

router.afterEach((to) => {
  NProgress.done()
  document.title = to.path.startsWith('/admin')
    ? ((to.meta.title as string) || '商家后台管理')
    : '乐享智能生活平台'
})

export default router
