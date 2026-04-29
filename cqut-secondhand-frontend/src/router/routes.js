/**
 * 路由表定义（嵌套布局、meta.requiresAuth、私信子路由等）。
 */
const routes = [
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/views/home/Index.vue'),
        meta: {
          title: '首页',
          requiresAuth: true
        }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/auth/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/auth/Register.vue'),
    meta: {
      title: '注册',
      requiresAuth: false
    }
  },
  // 商品相关路由
  {
    path: '/product',
    name: 'product',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/product/list',
    children: [
      {
        path: 'list',
        name: 'productList',
        component: () => import('@/views/product/List.vue'),
        meta: {
          title: '帖子列表',
          requiresAuth: true
        }
      },
      {
        path: 'detail/:id',
        name: 'productDetail',
        component: () => import('@/views/product/Detail.vue'),
        meta: {
          title: '帖子详情',
          requiresAuth: true
        }
      },
      {
        path: 'publish',
        name: 'productPublish',
        component: () => import('@/views/product/Publish.vue'),
        meta: {
          title: '发帖',
          requiresAuth: true
        }
      },
      {
        path: 'edit/:id',
        name: 'productEdit',
        component: () => import('@/views/product/Publish.vue'),
        meta: {
          title: '编辑帖子',
          requiresAuth: true
        }
      }
    ]
  },
  // 用户中心
  {
    path: '/user',
    name: 'user',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/user/center',
    children: [
      {
        path: 'center',
        name: 'userCenter',
        component: () => import('@/views/user/Center.vue'),
        meta: {
          title: '个人中心',
          requiresAuth: true
        }
      },
      {
        path: 'profile',
        name: 'userProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: {
          title: '个人信息',
          requiresAuth: true
        }
      },
      {
        path: 'collection',
        name: 'userCollection',
        component: () => import('@/views/user/Collection.vue'),
        meta: {
          title: '我的收藏',
          requiresAuth: true
        }
      },
      {
        path: 'posts',
        name: 'userPosts',
        component: () => import('@/views/user/Posts.vue'),
        meta: {
          title: '我发布的帖子',
          requiresAuth: true
        }
      },
      {
        path: 'orders',
        name: 'userOrders',
        component: () => import('@/views/user/Orders.vue'),
        meta: {
          title: '我的订单',
          requiresAuth: true
        }
      },
      {
        path: 'messages',
        name: 'userMessages',
        component: () => import('@/views/user/Messages.vue'),
        meta: {
          title: '留言消息',
          requiresAuth: true
        }
      },
      {
        path: 'chat',
        component: () => import('@/views/chat/ChatLayout.vue'),
        meta: {
          title: '私信',
          requiresAuth: true
        },
        children: [
          {
            path: '',
            name: 'userChatThreads',
            component: () => import('@/views/chat/ChatEmpty.vue')
          },
          {
            path: ':userId',
            name: 'userChatRoom',
            component: () => import('@/views/chat/Room.vue')
          }
        ]
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/components/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: {
      title: '管理员后台',
      requiresAuth: true,
      requiresAdmin: true
    },
    children: [
      {
        path: 'dashboard',
        name: 'adminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理员看板', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'reports',
        name: 'adminReports',
        component: () => import('@/views/admin/Reports.vue'),
        meta: { title: '举报管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'users',
        name: 'adminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'products',
        name: 'adminProducts',
        component: () => import('@/views/admin/Products.vue'),
        meta: { title: '帖子管理', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/order/pay/:id',
    name: 'orderPay',
    component: () => import('@/views/order/Pay.vue'),
    meta: {
      title: '确认购买与支付',
      requiresAuth: true
    }
  },
  // 错误页面
  {
    path: '/403',
    name: '403',
    component: () => import('@/views/error/403.vue'),
    meta: {
      title: '无权限',
      requiresAuth: false
    }
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false
    }
  },
  {
    path: '/:catchAll(.*)',
    redirect: '/404'
  }
]

export default routes
