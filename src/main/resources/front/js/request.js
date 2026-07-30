(function (win) {
  axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

  // 创建 axios 实例
  const service = axios.create({
    baseURL: '/',
    timeout: 1000000
  })

  // request 拦截器：自动携带 Token
  service.interceptors.request.use(config => {
    // 从 localStorage 获取用户端 Token
    const token = localStorage.getItem('userToken');
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token;
    }

    // get 请求映射 params 参数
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
    return Promise.reject(error)
  })

  // 响应拦截器
  service.interceptors.response.use(res => {
    console.log('---响应拦截器---', res)

    // 未登录或 Token 过期
    if (res.data && res.data.code === 0 && res.data.msg === 'NOTLOGIN') {
      // 清除 Token
      localStorage.removeItem('userToken');
      localStorage.removeItem('userPhone');

      // 如果当前不在登录页，则跳转
      if (window.location.href.indexOf('/front/page/login.html') === -1) {
        window.top.location.href = '/front/page/login.html'
      }
      return Promise.reject(new Error('NOTLOGIN'));
    } else {
      return res.data
    }
  }, error => {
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
    window.vant.Notify({
      message: message,
      type: 'warning',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  })

  win.$axios = service
})(window);