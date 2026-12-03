package com.orange.repository;

import com.orange.entity.Room;
import com.orange.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ScheduleRepository
 * - 스케줄(날짜 응답) 관련 DB 접근 인터페이스
 */
@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    /**
     * 특정 방의 특정 닉네임이 특정 날짜에 등록한 스케줄 조회
     * - 날짜 클릭 시 이미 데이터가 있는지 확인 (있으면 update, 없으면 insert)
     *
     * SQL: SELECT * FROM schedule WHERE room_id=? AND nickname=? AND date=?
     */
    Optional<Schedule> findByRoomAndNicknameAndDate(Room room, String nickname, LocalDate date);

    /**
     * 특정 방의 모든 스케줄 조회
     * - 결과 페이지에서 전체 응답 데이터를 가져올 때 사용
     *
     * SQL: SELECT * FROM schedule WHERE room_id=?
     */
    List<Schedule> findByRoom(Room room);

    /**
     * 특정 방의 날짜별 가능 인원 수 집계
     * - JPQL 사용: 날짜별로 GROUP BY 후 available=true인 것만 카운트
     * - Object[] = [date, count] 형태로 반환
     *
     * SQL(변환 시): SELECT date, COUNT(*) FROM schedule
     *               WHERE room_id=? AND available=true GROUP BY date
     */
    @Query("SELECT s.date, COUNT(s) FROM Schedule s " +
           "WHERE s.room = :room AND s.available = true " +
           "GROUP BY s.date")
    List<Object[]> countAvailableByDate(@Param("room") Room room);

    /**
     * 특정 방에서 닉네임이 존재하는지 확인
     * - 닉네임 중복 입력 시 기존 데이터 덮어쓰기 여부 판단에 사용
     *
     * SQL: SELECT COUNT(*) > 0 FROM schedule WHERE room_id=? AND nickname=?
     */
    boolean existsByRoomAndNickname(Room room, String nickname);
}