package com.orange.dto.response;

import lombok.*;
import java.time.LocalDate;

/**
 * DateResultResponse (응답 DTO)
 * - 결과 페이지에서 날짜별 가능 인원 수를 반환할 때 사용
 * - AJAX 응답으로 JSON 직렬화되어 프론트로 전달됨
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DateResultResponse {
    private LocalDate date; //날짜
    private long availableCount; //가능인원
    private long unavailableCount; //불가능 인원
    private long totalCount; //전체 참여자 수 (availableCount + unavailableCount)
}