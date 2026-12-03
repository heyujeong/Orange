package com.orange.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;
    /**
     * 공유 링크에 사용되는 UUID 코드
     * ex) /room/a1b2c3d4-... 형태로 URL에 노출됨
     * 고유해야 하므로 unique = true
     */
    @Column(name = "room_code", nullable = false, unique = true, length = 36)
    private String roomCode;
    /**
     * 방 제목 (방 생성 시 입력)
     * ex) "5월 MT 날짜 정해요"
     */
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    /**
     * 달력에서 선택 가능한 날짜 범위 시작일
     */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /**
     * 달력에서 선택 가능한 날짜 범위 종료일
     */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * 방 만료일: 이 날짜 이후 자동 삭제 대상
     * 기본값: 방 생성일 + 14일
     */
    @Column(name = "expire_at", nullable = false)
    private LocalDateTime expireAt;

    /**
     * 방 생성 시각 (자동 저장)
     */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Room : Schedule = 1 : N 관계
     * - mappedBy: Schedule 엔티티의 'room' 필드가 연관관계 주인
     * - cascade: Room 삭제 시 관련 Schedule도 함께 삭제
     * - orphanRemoval: 고아 Schedule 자동 제거
     */
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();
    
//    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Schedule> schedule = new ArrayList<>();
    
    /**
     * DB에 저장되기 직전 자동 실행: 생성 시각 자동 세팅
     */
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}