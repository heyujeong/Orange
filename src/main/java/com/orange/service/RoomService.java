package com.orange.service;

import com.orange.dto.request.RoomCreateRequest;
import com.orange.entity.Room;
import com.orange.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * RoomService
 * - 방 생성, 조회에 관한 비즈니스 로직 처리
 * - Controller는 요청/응답만, 실제 처리는 Service에서 담당
 */
@Service
@RequiredArgsConstructor  // final 필드를 파라미터로 받는 생성자 자동 생성 (의존성 주입)
public class RoomService {

    private final RoomRepository roomRepository;

    /**
     * 방 생성 메서드
     * 1. 폼 데이터(DTO)를 받아 Room 엔티티로 변환
     * 2. UUID로 공유 코드 자동 생성
     * 3. 만료일 자동 설정 (현재 시각 + 14일)
     * 4. DB에 저장 후 생성된 Room 반환
     *
     * @param request 방 생성 폼 데이터 (제목, 시작일, 종료일)
     * @return 저장된 Room 엔티티
     */
    @Transactional  // 메서드 실행 중 오류 발생 시 자동 롤백
    public Room createRoom(RoomCreateRequest request) {

        // UUID: 전 세계에서 고유한 랜덤 문자열 생성 (공유 링크에 사용)
        String roomCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        // Builder 패턴으로 Room 엔티티 생성
        Room room = Room.builder()
                .roomCode(roomCode)
                .title(request.getTitle())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .expireAt(LocalDateTime.now().plusDays(14))  // 14일 후 만료
                .build();

        // DB에 저장 (INSERT)
        return roomRepository.save(room);
    }

    /**
     * 공유 코드로 방 조회
     * - 방이 없으면 예외 발생 (404 처리를 위해)
     *
     * @param roomCode URL에 포함된 UUID 코드
     * @return 해당 Room 엔티티
     */
    @Transactional(readOnly = true)  // 읽기 전용 트랜잭션 (성능 최적화)
    public Room findByRoomCode(String roomCode) {
        return roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 방입니다: " + roomCode))   ;
    }
}