package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Coupon;
import com.itheima.reggie.service.CouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端 - 优惠券管理Controller
 */
@RestController
@RequestMapping("/admin/coupon")
@Slf4j
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 新增优惠券
     * @param coupon
     * @return
     */
    @PostMapping
    public R<String> add(@RequestBody Coupon coupon) {
        log.info("新增优惠券：{}", coupon);
        couponService.save(coupon);
        return R.success("新增成功");
    }

    /**
     * 编辑优惠券
     * @param coupon
     * @return
     */
    @PutMapping
    public R<String> edit(@RequestBody Coupon coupon) {
        log.info("编辑优惠券：{}", coupon);
        couponService.updateById(coupon);
        return R.success("编辑成功");
    }

    /**
     * 分页查询优惠券列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param status 状态筛选（可选）
     * @return
     */
    @GetMapping("/page")
    public R<Page<Coupon>> page(int page, int pageSize, Integer status) {
        log.info("分页查询优惠券列表，page={}, pageSize={}, status={}", page, pageSize, status);
        Page<Coupon> pageInfo = couponService.queryPage(page, pageSize, status);
        return R.success(pageInfo);
    }

    /**
     * 根据ID查询优惠券详情
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public R<Coupon> getById(@PathVariable Long id) {
        log.info("查询优惠券详情：{}", id);
        Coupon coupon = couponService.getById(id);
        return R.success(coupon);
    }

    /**
     * 修改优惠券状态（启用/停用）
     * @param id 优惠券ID
     * @param status 新状态
     * @return
     */
    @PutMapping("/status/{id}")
    public R<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("修改优惠券状态，id={}, status={}", id, status);
        couponService.updateStatus(id, status);
        return R.success("状态修改成功");
    }

    /**
     * 删除优惠券
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        log.info("删除优惠券：{}", id);
        couponService.removeById(id);
        return R.success("删除成功");
    }
}
