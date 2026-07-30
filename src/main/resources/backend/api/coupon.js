// 分页查询优惠券列表
function getCouponPageList(params) {
  return $axios({
    url: '/admin/coupon/page',
    method: 'get',
    params
  })
}

// 新增优惠券
function addCoupon(params) {
  return $axios({
    url: '/admin/coupon',
    method: 'post',
    data: { ...params }
  })
}

// 编辑优惠券
function editCoupon(params) {
  return $axios({
    url: '/admin/coupon',
    method: 'put',
    data: { ...params }
  })
}

// 查询优惠券详情
function queryCouponById(id) {
  return $axios({
    url: `/admin/coupon/${id}`,
    method: 'get'
  })
}

// 修改优惠券状态
function updateCouponStatus(id, status) {
  return $axios({
    url: `/admin/coupon/status/${id}?status=${status}`,
    method: 'put'
  })
}

// 删除优惠券
function deleteCoupon(id) {
  return $axios({
    url: `/admin/coupon/${id}`,
    method: 'delete'
  })
}
