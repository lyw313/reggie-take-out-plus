package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.OrderComment;
import com.itheima.reggie.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/admin/comment")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 3.3 评价分页管理
     */
    @GetMapping("/page")
    public R<Page<OrderComment>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime beginDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(required = false) BigDecimal score) {

        Page<OrderComment> result = commentService.queryCommentPage(page, pageSize, beginDate, endDate, score);
        return R.success(result);
    }

    /**
     * 3.4 删除评价
     */
    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return R.success("删除成功");
    }
}