package com.itheima.reggie.controller;

import com.itheima.reggie.service.OrderDetailService;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.OrderDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 订单明细
 */
@Slf4j
@RestController
@RequestMapping("/orderDetail")
public class OrderDetailController {

    @Autowired
    private OrderDetailService orderDetailService;

    /**
     * 根据订单id查询订单明细
     */
    @GetMapping("/{id}")
    public R<List<OrderDetail>> listByOrderId(@PathVariable Long id){
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderDetail> qw = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        qw.eq(OrderDetail::getOrderId, id);
        List<OrderDetail> list = orderDetailService.list(qw);
        return R.success(list);
    }

}