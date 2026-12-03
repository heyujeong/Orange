package com.orange.repository;

import com.orange.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * RoomRepository
 * - JpaRepository를 상속하면 기본 CRUD 메서드 자동 생성
 *   (save, findById, findAll, delete 등)
 * - 메서드 이름 규칙으로 쿼리 자동 생성 (Spring Data JPA)
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * room_code(UUID)로 방 조회
     * - URL에서 공유 코드를 받아 해당 방을 찾을 때 사용
     * - Optional로 감싸서 방이 없을 경우 null 대신 empty 반환
     *
     * SQL: SELECT * FROM room WHERE room_code = ?
     */
    Optional<Room> findByRoomCode(String roomCode);
}