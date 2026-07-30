package com.itheima.reggie.filter;

import com.alibaba.fastjson.JSON;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.utils.TokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.AntPathMatcher;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 基于 Redis Token 的登录状态检查过滤器
 */
@Slf4j
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
public class LoginCheckFilter implements Filter {

    // 路径匹配器，支持通配符
    public static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Autowired
    private TokenUtil tokenUtil;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 1、获取本次请求的 URI
        String requestURI = request.getRequestURI();
        log.info("拦截到请求：{}", requestURI);

        // 定义不需要处理的请求路径
        String[] urls = new String[]{
                "/employee/login",
                "/employee/logout",
                "/backend/**",
                "/front/**",
                "/common/**",
                "/user/sendMsg",
                "/user/login",
                "/user/loginout",
                "/.well-known/**",
                "/login.html",
                "/favicon.ico",
                "/user/comment/dish/**",
                // ========== 加上这些 ==========
                "/front/page/login/**",    // 用户端登录页
                "/error",
                // 错误页（防止Whitelabel Error Page也被拦截）
                "/ws/chat"              // WebSocket
                         // 客服API
        };

        // 2、判断本次请求是否需要处理
        boolean check = check(urls, requestURI);



        // 3、如果不需要处理，则直接放行
        if (check) {
            log.info("本次请求 {} 不需要处理", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // ========== 在这里加上 ==========
        if (requestURI.contains("/ws/chat")) {
            filterChain.doFilter(request, response);
            return;
        }


        // 4. 获取 Token（从 Header 中）
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 5. 判断员工端登录状态（从 Redis）
        if (token != null && tokenUtil.validateToken(token, true)) {
            Long empId = tokenUtil.getEmployeeId(token);
            log.info("员工已登录，id：{}", empId);

            BaseContext.setCurrentId(empId);
            tokenUtil.refreshToken(token, true);

            try {
                filterChain.doFilter(request, response);
            } finally {
                BaseContext.removeCurrentId();
            }
            return;
        }

        // 6. 判断用户端登录状态（从 Redis）
        if (token != null && tokenUtil.validateToken(token, false)) {
            Long userId = tokenUtil.getUserId(token);
            log.info("用户已登录，id：{}", userId);

            BaseContext.setCurrentId(userId);
            tokenUtil.refreshToken(token, false);

            try {
                filterChain.doFilter(request, response);
            } finally {
                BaseContext.removeCurrentId();
            }
            return;
        }

        // 7. 未登录，返回未登录结果
        log.info("用户未登录，请求路径：{}", requestURI);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(R.error("NOTLOGIN")));
    }

    /**
     * 路径匹配，检查本次请求是否需要放行
     *
     * @param urls       放行的路径数组
     * @param requestURI 当前请求 URI
     * @return true-需要放行，false-需要校验登录
     */
    public boolean check(String[] urls, String requestURI) {
        for (String url : urls) {
            boolean match = PATH_MATCHER.match(url, requestURI);
            if (match) {
                log.info("匹配到路径：{}", url);
                return true;
            }
        }
        log.info("未匹配到路径：{}", requestURI);
        return false;
    }
}