package com.renoxa.repository;

import com.renoxa.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    @Query("SELECT cr FROM ChatRoom cr JOIN cr.members m " +
           "WHERE m.id = :userId")
    List<ChatRoom> findRoomsByUserId(@Param("userId") Long userId);

    @Query("SELECT cr FROM ChatRoom cr JOIN cr.members m1 " +
           "JOIN cr.members m2 " +
           "WHERE m1.id = :userId1 AND m2.id = :userId2 " +
           "AND cr.type = 'PRIVATE'")
    Optional<ChatRoom> findPrivateRoom(
        @Param("userId1") Long userId1,
        @Param("userId2") Long userId2);

    boolean existsByNameAndType(
        String name, ChatRoom.RoomType type);
}
