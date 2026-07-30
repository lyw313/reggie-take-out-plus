package com.itheima.reggie.controller;

import com.itheima.reggie.common.R;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.entity.OrdersDto;
import com.itheima.reggie.entity.ShoppingCart;
import com.itheima.reggie.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单
 */
@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private com.itheima.reggie.service.OrderDetailService orderDetailService;

    @Autowired
    private com.itheima.reggie.service.ShoppingCartService shoppingCartService;

    /**
     * 用户下单
     * @param orders
     * @return
     */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders){
        log.info("订单数据：{}",orders);
        orderService.submit(orders);
        return R.success("下单成功");
    }

    /**
     * 后台分页查询订单列表（供管理端）
     */
    @GetMapping("/page")
    public R<Page<Orders>> page(int page, int pageSize, String number, String beginTime, String endTime){
        Page<Orders> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();

        if(number != null && !number.isEmpty()){
            queryWrapper.like(Orders::getNumber, number);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try{
            if(beginTime != null && !beginTime.isEmpty() && endTime != null && !endTime.isEmpty()){
                LocalDateTime begin = LocalDateTime.parse(beginTime, formatter);
                LocalDateTime end = LocalDateTime.parse(endTime, formatter);
                queryWrapper.between(Orders::getOrderTime, begin, end);
            }
        } catch(Exception e){
            log.warn("日期解析失败: {}, {}", beginTime, endTime);
        }

        queryWrapper.orderByDesc(Orders::getOrderTime);
        orderService.page(pageInfo, queryWrapper);
        return R.success(pageInfo);
    }

    /**
     * 更新订单（主要用于更改订单状态）
     */
    @PutMapping
    public R<String> update(@RequestBody Orders orders){
        boolean ok = orderService.updateById(orders);
        if(ok) return R.success("更新成功");
        return R.error("更新失败");
    }

    /**
     * 用户端分页查询订单（含明细）
     */
    @GetMapping("/userPage")
    public R<Page<OrdersDto>> userPage(int page, int pageSize){
        // 分页查询当前用户的订单
        Long userId = BaseContext.getCurrentId();

        Page<Orders> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.orderByDesc(Orders::getOrderTime);
        orderService.page(pageInfo, queryWrapper);

        // 转换为 OrdersDto 并加入订单明细
        Page<OrdersDto> dtoPage = new Page<>();
        BeanUtils.copyProperties(pageInfo, dtoPage, "records");

        List<Orders> records = pageInfo.getRecords();
        List<OrdersDto> dtoList = records.stream().map(order -> {
            OrdersDto dto = new OrdersDto();
            BeanUtils.copyProperties(order, dto);

            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, order.getId());
            List<OrderDetail> details = orderDetailService.list(detailWrapper);
            dto.setOrderDetails(details);

            // 计算商品总数
            int sum = 0;
            if(details != null){
                for(OrderDetail d : details){
                    if(d.getNumber() != null) sum += d.getNumber();
                }
            }
            dto.setSumNum(sum);

            return dto;
        }).collect(Collectors.toList());

        dtoPage.setRecords(dtoList);
        return R.success(dtoPage);
    }

    /**
     * 查询当前用户的所有订单（不分页）
     */
    @GetMapping("/list")
    public R<List<OrdersDto>> list(){
        Long userId = BaseContext.getCurrentId();
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.orderByDesc(Orders::getOrderTime);
        List<Orders> orders = orderService.list(queryWrapper);

        List<OrdersDto> dtoList = new ArrayList<>();
        if(orders != null){
            for(Orders order : orders){
                OrdersDto dto = new OrdersDto();
                BeanUtils.copyProperties(order, dto);
                LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
                detailWrapper.eq(OrderDetail::getOrderId, order.getId());
                List<OrderDetail> details = orderDetailService.list(detailWrapper);
                dto.setOrderDetails(details);

                int sum = 0;
                if(details != null){
                    for(OrderDetail d : details){
                        if(d.getNumber() != null) sum += d.getNumber();
                    }
                }
                dto.setSumNum(sum);

                dtoList.add(dto);
            }
        }

        return R.success(dtoList);
    }

    /**
     * 再来一单：把指定订单的明细加入当前用户的购物车（先清空原购物车）
     */
    @PostMapping("/again")
    public R<String> again(@RequestBody Orders orders){
        Long id = orders.getId();
        if(id == null) return R.error("订单id缺失");

        // 查询订单明细
        LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(OrderDetail::getOrderId, id);
        List<OrderDetail> details = orderDetailService.list(detailWrapper);
        if(details == null || details.isEmpty()) return R.error("订单明细为空，无法再来一单");

        Long userId = BaseContext.getCurrentId();

        // 清空当前用户购物车
        LambdaQueryWrapper<ShoppingCart> cartClear = new LambdaQueryWrapper<>();
        cartClear.eq(ShoppingCart::getUserId, userId);
        shoppingCartService.remove(cartClear);

        // 将订单明细转换为购物车条目并保存
        List<ShoppingCart> carts = details.stream().map(d -> {
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setName(d.getName());
            cart.setImage(d.getImage());
            cart.setDishId(d.getDishId());
            cart.setSetmealId(d.getSetmealId());
            cart.setAmount(d.getAmount());
            cart.setNumber(d.getNumber());
            cart.setCreateTime(LocalDateTime.now());
            return cart;
        }).collect(Collectors.toList());

        shoppingCartService.saveBatch(carts);
        return R.success("已加入购物车");
    }
}