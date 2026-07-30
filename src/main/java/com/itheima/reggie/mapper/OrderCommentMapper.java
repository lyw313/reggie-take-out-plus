package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.OrderComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderCommentMapper extends BaseMapper<OrderComment> {

    /** 查询菜品的平均评分 */
    @Select("SELECT AVG(score) FROM order_comment oc " +
            "JOIN dish_comment dc ON oc.id = dc.comment_id " +
            "WHERE dc.dish_id = #{dishId} AND oc.status = 1")
    BigDecimal selectAvgScoreByDishId(@Param("dishId") Long dishId);

    /** 查询菜品的评价数量 */
    @Select("SELECT COUNT(*) FROM order_comment oc " +
            "JOIN dish_comment dc ON oc.id = dc.comment_id " +
            "WHERE dc.dish_id = #{dishId} AND oc.status = 1")
    Integer selectCommentCountByDishId(@Param("dishId") Long dishId);
}