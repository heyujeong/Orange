package com.orange.controller;

import com.orange.dto.request.RoomCreateRequest;
import com.orange.entity.Room;
import com.orange.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * RoomController
 * - 방 생성, 방 입장 페이지(뷰) 요청 처리
 * - @Controller: 뷰(HTML)를 반환하는 일반 MVC 컨트롤러
 *   (REST API용 @RestController와 다름)
 */
@Controller
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    /**
     * GET /
     * 메인 페이지 (방 생성 폼) 반환
     * home.html 렌더링
     */
    @GetMapping("/")
    public String home(Model model) {
        // 폼 바인딩용 빈 DTO 전달
        model.addAttribute("roomCreateRequest", new RoomCreateRequest());
        return "home";  // templates/home.html
    }

    /**
     * POST /room/create
     * 방 생성 폼 제출 처리
     * 1. 서비스에서 방 생성 (DB INSERT)
     * 2. create.html로 redirect (생성 완료 + 공유링크 표시)
     *
     * @param request 폼 데이터 (제목, 시작일, 종료일)
     */
    @PostMapping("/room/create")
    public String createRoom(@ModelAttribute RoomCreateRequest request) {
        Room room = roomService.createRoom(request);
        // redirect: 방 생성 후 새로고침해도 중복 생성 방지 (PRG 패턴)
        return "redirect:/room/created/" + room.getRoomCode();
    }

    /**
     * GET /room/created/{roomCode}
     * 방 생성 완료 페이지 - 공유 링크 표시
     *
     * @param roomCode 생성된 방의 UUID
     * @param model    뷰에 전달할 데이터
     */
    @GetMapping("/room/created/{roomCode}")
    public String createdRoom(@PathVariable String roomCode, Model model) {
        Room room = roomService.findByRoomCode(roomCode);
        model.addAttribute("room", room);
        // 공유링크 전달 (프론트에서 클립보드 복사 버튼에 사용)
        model.addAttribute("shareLink", "/room/" + roomCode);
        return "create";  // templates/create.html
    }

    /**
     * GET /room/{roomCode}
     * 공유 링크로 접속 시 달력 페이지 표시
     * 닉네임 입력 모달 포함
     *
     * @param roomCode 공유 URL의 UUID
     * @param model    뷰에 전달할 데이터
     */
    @GetMapping("/room/{roomCode}")
    public String roomPage(@PathVariable String roomCode, Model model) {
        Room room = roomService.findByRoomCode(roomCode);
        model.addAttribute("room", room);
        return "room";  // templates/room.html
    }
}