// 获取可领取的优惠券列表
function getAvailableCoupons() {
  return $axios({
    url: '/user/coupon/list',
    method: 'get'
  })
}

// 领取优惠券
function receiveCoupon(couponId) {
  return $axios({
    url: `/user/coupon/receive/${couponId}`,
    method: 'post'
  })
}

// 获取我的优惠券列表
function getMyCoupons(type) {
  return $axios({
    url: '/user/coupon/my',
    method: 'get',
    params: type !== undefined ? { type: type } : {}
  })
}

// 订单优惠预计算
function calcDiscount(data) {
  return $axios({
    url: '/user/order/calcDiscount',
    method: 'post',
    data
  })
}
