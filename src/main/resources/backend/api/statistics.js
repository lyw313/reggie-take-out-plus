// 统计相关接口
const getTodayStatistics = () => {
  return $axios({
    url: '/admin/statistics/today',
    method: 'get'
  })
}

const getTurnoverTrend = (params) => {
  return $axios({
    url: '/admin/statistics/turnover/trend',
    method: 'get',
    params
  })
}

const getDishTop = (params) => {
  return $axios({
    url: '/admin/statistics/dish/top',
    method: 'get',
    params
  })
}

const getUserTrend = (params) => {
  return $axios({
    url: '/admin/statistics/user/trend',
    method: 'get',
    params
  })
}

