package com.itheima.reggie.controller;

import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Coupon;
import com.itheima.reggie.entity.UserCoupon;
import com.itheima.reggie.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端 - 优惠券Controller
 */
@RestController
@RequestMapping("/user/coupon")
@Slf4j
public class UserCouponController {

    @Autowired
    private UserCouponService userCouponService;

    /**
     * 可领取优惠券列表
     * @return
     */
    @GetMapping("/list")
    public R<List<Coupon>> list() {
        Long userId = BaseContext.getCurrentId();
        log.info("查询可领取优惠券列表，userId={}", userId);
        List<Coupon> coupons = userCouponService.queryAvailableCoupons(userId);
        return R.success(coupons);
    }

    /**
     * 领取优惠券
     * @param couponId
     * @return
     */
    @PostMapping("/receive/{couponId}")
    public R<String> receive(@PathVariable Long couponId) {
        Long userId = BaseContext.getCurrentId();
        log.info("领取优惠券，userId={}, couponId={}", userId, couponId);
        userCouponService.receiveCoupon(userId, couponId);
        return R.success("领取成功");
    }

    /**
     * 我的优惠券列表
     * @param type 0-未使用，1-已使用，2-已过期
     * @return
     */
    @GetMapping("/my")
    public R<List<UserCoupon>> my(@RequestParam(required = false) Integer type) {
        Long userId = BaseContext.getCurrentId();
        log.info("查询我的优惠券，userId={}, type={}", userId, type);
        List<UserCoupon> userCoupons = userCouponService.queryMyCoupons(userId, type);
        return R.success(userCoupons);
    }
}
