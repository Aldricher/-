import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@hmdp/stores'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/index'
    },
    {
      path: '/login',
      name: 'LoginPage',
      component: () => import('@hmdp/views/login/LoginPage.vue')
    },
    {
      path: '/register',
      name: 'RegisterPage',
      component: () => import('@hmdp/views/register/RegisterPage.vue')
    },
    {
      path: '/index',
      name: 'indexPage',
      component: () => import('@hmdp/views/index.vue')
    },
    {
      path: '/shopList',
      component: () => import('@hmdp/views/shop/ShopList.vue')
    },
    {
      path: '/blogDetail/:id?', // 动态参数 `:id`
      component: () => import('@hmdp/views/blog/BlogDetail.vue')
    },
    {
      path: '/blogEdit',
      component: () => import('@hmdp/views/blog/BlogEdit.vue')
    },
    {
      path: '/InfoHtml',
      component: () => import('@hmdp/views/info/InfoHtml.vue')
    },
    {
      path: '/InfoEdit',
      component: () => import('@hmdp/views/info/InfoEdit.vue')
    },
    {
      path: '/InfoOther/:id?',
      component: () => import('@hmdp/views/info/InfoOther.vue')
    },
    {
      path: '/shopDetail/:id?',
      component: () => import('@hmdp/views/shop/ShopDetail.vue')
    },
    {
      path: '/takeout',
      component: () => import('@hmdp/views/takeout/TakeoutPage.vue')
    },
    { path: '/hotel', component: () => import('@hmdp/views/hotel/HotelPage.vue') },
    {
      path: '/homestay',
      component: () => import('@hmdp/views/homestay/HomestayPage.vue')
    },
    {
      path: '/attraction',
      component: () => import('@hmdp/views/attraction/AttractionPage.vue')
    },
    { path: '/movie', component: () => import('@hmdp/views/movie/MoviePage.vue') }
  ]
})

const authRoutes = ['/InfoEdit', '/blogEdit', '/blogDetail', '/InfoOther']
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  // 检查路由路径是否需要认证（支持动态路由）
  const needsAuth = authRoutes.some((route) => to.path.startsWith(route))
  if (needsAuth && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
