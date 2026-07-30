package com.itheima.reggie.controller;

import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.DishCommentDTO;
import com.itheima.reggie.entity.OrderComment;
import com.itheima.reggie.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import lombok.var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/user/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 3.1 提交订单评价
     */
    @PostMapping
    public R<String> submit(@RequestBody Map<String, Object> map) {
        Long userId = BaseContext.getCurrentId();

        Long orderId = Long.valueOf(map.get("orderId").toString());
        BigDecimal score = new BigDecimal(map.get("score").toString());
        String content = (String) map.get("content");
        String images = (String) map.get("images");

        // ========== 修复：手动解析 dishCommentList ==========
        List<DishCommentDTO> dishCommentList = new ArrayList<>();
        Object dishListObj = map.get("dishCommentList");

        if (dishListObj != null && dishListObj instanceof List) {
            List<Map<String, Object>> list = (List<Map<String, Object>>) dishListObj;
            for (Map<String, Object> item : list) {
                DishCommentDTO dto = new DishCommentDTO();
                // dishId 可能是 Integer 或 Long
                Object dishIdObj = item.get("dishId");
                if (dishIdObj != null) {
                    dto.setDishId(Long.valueOf(dishIdObj.toString()));
                }
                // dishScore
                Object scoreObj = item.get("dishScore");
                if (scoreObj != null) {
                    dto.setDishScore(new BigDecimal(scoreObj.toString()));
                }
                // dishContent
                dto.setDishContent((String) item.get("dishContent"));
                dishCommentList.add(dto);
            }
        }

        commentService.submitComment(userId, orderId, score, content, images, dishCommentList);
        return R.success("评价提交成功");
    }

    /**
     * 3.2 查询菜品评价
     */
    @GetMapping("/dish/{dishId}")
    public R<com.baomidou.mybatisplus.extension.plugins.pagination.Page<OrderComment>> queryDishComments(
            @PathVariable Long dishId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        var result = commentService.queryDishComments(dishId, page, pageSize);
        return R.success(result);
    }
}