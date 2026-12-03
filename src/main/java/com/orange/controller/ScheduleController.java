package com.orange.controller;

import com.orange.dto.request.ScheduleSaveRequest;
import com.orange.dto.response.DateResultResponse;
import com.orange.entity.Room;
import com.orange.service.RoomService;
import com.orange.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * ScheduleController
 * - 날짜 선택 저장, 결과 조회 API 처리
 * - @RestController: JSON을 직접 반환 (AJAX 통신용)
 *   = @Controller + @ResponseBody 합친 것
 */
@RestController
@RequiredArgsConstructor
public class ScheduleController {

    private final RoomService roomService;
    private final ScheduleService scheduleService;

    /**
     * POST /api/room/{roomCode}/schedule
     * 날짜 클릭 시 AJAX로 가능/불가능 저장
     *
     * @param roomCode 방 코드
     * @param request  닉네임, 날짜, 가능여부 (JSON 요청 바디)
     * @return 200 OK (성공 메시지)
     */
    @PostMapping("/api/room/{roomCode}/schedule")
    public ResponseEntity<String> saveSchedule(
            @PathVariable String roomCode,
            @RequestBody ScheduleSaveRequest request  // JSON → 자바 객체 자동 변환
    ) {
        Room room = roomService.findByRoomCode(roomCode);
        scheduleService.saveSchedule(room, request);
        return ResponseEntity.ok("저장 완료");
    }

    /**
     * GET /api/room/{roomCode}/result
     * 결과 페이지용 날짜별 집계 데이터 조회
     * - AJAX 폴링으로 주기적으로 호출되어 실시간 갱신 효과
     *
     * @param roomCode 방 코드
     * @return 날짜별 가능/불가능 인원 리스트 (JSON)
     */
    @GetMapping("/api/room/{roomCode}/result")
    public ResponseEntity<List<DateResultResponse>> getResult(@PathVariable String roomCode) {
        Room room = roomService.findByRoomCode(roomCode);
        List<DateResultResponse> result = scheduleService.getResult(room);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/room/{roomCode}/schedule/{nickname}
     * 특정 닉네임의 기존 응답 복원
     * - 같은 닉네임으로 재접속 시 이전 선택 상태 달력에 복원
     *
     * @param roomCode 방 코드
     * @param nickname 참여자 닉네임
     * @return 날짜→가능여부 Map (JSON)
     */
    @GetMapping("/api/room/{roomCode}/schedule/{nickname}")
    public ResponseEntity<Map<LocalDate, Boolean>> getNicknameSchedule(
            @PathVariable String roomCode,
            @PathVariable String nickname
    ) {
        Room room = roomService.findByRoomCode(roomCode);
        Map<LocalDate, Boolean> scheduleMap = scheduleService.getNicknameSchedule(room, nickname);
        return ResponseEntity.ok(scheduleMap);
    }

    /**
     * DELETE /api/room/{roomCode}/schedule
     * 날짜 미선택(초기화) 시 해당 데이터 삭제
     *
     * @param roomCode 방 코드
     * @param request  닉네임, 날짜 (available 필드는 무시)
     */
    @DeleteMapping("/api/room/{roomCode}/schedule")
    public ResponseEntity<String> deleteSchedule(
            @PathVariable String roomCode,
            @RequestBody ScheduleSaveRequest request
    ) {
        Room room = roomService.findByRoomCode(roomCode);
        scheduleService.deleteSchedule(room, request.getNickname(), request.getDate());
        return ResponseEntity.ok("삭제 완료");
    }

    /**
     * GET /room/{roomCode}/result (뷰 반환)
     * 결과 확인 페이지 렌더링
     * - @RestController 안에 있으므로 뷰 반환 시 ModelAndView 사용
     */
    @GetMapping("/room/{roomCode}/result")
    public org.springframework.web.servlet.ModelAndView resultPage(@PathVariable String roomCode) {
        Room room = roomService.findByRoomCode(roomCode);
        org.springframework.web.servlet.ModelAndView mav = new org.springframework.web.servlet.ModelAndView("result");
        mav.addObject("room", room);
        return mav;
    }
}