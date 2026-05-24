import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '控制台' }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: () => import('../views/user/UserList.vue'),
        meta: { title: '用户列表' }
      },
      {
        path: 'merchant/list',
        name: 'MerchantList',
        component: () => import('../views/merchant/MerchantList.vue'),
        meta: { title: '商家列表' }
      },
      {
        path: 'merchant/audit',
        name: 'MerchantAudit',
        component: () => import('../views/merchant/MerchantAudit.vue'),
        meta: { title: '入驻审核' }
      },
      {
        path: 'product/list',
        name: 'ProductList',
        component: () => import('../views/product/ProductList.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'product/category',
        name: 'Category',
        component: () => import('../views/product/Category.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'order/list',
        name: 'OrderList',
        component: () => import('../views/order/OrderList.vue'),
        meta: { title: '订单列表' }
      },
      {
        path: 'cs/knowledge',
        name: 'Knowledge',
        component: () => import('../views/cs/Knowledge.vue'),
        meta: { title: '知识库' }
      },
      {
        path: 'cs/work-order',
        name: 'WorkOrder',
        component: () => import('../views/cs/WorkOrder.vue'),
        meta: { title: '工单管理' }
      },
      {
        path: 'cs/stats',
        name: 'CsStats',
        component: () => import('../views/cs/CsStats.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'marketing/coupon',
        name: 'Coupon',
        component: () => import('../views/marketing/Coupon.vue'),
        meta: { title: '优惠券' }
      },
      {
        path: 'marketing/activity',
        name: 'Activity',
        component: () => import('../views/marketing/Activity.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'system/config',
        name: 'Config',
        component: () => import('../views/system/Config.vue'),
        meta: { title: '基本配置' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('../views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
