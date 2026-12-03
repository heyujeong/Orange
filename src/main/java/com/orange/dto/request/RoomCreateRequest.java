package com.orange.dto.request;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/**
 * RoomCreateRequest (요청 DTO)
 * - 방 생성 폼에서 전달되는 데이터를 받는 객체
 * - Entity 직접 노출 대신 DTO를 사용해 보안/유연성 확보
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomCreateRequest {
    private String title; //방제
    @DateTimeFormat(pattern = "yyyy-MM-dd") //@DateTimeFormat: HTML input[type=date] 형식(yyyy-MM-dd)을 LocalDate로 변환
    private LocalDate startDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
}