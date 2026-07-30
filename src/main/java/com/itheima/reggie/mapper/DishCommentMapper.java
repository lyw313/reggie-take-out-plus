package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.DishComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishCommentMapper extends BaseMapper<DishComment> {

    /** 根据评价ID查询菜品评价 */
    @Select("SELECT * FROM dish_comment WHERE comment_id = #{commentId}")
    List<DishComment> selectByCommentId(@Param("commentId") Long commentId);
}