package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.entity.Coupon;
import com.itheima.reggie.entity.UserCoupon;
import com.itheima.reggie.mapper.CouponMapper;
import com.itheima.reggie.mapper.UserCouponMapper;
import com.itheima.reggie.service.CouponService;
import com.itheima.reggie.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户领取优惠券Service实现类
 */
@Slf4j
@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {

    @Autowired
    private CouponService couponService;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Override
    public List<Coupon> queryAvailableCoupons(Long userId) {
        // 查询已启用且有库存的优惠券
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Coupon::getStatus, 1);
        queryWrapper.gt(Coupon::getStock, 0);
        queryWrapper.orderByDesc(Coupon::getCreateTime);
        return couponService.list(queryWrapper);
    }

    /**
     * 领取优惠券 - 带悲观锁防止超卖
     */

    @Override
    @Transactional
    public void receiveCoupon(Long userId, Long couponId) {
        // 1. 检查是否已经领取过
        LambdaQueryWrapper<UserCoupon> qw = new LambdaQueryWrapper<>();
        qw.eq(UserCoupon::getUserId, userId);
        qw.eq(UserCoupon::getCouponId, couponId);
        int count = this.count(qw);
        if (count > 0) {
            throw new CustomException("您已领取过该优惠券");
        }

        // 2. 原子性扣减库存（UPDATE ... SET stock = stock - 1 WHERE id = ? AND stock > 0）
        int affectedRows = userCouponMapper.decreaseStock(couponId);
        if (affectedRows == 0) {
            throw new CustomException("优惠券已领完");
        }

        // 3. 查询优惠券信息（用于计算过期时间）
        Coupon coupon = couponService.getById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new CustomException("优惠券不存在或已停用");
        }

        // 4. 保存领取记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setReceiveTime(LocalDateTime.now());
        userCoupon.setStatus(0);
        userCoupon.setExpireTime(LocalDateTime.now().plusDays(coupon.getValidDay()));
        this.save(userCoupon);

        log.info("用户 {} 成功领取优惠券 {}", userId, couponId);
    }

    @Override
    public List<UserCoupon> queryMyCoupons(Long userId, Integer type) {
        // 先自动过期处理：将已过期但未标记的优惠券标记为已过期
        LambdaQueryWrapper<UserCoupon> expireQw = new LambdaQueryWrapper<>();
        expireQw.eq(UserCoupon::getUserId, userId);
        expireQw.eq(UserCoupon::getStatus, 0); // 仅检查未使用的
        expireQw.lt(UserCoupon::getExpireTime, LocalDateTime.now());
        List<UserCoupon> expiredList = this.list(expireQw);
        for (UserCoupon uc : expiredList) {
            uc.setStatus(2); // 标记为已过期
            this.updateById(uc);
        }

        // 查询我的优惠券
        LambdaQueryWrapper<UserCoupon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserCoupon::getUserId, userId);
        if (type != null) {
            queryWrapper.eq(UserCoupon::getStatus, type);
        }
        queryWrapper.orderByDesc(UserCoupon::getReceiveTime);
        List<UserCoupon> userCoupons = this.list(queryWrapper);

        // 填充优惠券详情
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponService.getById(uc.getCouponId());
            uc.setCoupon(coupon);
        }

        return userCoupons;
    }

    @Override
    public BigDecimal calcDiscount(Long userId, Long couponId, BigDecimal originalAmount) {
        if (couponId == null) {
            // 不使用优惠券，返回原价
            return originalAmount;
        }

        // 查询用户优惠券
        UserCoupon userCoupon = this.getById(couponId);
        if (userCoupon == null) {
            throw new CustomException("优惠券不存在");
        }
        if (!userCoupon.getUserId().equals(userId)) {
            throw new CustomException("优惠券不属于当前用户");
        }
        if (userCoupon.getStatus() != 0) {
            throw new CustomException("优惠券不可用");
        }
        if (userCoupon.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new CustomException("优惠券已过期");
        }

        // 查询优惠券详情
        Coupon coupon = couponService.getById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new CustomException("优惠券信息不存在");
        }

        BigDecimal payAmount = originalAmount;

        if (coupon.getCouponType() == 1) {
            // 满减券
            if (originalAmount.compareTo(coupon.getFullMoney()) >= 0) {
                payAmount = originalAmount.subtract(coupon.getReduceMoney());
            } else {
                throw new CustomException("订单金额未满" + coupon.getFullMoney() + "元，不满足使用条件");
            }
        } else if (coupon.getCouponType() == 2) {
            // 折扣券
            payAmount = originalAmount.multiply(coupon.getDiscount()).setScale(2, RoundingMode.HALF_UP);
        }

        // 确保金额不为负
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        return payAmount;
    }

    @Override
    @Transactional
    public void useCoupon(Long userCouponId) {
        UserCoupon userCoupon = this.getById(userCouponId);
        if (userCoupon == null) {
            throw new CustomException("优惠券不存在");
        }
        userCoupon.setStatus(1); // 已使用
        userCoupon.setUseTime(LocalDateTime.now());
        this.updateById(userCoupon);
    }
}
