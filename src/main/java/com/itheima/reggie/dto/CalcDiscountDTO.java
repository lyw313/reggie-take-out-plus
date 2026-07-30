package com.itheima.reggie.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单优惠预计算请求DTO
 */
@Data
public class CalcDiscountDTO {

    /**
     * 优惠券ID（可选，为null时不使用优惠券）
     */
    private Long couponId;

    /**
     * 购物列表项
     */
    private List<CartItem> items;

    @Data
    public static class CartItem {
        private Long dishId;
        private Long setmealId;
        private String name;
        private BigDecimal amount;
        private Integer number;
    }
}
