package com.orange.dto.request;

import lombok.*;
import java.time.LocalDate;

/**
 * ScheduleSaveRequest (요청 DTO)
 * - 참여자가 달력에서 날짜를 클릭할 때 AJAX로 전송되는 데이터
 * - JSON 형태로 요청을 받으므로 @RequestBody와 함께 사용
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleSaveRequest {
	
    private String nickname; //참여자 닉네임
    private LocalDate date; //클릭한 날짜
    private boolean available; // 가능 여부 (true: 가능, false: 불가능) 클릭할 때마다 토글되어 현재 상태가 전송됨
}