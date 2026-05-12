import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    component: () => import('@/components/AppLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      {
        path: 'notes',
        name: 'NoteList',
        component: () => import('@/views/notes/NoteList.vue')
      },
      {
        path: 'notes/new',
        name: 'NoteCreate',
        component: () => import('@/views/notes/NoteEditor.vue')
      },
      {
        path: 'notes/:id',
        name: 'NoteDetail',
        component: () => import('@/views/notes/NoteDetail.vue')
      },
      {
        path: 'notes/:id/edit',
        name: 'NoteEdit',
        component: () => import('@/views/notes/NoteEditor.vue')
      },
      {
        path: 'ai/chat',
        name: 'AiChat',
        component: () => import('@/views/ai/AiChat.vue')
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/categories/CategoryManage.vue')
      },
      {
        path: 'tags',
        name: 'Tags',
        component: () => import('@/views/tags/TagManage.vue')
      },
      {
        path: 'archive',
        name: 'Archive',
        component: () => import('@/views/archive/Archive.vue')
      },
      {
        path: 'learning',
        name: 'Learning',
        component: () => import('@/views/learning/LearningSummary.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('accessToken')

  if (to.meta.guest && token) {
    return next('/dashboard')
  }
  if (!to.meta.guest && !token) {
    return next('/login')
  }
  next()
})

export default router
