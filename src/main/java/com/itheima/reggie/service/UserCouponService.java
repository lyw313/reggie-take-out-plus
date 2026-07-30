package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Coupon;
import com.itheima.reggie.entity.UserCoupon;
import java.math.BigDecimal;
import java.util.List;

/**
 * 用户领取优惠券Service接口
 */
public interface UserCouponService extends IService<UserCoupon> {

    /**
     * 查询可领取的优惠券列表（已启用且有库存）
     * @return 优惠券列表
     */
    List<Coupon> queryAvailableCoupons(Long userId);

    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     */
    void receiveCoupon(Long userId, Long couponId);

    /**
     * 查询我的优惠券
     * @param userId 用户ID
     * @param type 类型：0-未使用，1-已使用，2-已过期
     * @return 用户优惠券列表
     */
    List<UserCoupon> queryMyCoupons(Long userId, Integer type);

    /**
     * 计算订单优惠
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @param originalAmount 原价金额
     * @return 优惠后的实付金额
     */
    BigDecimal calcDiscount(Long userId, Long couponId, BigDecimal originalAmount);

    /**
     * 使用优惠券
     * @param userCouponId 用户优惠券ID
     */
    void useCoupon(Long userCouponId);
}
