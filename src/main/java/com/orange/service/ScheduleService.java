package com.orange.service;

import com.orange.dto.request.ScheduleSaveRequest;
import com.orange.dto.response.DateResultResponse;
import com.orange.entity.Room;
import com.orange.entity.Schedule;
import com.orange.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ScheduleService
 * - 날짜 응답 저장 및 결과 집계 비즈니스 로직
 */
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;

    /**
     * 날짜 클릭 시 가능/불가능 저장 (Upsert 방식)
     * - 이미 같은 방+닉네임+날짜 데이터가 있으면 → available 값 업데이트
     * - 없으면 → 새로 INSERT
     * 이 방식을 "Upsert(Update or Insert)"라고 부름
     *
     * @param room    해당 방 엔티티
     * @param request 닉네임, 날짜, 가능 여부
     */
    @Transactional
    public void saveSchedule(Room room, ScheduleSaveRequest request) {

        // 기존 데이터 조회 시도
        Optional<Schedule> existing = scheduleRepository.findByRoomAndNicknameAndDate(
                room, request.getNickname(), request.getDate()
        );

        if (existing.isPresent()) {
            // 이미 존재하면 available 값만 업데이트 (토글)
            existing.get().setAvailable(request.isAvailable());
            // @Transactional 덕분에 save() 안 해도 변경사항 자동 반영 (더티체킹)
        } else {
            // 없으면 새로 생성하여 저장
            Schedule schedule = Schedule.builder()
                    .room(room)
                    .nickname(request.getNickname())
                    .date(request.getDate())
                    .available(request.isAvailable())
                    .build();
            scheduleRepository.save(schedule);
        }
    }

    /**
     * 결과 페이지용 날짜별 집계 데이터 반환
     * - 방 날짜 범위 내 모든 날짜를 순회하며
     *   가능/불가능 인원 수를 DateResultResponse 리스트로 반환
     *
     * @param room 해당 방
     * @return 날짜별 가능/불가능 인원 집계 리스트
     */
    @Transactional(readOnly = true)
    public List<DateResultResponse> getResult(Room room) {

        // 방의 전체 스케줄 조회
        List<Schedule> schedules = scheduleRepository.findByRoom(room);

        // 날짜별로 그룹핑: Map<날짜, List<Schedule>>
        Map<LocalDate, List<Schedule>> groupedByDate = schedules.stream()
                .collect(Collectors.groupingBy(Schedule::getDate));

        // 방 날짜 범위 내 모든 날짜에 대해 집계
        List<DateResultResponse> result = new ArrayList<>();
        LocalDate cursor = room.getStartDate();

        while (!cursor.isAfter(room.getEndDate())) {
            List<Schedule> daySchedules = groupedByDate.getOrDefault(cursor, Collections.emptyList());

            // 가능 인원 수 (available=true인 것 카운트)
            long availableCount = daySchedules.stream()
                    .filter(Schedule::isAvailable)
                    .count();

            // 불가능 인원 수
            long unavailableCount = daySchedules.stream()
                    .filter(s -> !s.isAvailable())
                    .count();

            result.add(DateResultResponse.builder()
                    .date(cursor)
                    .availableCount(availableCount)
                    .unavailableCount(unavailableCount)
                    .totalCount(availableCount + unavailableCount)
                    .build());

            cursor = cursor.plusDays(1);  // 다음 날로 이동
        }

        return result;
    }

    /**
     * 날짜 미선택(초기화) - 해당 데이터 삭제
     *
     * @param room     해당 방
     * @param nickname 참여자 닉네임
     * @param date     삭제할 날짜
     */
    @Transactional
    public void deleteSchedule(Room room, String nickname, LocalDate date) {
        scheduleRepository.findByRoomAndNicknameAndDate(room, nickname, date)
                .ifPresent(scheduleRepository::delete);
    }

    /**
     * 특정 닉네임의 응답 목록 조회
     * - room.html에서 기존에 입력한 닉네임으로 재접속 시 이전 선택 복원
     *
     * @param room     해당 방
     * @param nickname 참여자 닉네임
     * @return 해당 닉네임의 모든 스케줄 (날짜→가능여부 Map)
     */
    @Transactional(readOnly = true)
    public Map<LocalDate, Boolean> getNicknameSchedule(Room room, String nickname) {
        return scheduleRepository.findByRoom(room).stream()
                .filter(s -> s.getNickname().equals(nickname))
                .collect(Collectors.toMap(Schedule::getDate, Schedule::isAvailable));
    }
}