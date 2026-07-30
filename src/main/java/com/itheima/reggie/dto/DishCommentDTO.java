package com.itheima.reggie.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DishCommentDTO {
    private Long dishId;
    private BigDecimal dishScore;
    private String dishContent;
}