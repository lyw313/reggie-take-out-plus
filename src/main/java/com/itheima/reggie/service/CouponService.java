package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Coupon;

/**
 * 优惠券Service接口
 */
public interface CouponService extends IService<Coupon> {

    /**
     * 分页查询优惠券列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param status 状态筛选
     * @return 分页结果
     */
    Page<Coupon> queryPage(int page, int pageSize, Integer status);

    /**
     * 修改优惠券状态
     * @param id 优惠券ID
     * @param status 新状态
     */
    void updateStatus(Long id, Integer status);
}
