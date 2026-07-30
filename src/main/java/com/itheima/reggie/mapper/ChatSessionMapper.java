package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.ChatSession;
import com.itheima.reggie.vo.ChatSessionVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    @Select("SELECT " +
            "s.id, s.user_id, s.store_id, s.status, s.title, s.create_time, " +
            "u.name as user_name, u.avatar as user_avatar, " +
            "(SELECT content FROM chat_message WHERE session_id = s.id ORDER BY id DESC LIMIT 1) as last_message, " +
            "(SELECT create_time FROM chat_message WHERE session_id = s.id ORDER BY id DESC LIMIT 1) as last_message_time, " +
            "(SELECT COUNT(*) FROM chat_message WHERE session_id = s.id AND sender_type = 1 AND is_read = 0) as unread_count " +
            "FROM chat_session s " +
            "LEFT JOIN user u ON s.user_id = u.id " +
            "WHERE s.user_id = #{userId} AND s.status = 0 AND s.is_deleted = 0 " +
            "ORDER BY last_message_time DESC")
    List<ChatSessionVO> selectUserSessions(@Param("userId") Long userId);

    @Select("SELECT " +
            "s.id, s.user_id, s.store_id, s.status, s.title, s.create_time, " +
            "u.name as user_name, u.avatar as user_avatar, " +
            "(SELECT content FROM chat_message WHERE session_id = s.id ORDER BY id DESC LIMIT 1) as last_message, " +
            "(SELECT create_time FROM chat_message WHERE session_id = s.id ORDER BY id DESC LIMIT 1) as last_message_time, " +
            "(SELECT COUNT(*) FROM chat_message WHERE session_id = s.id AND sender_type = 0 AND is_read = 0) as unread_count " +
            "FROM chat_session s " +
            "LEFT JOIN user u ON s.user_id = u.id " +
            "WHERE s.store_id = #{storeId} AND s.status = 0 AND s.is_deleted = 0 " +
            "ORDER BY last_message_time DESC")
    List<ChatSessionVO> selectStoreSessions(@Param("storeId") Long storeId);

    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND store_id = #{storeId} AND status = 0 AND is_deleted = 0 LIMIT 1")
    ChatSession selectActiveSession(@Param("userId") Long userId, @Param("storeId") Long storeId);

    @Update("UPDATE chat_session SET status = 1, close_time = NOW(), update_time = NOW() WHERE id = #{sessionId}")
    int closeSession(@Param("sessionId") Long sessionId);
}