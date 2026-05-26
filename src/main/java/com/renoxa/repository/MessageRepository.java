package com.renoxa.repository;

import com.renoxa.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.chatRoom.id = :roomId " +
           "ORDER BY m.sentAt ASC")
    List<Message> findByChatRoomId(@Param("roomId") Long roomId);

    @Query("SELECT m FROM Message m WHERE m.chatRoom.id = :roomId " +
           "ORDER BY m.sentAt DESC LIMIT 50")
    List<Message> findLast50Messages(@Param("roomId") Long roomId);

    @Query("SELECT m FROM Message m WHERE m.chatRoom.id = :roomId " +
           "AND m.isRead = false AND m.sender.id != :userId")
    List<Message> findUnreadMessages(
        @Param("roomId") Long roomId,
        @Param("userId") Long userId);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.chatRoom.id = :chatRoomId " +
           "AND m.isRead = false AND m.sender.id != :senderId")
    long countUnreadMessagesInRoom(
        @Param("chatRoomId") Long chatRoomId, 
        @Param("senderId") Long senderId);
}
