package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.ChatMessage;
import com.itheima.reggie.vo.ChatMessageVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    @Select("SELECT " +
            "m.id, m.session_id, m.sender_type, m.sender_id, m.content, " +
            "m.msg_type, m.is_read, m.create_time, " +
            "CASE WHEN m.sender_type = 0 THEN u.name ELSE e.name END as sender_name, " +
            "CASE WHEN m.sender_type = 0 THEN u.avatar ELSE '' END as sender_avatar " +
            "FROM chat_message m " +
            "LEFT JOIN user u ON m.sender_type = 0 AND m.sender_id = u.id " +
            "LEFT JOIN employee e ON m.sender_type = 1 AND m.sender_id = e.id " +
            "WHERE m.session_id = #{sessionId} " +
            "ORDER BY m.id ASC")
    List<ChatMessageVO> selectMessagesBySession(@Param("sessionId") Long sessionId);

    @Update("UPDATE chat_message SET is_read = 1 WHERE session_id = #{sessionId} AND sender_type = #{senderType} AND is_read = 0")
    int markAsRead(@Param("sessionId") Long sessionId, @Param("senderType") Integer senderType);

    @Select("SELECT COUNT(*) FROM chat_message WHERE session_id = #{sessionId} AND sender_type = #{senderType} AND is_read = 0")
    int countUnread(@Param("sessionId") Long sessionId, @Param("senderType") Integer senderType);
}