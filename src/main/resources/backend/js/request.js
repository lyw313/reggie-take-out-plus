(function (win) {
  axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'
  // 创建axios实例
  const service = axios.create({
    baseURL: '/',
    timeout: 1000000
  })

  // request拦截器
  service.interceptors.request.use(config => {
    // 从 localStorage 获取 Token（优先 adminToken，兼容 userToken）
    const token = localStorage.getItem('adminToken') || localStorage.getItem('userToken');
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token;
    }

    // get请求映射params参数
    if (config.method === 'get' && config.params) {
      let url = config.url + '?';
      for (const propName of Object.keys(config.params)) {
        const value = config.params[propName];
        var part = encodeURIComponent(propName) + "=";
        if (value !== null && typeof(value) !== "undefined") {
          if (typeof value === 'object') {
            for (const key of Object.keys(value)) {
              let params = propName + '[' + key + ']';
              var subPart = encodeURIComponent(params) + "=";
              url += subPart + encodeURIComponent(value[key]) + "&";
            }
          } else {
            url += part + encodeURIComponent(value) + "&";
          }
        }
      }
      url = url.slice(0, -1);
      config.params = {};
      config.url = url;
    }
    return config
  }, error => {
    console.log(error)
    Promise.reject(error)
  })

  // 响应拦截器
  service.interceptors.response.use(res => {
    console.log('---响应拦截器---', res)
    const code = res.data.code;
    const msg = res.data.msg;
    console.log('---code---', code)

    if (code === 0 && msg === 'NOTLOGIN') {
      console.log('---检测到未登录，跳转登录页---', code)
      localStorage.removeItem('adminToken')
      localStorage.removeItem('userToken')
      localStorage.removeItem('userInfo')
      window.top.location.href = '/backend/page/login/login.html'
    } else {
      return res.data
    }
  }, error => {
    console.log('err' + error)
    let { message } = error;
    if (message == "Network Error") {
      message = "后端接口连接异常";
    }
    else if (message.includes("timeout")) {
      message = "系统接口请求超时";
    }
    else if (message.includes("Request failed with status code")) {
      message = "系统接口" + message.substr(message.length - 3) + "异常";
    }
    window.ELEMENT.Message({
      message: message,
      type: 'error',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  })

  win.$axios = service
})(window);