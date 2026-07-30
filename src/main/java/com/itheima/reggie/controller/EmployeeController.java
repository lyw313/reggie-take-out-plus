package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import com.itheima.reggie.utils.TokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private TokenUtil tokenUtil;

    /**
     * 员工登录 - 返回 Token
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(HttpServletRequest request, @RequestBody Employee employee) {
        // 1、将页面提交的密码进行 md5 加密
        String password = DigestUtils.md5DigestAsHex(employee.getPassword().getBytes());

        // 2、根据用户名查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper);

        // 3、校验
        if (emp == null) {
            return R.error("登录失败，用户名不存在");
        }
        if (!emp.getPassword().equals(password)) {
            return R.error("登录失败，密码错误");
        }
        if (emp.getStatus() == 0) {
            return R.error("账号已禁用");
        }

        // 4、生成 Token 存入 Redis
        String token = tokenUtil.generateEmployeeToken(emp.getId());

        // 5、返回 Token 和员工信息
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("id", emp.getId());
        result.put("name", emp.getName());
        result.put("username", emp.getUsername());

        log.info("员工登录成功，token：{}", token);
        return R.success(result);
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            tokenUtil.removeToken(token, true);
        }
        log.info("员工退出登录");
        return R.success("退出成功");
    }

    /**
     * 新增员工
     */
    @PostMapping
    public R<String> save(@RequestBody Employee employee) {
        log.info("新增员工，员工信息：{}", employee.toString());

        // 设置初始密码
        employee.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());

        // 从 ThreadLocal 获取当前登录用户 ID（由 Filter 设置）
        Long empId = BaseContext.getCurrentId();
        employee.setCreateUser(empId);
        employee.setUpdateUser(empId);

        employeeService.save(employee);
        return R.success("新增员工成功");
    }

    /**
     * 员工信息分页查询
     */
    @GetMapping("/page")
    public R<Page> page(int page, int pageSize, String name) {
        log.info("page = {}, pageSize = {}, name = {}", page, pageSize, name);

        Page pageInfo = new Page(page, pageSize);
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotEmpty(name), Employee::getName, name);
        queryWrapper.orderByDesc(Employee::getUpdateTime);

        employeeService.page(pageInfo, queryWrapper);
        return R.success(pageInfo);
    }

    /**
     * 根据 id 修改员工信息
     */
    @PutMapping
    public R<String> update(@RequestBody Employee employee) {
        log.info(employee.toString());

        long id = Thread.currentThread().getId();
        log.info("线程id为：{}", id);

        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(BaseContext.getCurrentId());

        employeeService.updateById(employee);
        return R.success("员工信息修改成功");
    }

    /**
     * 根据 id 查询员工信息
     */
    // ✅ 正确
    @GetMapping("/info")
    public R<Employee> info() {
        Long empId = BaseContext.getCurrentId();
        Employee employee = employeeService.getById(empId);
        return R.success(employee);
    }
}