package com.orange.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(
    name = "schedule",
    // 같은 방에서 같은 닉네임이 같은 날짜를 중복 등록 못하도록 복합 유니크 제약
    uniqueConstraints = @UniqueConstraint(
        name = "uq_room_nick_date",
        columnNames = {"room_id", "nickname", "date"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Schedule {

    /**
     * 스케줄 고유 ID (PK, 자동 증가)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long scheduleId;

    /**
     * 어느 방의 응답인지 연결 (외래키)
     * - ManyToOne: 여러 Schedule이 하나의 Room에 속함
     * - fetch = LAZY: 필요할 때만 Room 정보 로딩 (성능 최적화)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    /**
     * 참여자 닉네임
     * ex) "홍길동", "이영희"
     */
    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    /**
     * 응답한 날짜
     */
    @Column(name = "date", nullable = false)
    private LocalDate date;

    /**
     * 가능 여부
     * true  = 가능 (초록색)
     * false = 불가능 (빨간색)
     */
    @Column(name = "available", nullable = false)
    private boolean available;
}