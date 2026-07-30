package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.DishCommentDTO;
import com.itheima.reggie.entity.OrderComment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface CommentService extends IService<OrderComment> {

    /** 3.1 提交订单评价 */
    void submitComment(Long userId, Long orderId, BigDecimal score, String content,
                       String images, List<DishCommentDTO> dishCommentList);

    /** 3.2 查询菜品评价 */
    Page<OrderComment> queryDishComments(Long dishId, int page, int pageSize);

    /** 3.3 管理端评价分页 */
    Page<OrderComment> queryCommentPage(int page, int pageSize,
                                        LocalDateTime beginDate, LocalDateTime endDate,
                                        BigDecimal score);

    /** 3.4 删除评价 */
    void deleteComment(Long id);

    /** 获取菜品平均评分 */
    BigDecimal getDishAvgScore(Long dishId);

    /** 获取菜品评价数量 */
    Integer getDishCommentCount(Long dishId);
}