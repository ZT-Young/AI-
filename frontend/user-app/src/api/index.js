import request from '@/utils/request'

// 用户相关
export const userApi = {
  login: (data) => request.post('/user/login', data),
  register: (data) => request.post('/user/register', data),
  getUserInfo: () => request.get('/user/info'),
  updateUserInfo: (data) => request.put('/user/info', data),
  logout: () => request.post('/user/logout'),
  changePassword: (data) => request.post('/user/change-password', data)
}

// 商品相关
export const productApi = {
  getList: (params) => request.get('/product/list', { params }),
  getDetail: (id) => request.get(`/product/${id}`)
}

// 购物车相关
export const cartApi = {
  getList: () => request.get('/cart/list'),
  add: (params) => request.post('/cart/add', null, { params }),
  updateQuantity: (id, quantity) => request.put(`/cart/${id}/quantity`, null, { params: { quantity } }),
  delete: (ids) => request.delete('/cart/delete', { data: ids })
}

// 订单相关
export const orderApi = {
  create: (data) => request.post('/order/create', data),
  getDetail: (id) => request.get(`/order/${id}`),
  getList: (params) => request.get('/order/list', { params }),
  cancel: (id, reason) => request.post(`/order/${id}/cancel`, null, { params: { reason } }),
  confirm: (id) => request.post(`/order/${id}/confirm`)
}

// 地址相关
export const addressApi = {
  getList: () => request.get('/address/list'),
  getDetail: (id) => request.get(`/address/${id}`),
  create: (data) => request.post('/address/create', data),
  update: (id, data) => request.put(`/address/${id}`, data),
  delete: (id) => request.delete(`/address/${id}`),
  setDefault: (id) => request.post(`/address/${id}/default`)
}

// 客服相关
export const csApi = {
  createSession: (params) => request.post('/cs/session/create', null, { params }),
  sendMessage: (data) => request.post('/cs/message/send', data),
  getSessionDetail: (id) => request.get(`/cs/session/${id}`),
  getSessions: () => request.get('/cs/sessions'),
  endSession: (id, satisfaction) => request.post(`/cs/session/${id}/end`, null, { params: { satisfaction } })
}

// 优惠券相关
export const couponApi = {
  receive: (id) => request.post(`/coupon/${id}/receive`),
  getList: () => request.get('/coupon/list')
}
