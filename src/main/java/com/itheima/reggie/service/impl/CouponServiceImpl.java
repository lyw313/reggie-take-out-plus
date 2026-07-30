package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.entity.Coupon;
import com.itheima.reggie.mapper.CouponMapper;
import com.itheima.reggie.service.CouponService;
import org.springframework.stereotype.Service;

/**
 * 优惠券Service实现类
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    @Override
    public Page<Coupon> queryPage(int page, int pageSize, Integer status) {
        Page<Coupon> pageInfo = new Page<>(page, pageSize);
        
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        // 状态筛选
        if (status != null) {
            queryWrapper.eq(Coupon::getStatus, status);
        }
        // 按创建时间倒序
        queryWrapper.orderByDesc(Coupon::getCreateTime);
        
        return this.page(pageInfo, queryWrapper);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Coupon coupon = this.getById(id);
        if (coupon == null) {
            throw new CustomException("优惠券不存在");
        }
        coupon.setStatus(status);
        this.updateById(coupon);
    }
}
