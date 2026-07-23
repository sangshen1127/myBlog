import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/post/:id', name: 'PostDetail', component: () => import('../views/PostDetail.vue') },
  { path: '/tags', name: 'EasterEgg', component: () => import('../views/EasterEgg.vue') },
  { path: '/gallery', name: 'Gallery', component: () => import('../views/Gallery.vue') },
  { path: '/anime', name: 'Anime', component: () => import('../views/Anime.vue') },
  { path: '/friends', name: 'Friends', component: () => import('../views/Friends.vue') },
  { path: '/about', name: 'About', component: () => import('../views/About.vue') },
  { path: '/search', name: 'Search', component: () => import('../views/Search.vue') },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessageBoard.vue') },
  { path: '/admin/login', name: 'Login', component: () => import('../views/admin/Login.vue') },
  {
    path: '/admin',
    component: () => import('../components/layout/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'articles', name: 'ArticleList', component: () => import('../views/admin/ArticleList.vue') },
      { path: 'articles/new', name: 'ArticleNew', component: () => import('../views/admin/ArticleEditor.vue') },
      { path: 'articles/:id/edit', name: 'ArticleEdit', component: () => import('../views/admin/ArticleEditor.vue') },

      { path: 'gallery', name: 'GalleryManage', component: () => import('../views/admin/GalleryManage.vue') },
      { path: 'anime', name: 'AnimeManage', component: () => import('../views/admin/AnimeManage.vue') },
      { path: 'friends', name: 'FriendManage', component: () => import('../views/admin/FriendManage.vue') },
      { path: 'messages', name: 'MessageManage', component: () => import('../views/admin/MessageManage.vue') },
      { path: 'settings', name: 'SiteSettings', component: () => import('../views/admin/SiteSettings.vue') },
    ]
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// 路由守卫 - 管理页面需要登录
router.beforeEach((to, _from, next) => {
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      next('/admin/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
