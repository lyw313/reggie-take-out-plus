package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.dto.DishCommentDTO;
import com.itheima.reggie.entity.*;
import com.itheima.reggie.mapper.DishCommentMapper;
import com.itheima.reggie.mapper.OrderCommentMapper;
import com.itheima.reggie.mapper.OrderDetailMapper;
import com.itheima.reggie.mapper.UserMapper;
import com.itheima.reggie.service.CommentService;
import com.itheima.reggie.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CommentServiceImpl extends ServiceImpl<OrderCommentMapper, OrderComment> implements CommentService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DishCommentMapper dishCommentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 3.1 提交订单评价
     */
    @Override
    @Transactional
    public void submitComment(Long userId, Long orderId, BigDecimal score, String content,
                              String images, List<DishCommentDTO> dishCommentList) {
        // 1. 校验订单
        Orders orders = orderService.getById(orderId);
        if (orders == null) {
            throw new CustomException("订单不存在");
        }
        if (!orders.getUserId().equals(userId)) {
            throw new CustomException("无权评价该订单");
        }
        if (orders.getStatus() != 4) { // 4-已完成
            throw new CustomException("订单未完成，无法评价");
        }

        // 2. 检查是否已评价
        LambdaQueryWrapper<OrderComment> qw = new LambdaQueryWrapper<>();
        qw.eq(OrderComment::getOrderId, orderId);
        long count = this.count(qw);
        if (count > 0) {
            throw new CustomException("该订单已评价");
        }

        // 3. 校验评分
        if (score == null || score.compareTo(BigDecimal.ONE) < 0 || score.compareTo(new BigDecimal("5")) > 0) {
            throw new CustomException("评分必须在1-5之间");
        }
        // ========== 新增：如果前端没传 dishCommentList，自动从订单详情获取 ==========
        if (dishCommentList == null || dishCommentList.isEmpty()) {
            // 需要注入 OrderDetailMapper 或 OrderDetailService
            LambdaQueryWrapper<OrderDetail> detailQw = new LambdaQueryWrapper<>();
            detailQw.eq(OrderDetail::getOrderId, orderId);
            List<OrderDetail> details = orderDetailMapper.selectList(detailQw);

            dishCommentList = details.stream()
                    .filter(d -> d.getDishId() != null || d.getSetmealId() != null)
                    .map(d -> {
                        DishCommentDTO dto = new DishCommentDTO();
                        dto.setDishId(d.getDishId() != null ? d.getDishId() : d.getSetmealId());
                        dto.setDishScore(score);
                        dto.setDishContent(content);
                        return dto;
                    })
                    .collect(Collectors.toList());
        }

        // 4. 保存订单评价
        OrderComment comment = new OrderComment();
        comment.setOrderId(orderId);
        comment.setUserId(userId);
        comment.setScore(score);
        comment.setContent(content);
        comment.setImages(images);
        comment.setStatus(1); // 默认显示

        this.save(comment);

        // 5. 保存菜品评价
        if (dishCommentList != null && !dishCommentList.isEmpty()) {
            for (DishCommentDTO dto : dishCommentList) {
                if (dto.getDishScore() == null ||
                        dto.getDishScore().compareTo(BigDecimal.ONE) < 0 ||
                        dto.getDishScore().compareTo(new BigDecimal("5")) > 0) {
                    continue; // 跳过无效评分
                }

                DishComment dishComment = new DishComment();
                dishComment.setCommentId(comment.getId());
                dishComment.setDishId(dto.getDishId());
                dishComment.setDishScore(dto.getDishScore());
                dishComment.setDishContent(dto.getDishContent());
                dishComment.setCreateTime(LocalDateTime.now());

                dishCommentMapper.insert(dishComment);
            }
        }

        log.info("用户 {} 提交订单 {} 评价，评分 {}", userId, orderId, score);
    }

    /**
     * 3.2 查询菜品评价
     */
    @Override
    public Page<OrderComment> queryDishComments(Long dishId, int page, int pageSize) {
        Page<OrderComment> pageInfo = new Page<>(page, pageSize);

        // 1. 查 dish_comment 获取 commentId 列表
        LambdaQueryWrapper<DishComment> dishQw = new LambdaQueryWrapper<>();
        dishQw.eq(DishComment::getDishId, dishId);
        dishQw.orderByDesc(DishComment::getCreateTime);
        List<DishComment> dishComments = dishCommentMapper.selectList(dishQw);

        List<Long> commentIds = dishComments.stream()
                .map(DishComment::getCommentId)
                .distinct()
                .collect(Collectors.toList());

        if (commentIds.isEmpty()) {
            return pageInfo;
        }

        // 2. 查订单评价
        LambdaQueryWrapper<OrderComment> qw = new LambdaQueryWrapper<>();
        qw.in(OrderComment::getId, commentIds);
        qw.eq(OrderComment::getStatus, 1);
        qw.orderByDesc(OrderComment::getCreateTime);

        Page<OrderComment> result = this.page(pageInfo, qw);

        // 3. ========== 新增：填充用户昵称 ==========
        // 3. 填充用户昵称
        List<OrderComment> records = result.getRecords();
        if (!records.isEmpty()) {
            List<Long> userIds = records.stream()
                    .map(OrderComment::getUserId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (!userIds.isEmpty()) {
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, String> userMap = users.stream()
                        .collect(Collectors.toMap(
                                User::getId,
                                u -> u.getName() != null && !u.getName().trim().isEmpty()
                                        ? u.getName() : "匿名用户",
                                (k1, k2) -> k1
                        ));

                for (OrderComment comment : records) {
                    comment.setUserName(userMap.getOrDefault(comment.getUserId(), "匿名用户"));
                }
            }
        }

        // 4. 填充子评价（dishCommentList）
        for (OrderComment comment : records) {
            List<DishComment> dishes = dishCommentMapper.selectByCommentId(comment.getId());
            comment.setDishCommentList(dishes);
        }

        return result;
    }

    /**
     * 3.3 管理端评价分页
     */
    @Override
    public Page<OrderComment> queryCommentPage(int page, int pageSize,
                                               LocalDateTime beginDate, LocalDateTime endDate,
                                               BigDecimal score) {
        Page<OrderComment> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<OrderComment> qw = new LambdaQueryWrapper<>();

        if (beginDate != null) {
            qw.ge(OrderComment::getCreateTime, beginDate);
        }
        if (endDate != null) {
            qw.le(OrderComment::getCreateTime, endDate);
        }
        if (score != null) {
            qw.eq(OrderComment::getScore, score);
        }

        qw.orderByDesc(OrderComment::getCreateTime);
        Page<OrderComment> result = this.page(pageInfo, qw);

        for (OrderComment comment : result.getRecords()) {
            List<DishComment> dishes = dishCommentMapper.selectByCommentId(comment.getId());
            comment.setDishCommentList(dishes);

            // ========== 新增：把 BigDecimal score 转成 Integer ==========
            if (comment.getScore() != null) {
                comment.setScore(BigDecimal.valueOf(comment.getScore().intValue()));  // 5.00 -> 5
            }
        }


        return result;
    }

    /**
     * 3.4 删除评价（逻辑删除，改为隐藏）
     */
    @Override
    public void deleteComment(Long id) {
        OrderComment comment = this.getById(id);
        if (comment == null) {
            throw new CustomException("评价不存在");
        }
        comment.setStatus(0); // 隐藏
        this.updateById(comment);
        log.info("评价 {} 已隐藏", id);
    }

    @Override
    public BigDecimal getDishAvgScore(Long dishId) {
        return baseMapper.selectAvgScoreByDishId(dishId);
    }

    @Override
    public Integer getDishCommentCount(Long dishId) {
        return baseMapper.selectCommentCountByDishId(dishId);
    }
}