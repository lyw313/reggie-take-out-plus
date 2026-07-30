package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.mapper.OrderDetailMapper;
import com.itheima.reggie.mapper.OrderMapper;
import com.itheima.reggie.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import javax.sql.DataSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/admin/statistics")
public class StatisticsController {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    // dishMapper not required for current statistics; removed to avoid unused warning

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DataSource dataSource;

    /**
     * 1.1 获取今日基础经营数据
     */
    @GetMapping("/today")
    public R<Map<String, Object>> today(){
        LocalDate today = LocalDate.now();
        LocalDateTime begin = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);

        // 今日营业额（已支付/已完成的订单金额，一般以 checkoutTime/orderTime 为准；这里以 orderTime 作为下单时间并统计 amount）
        QueryWrapper<Orders> w1 = new QueryWrapper<>();
        w1.between("order_time", begin, end);
        List<Orders> orders = orderMapper.selectList(w1);

        BigDecimal todayTurnover = BigDecimal.ZERO;
        int todayOrderCount = 0;
        int completeCount = 0;
        if(orders != null){
            todayOrderCount = orders.size();
            for(Orders o : orders){
                if(o.getAmount() != null) todayTurnover = todayTurnover.add(o.getAmount());
                if(o.getStatus() != null && o.getStatus().equals(4)) completeCount++;
            }
        }

        // 今日新增用户：按 users 表 create_time 字段的日期统计
        Integer todayUserCount = 0;
        try {
            if (columnExists("user", "create_time")) {
                QueryWrapper<User> uw = new QueryWrapper<>();
                uw.apply("date(create_time) = {0}", today.format(DateTimeFormatter.ISO_DATE));
                todayUserCount = userMapper.selectCount(uw);
            } else {
                // 表没有 create_time 字段，返回 0 或根据需求改为其它逻辑
                log.warn("user 表中不存在 create_time 字段，今日新增用户统计返回 0");
                todayUserCount = 0;
            }
        } catch (Exception ex) {
            log.error("统计今日新增用户时出错", ex);
            todayUserCount = 0;
        }

        double completeOrderRate = 0.0;
        if(todayOrderCount > 0) completeOrderRate = (double)completeCount / todayOrderCount;

        Map<String,Object> data = new HashMap<>();
        data.put("todayTurnover", todayTurnover);
        data.put("todayOrderCount", todayOrderCount);
        data.put("todayUserCount", todayUserCount);
        data.put("completeOrderRate", Math.round(completeOrderRate * 10000d) / 10000d); // 四位精度

        return R.success(data);
    }

    /**
     * 1.2 营业额趋势图（按日期筛选）
     */
    @GetMapping("/turnover/trend")
    public R<Map<String, Object>> turnoverTrend(@RequestParam String beginDate, @RequestParam String endDate){
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate begin = LocalDate.parse(beginDate, df);
        LocalDate end = LocalDate.parse(endDate, df);

        List<String> dates = new ArrayList<>();
        List<BigDecimal> amounts = new ArrayList<>();

        for(LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)){
            LocalDateTime b = d.atStartOfDay();
            LocalDateTime e = d.atTime(LocalTime.MAX);
            QueryWrapper<Orders> qw = new QueryWrapper<>();
            qw.between("order_time", b, e);
            List<Orders> list = orderMapper.selectList(qw);
            BigDecimal sum = BigDecimal.ZERO;
            if(list != null){
                for(Orders o : list){
                    if(o.getAmount() != null) sum = sum.add(o.getAmount());
                }
            }
            dates.add(d.format(df));
            amounts.add(sum);
        }

        Map<String,Object> resp = new HashMap<>();
        resp.put("dates", dates);
        resp.put("turnover", amounts);
        return R.success(resp);
    }

    /**
     * 1.3 菜品销量 TOP 排行
     */
    @GetMapping("/dish/top")
    public R<List<Map<String,Object>>> dishTop(@RequestParam(required = false, defaultValue = "10") Integer topNum){
        // 使用聚合查询：按 dish_id 和 name 分组，统计销量（number）和销售额（amount）
        QueryWrapper<OrderDetail> qw = new QueryWrapper<>();
        qw.select("dish_id","name","sum(number) as total_number","sum(amount) as total_amount");
        qw.isNotNull("dish_id");
        qw.groupBy("dish_id","name");
        qw.orderByDesc("total_number");
        qw.last("limit " + topNum);

        List<Map<String,Object>> maps = orderDetailMapper.selectMaps(qw);
        // normalize numeric types
        for(Map<String,Object> m : maps){
            Object tn = m.get("total_number");
            if(tn instanceof Number) m.put("totalNumber", ((Number) tn).intValue());
            Object ta = m.get("total_amount");
            if(ta instanceof BigDecimal) m.put("totalAmount", ta);
            else if(ta instanceof Number) m.put("totalAmount", new BigDecimal(ta.toString()));
        }

        return R.success(maps);
    }

    /**
     * 1.4 用户增长趋势
     */
    @GetMapping("/user/trend")
    public R<Map<String, Object>> userTrend(@RequestParam String beginDate, @RequestParam String endDate){
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate begin = LocalDate.parse(beginDate, df);
        LocalDate end = LocalDate.parse(endDate, df);

        List<String> dates = new ArrayList<>();
        List<Integer> newUsers = new ArrayList<>();
        List<Integer> totalUsers = new ArrayList<>();

        boolean hasCreateTime = false;
        try {
            hasCreateTime = columnExists("user", "create_time");
        } catch (Exception e) {
            log.warn("检查 user.create_time 字段时发生错误", e);
            hasCreateTime = false;
        }

        for(LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)){
            String day = d.format(df);
            if (!hasCreateTime) {
                // 无 create_time 字段，返回 0
                dates.add(day);
                newUsers.add(0);
                totalUsers.add(0);
                continue;
            }

            // 新增用户： date(create_time) = day
            QueryWrapper<User> nw = new QueryWrapper<>();
            nw.apply("date(create_time) = {0}", day);
            Integer newCount = userMapper.selectCount(nw);

            // 累计用户： create_time <= day 23:59:59
            QueryWrapper<User> tw = new QueryWrapper<>();
            tw.apply("create_time <= {0}", d.atTime(LocalTime.MAX).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            Integer totalCount = userMapper.selectCount(tw);

            dates.add(day);
            newUsers.add(newCount);
            totalUsers.add(totalCount);
        }

        Map<String,Object> resp = new HashMap<>();
        resp.put("dates", dates);
        resp.put("newUsers", newUsers);
        resp.put("totalUsers", totalUsers);
        return R.success(resp);
    }

    // helper: check whether a table has a given column (case-insensitive)
    private boolean columnExists(String tableName, String columnName) throws Exception {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            java.sql.DatabaseMetaData meta = conn.getMetaData();
            try (java.sql.ResultSet rs = meta.getColumns(conn.getCatalog(), null, tableName, null)) {
                while (rs.next()) {
                    String col = rs.getString("COLUMN_NAME");
                    if (col != null && col.equalsIgnoreCase(columnName)) return true;
                }
            }
        }
        return false;
    }

}

