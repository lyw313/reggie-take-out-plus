package com.itheima.reggie.controller;

import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.CalcDiscountDTO;
import com.itheima.reggie.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户端 - 订单优惠计算Controller
 */
@RestController
@RequestMapping("/user/order")
@Slf4j
public class OrderDiscountController {

    @Autowired
    private UserCouponService userCouponService;

    /**
     * 订单优惠预计算
     * @param calcDiscountDTO 包含购物列表和优惠券ID
     * @return 原价、优惠价、实付价
     */
    @PostMapping("/calcDiscount")
    public R<Map<String, Object>> calcDiscount(@RequestBody CalcDiscountDTO calcDiscountDTO) {
        Long userId = BaseContext.getCurrentId();
        log.info("订单优惠预计算，userId={}, DTO={}", userId, calcDiscountDTO);

        // 计算原价
        BigDecimal originalAmount = BigDecimal.ZERO;
        if (calcDiscountDTO.getItems() != null) {
            for (CalcDiscountDTO.CartItem item : calcDiscountDTO.getItems()) {
                if (item.getAmount() != null) {
                    BigDecimal itemTotal = item.getAmount().multiply(new BigDecimal(item.getNumber() != null ? item.getNumber() : 1));
                    originalAmount = originalAmount.add(itemTotal);
                }
            }
        }

        // 计算优惠后价格
        BigDecimal payAmount = userCouponService.calcDiscount(userId, calcDiscountDTO.getCouponId(), originalAmount);

        // 优惠金额
        BigDecimal discountAmount = originalAmount.subtract(payAmount);

        Map<String, Object> result = new HashMap<>();
        result.put("originalAmount", originalAmount);
        result.put("discountAmount", discountAmount);
        result.put("payAmount", payAmount);

        return R.success(result);
    }
}
