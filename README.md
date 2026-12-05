# 🍊 Orange
회원가입 없이 공유 링크로 날짜를 취합하는 일정 조율 웹 서비스입니다.
>  개발 기간: [2026.07 ~ 2026.08]
>  인원 / 역할: [1인 / 기획, 백엔드, 화면]
  
<!--![image](doc/images/orange_1.png) ![image](doc/images/orange.png)-->
<img src="doc/images/orange_1.png" width="400" alt="대체 텍스트"><img src="doc/images/orange.png" width="360" alt="대체 텍스트">

****'우리, 못 만난 지 얼마나 오랜 지... 어? Orange!'****          
한 해가 지날수록 점점 친구들과의 약속잡기가 어려워지는 요즘입니다. '나 그때 시간이 안돼' , '이번달은 아마 안될 것 같은데' , '그냥 다음번에 보자'. 카톡대화창에는 흩어진 약속만 존재합니다. 

그래서 도대체 언제 시간돼??

Orange는 이 문제에서 출발했습니다. 링크 하나만 공유하면 회원가입 없이 각자 가능한 날짜와 불가능한 날짜를 달력에 표시하고, 모두가 맞는 날을 한눈에 확인할 수 있도록 간단하고 쉬운 일정 조율을 목표로 기획했습니다.
> 개발 과정에서 AI(Claude)를 활용해 코드 초안 작성, 디버깅, 개념 학습에 도움을 받았고, 구현 내용은 직접 이해하고 수정했습니다.

## 주요 기능

- **방 생성 / 공유 링크**: 모임 이름과 날짜 범위를 입력하면 8자리 공유 코드가 발급됨
- **닉네임 참여**: 회원가입 없이 링크 접속 후 닉네임만 입력
- **달력 선택**: 클릭 또는 드래그로 가능 / 불가능 / 미선택 전환, AJAX로 즉시 저장
- **내 응답 복원**: 같은 닉네임으로 재접속하면 이전 선택을 불러옴
- **결과 집계**: 날짜별 가능 / 불가능 인원 표시, 5초 폴링으로 갱신

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Backend | Java 17, Spring Boot 3.2.5, Spring Data JPA |
| Database | MySQL 8.0 |
| View | Thymeleaf, Vanilla JavaScript |
| Build | Maven |

## 구조

```
com.orange
├── controller   요청 / 응답 (RoomController, ScheduleController)
├── service      비즈니스 로직 (RoomService, ScheduleService)
├── repository   JPA 인터페이스
├── entity       Room, Schedule
└── dto          request / response
```

### ERD

```
room (1) ────< (N) schedule

room      : room_id(PK), room_code(UNIQUE), title, start_date, end_date, expire_at, created_at
schedule  : schedule_id(PK), room_id(FK), nickname, date, available
            UNIQUE(room_id, nickname, date)
```

### API

| 기능 | 메서드 | URL |
|---|---|---|
| 방 생성 | POST | `/room/create` |
| 방 조회 | GET | `/room/{roomCode}` |
| 일정 저장 | POST | `/api/room/{roomCode}/schedule` |
| 일정 삭제 | DELETE | `/api/room/{roomCode}/schedule` |
| 내 응답 조회 | GET | `/api/room/{roomCode}/schedule/{nickname}` |
| 결과 집계 | GET | `/api/room/{roomCode}/result` |

## 핵심 설계 결정

**1. 복합 UNIQUE와 upsert**
같은 사람이 같은 날짜를 반복 클릭해도 중복 행이 쌓이지 않도록 `(room_id, nickname, date)`에 UNIQUE 제약을 걸고, 저장은 조회 후 있으면 UPDATE(더티체킹), 없으면 INSERT 합니다.

**2. 공유 코드**
UUID 앞 8자리를 사용해 URL을 짧게 했고, `room_code`에 UNIQUE를 걸었습니다.

**3. 결과 집계**
방의 스케줄을 조회해 서버(Java Stream `groupingBy`)에서 날짜별 인원수를 집계하고, 응답이 없는 날짜는 0으로 채워 내려줍니다. 방당 데이터가 수백 건 수준이라 이 방식으로 충분하다고 판단했습니다.

## 한계와 개선 계획

- 공유 코드 충돌 시 재발급 로직 추가 (현재는 UNIQUE 제약으로만 방어)
- 동시 요청 시 UNIQUE 위반 예외를 잡아 update로 전환
- 만료된 방(`expire_at`) 자동 삭제 스케줄러
- 폴링을 SSE로 전환 검토
- 닉네임만으로 구분하므로 타인 이름으로 덮어쓰기 가능 → 서버 발급 토큰 쿠키로 검증
- 드래그 시 날짜 수만큼 요청이 가므로 batch API로 개선

<!--## 실행 방법

1. MySQL에 DB 생성

```sql
CREATE DATABASE orangedb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. `src/main/resources/application-example.properties`를 복사해 `application.properties`로 만들고 DB 계정 정보를 입력

3. 실행

```bash
./mvnw spring-boot:run
```
-->
4. 브라우저에서 `http://localhost:8081` 접속

## 트러블슈팅

| 문제 | 원인 | 해결 |
|---|---|---|
| 한글 저장 시 `Incorrect string value` | DB 인코딩이 utf8mb4가 아님 | DB를 utf8mb4로 생성, JDBC URL에 `characterEncoding=UTF-8` 추가 |
| `submitNickname is not defined` | `<head>`에서 JS를 로드해 함수 정의 전에 호출됨 | `<script>`를 `</body>` 직전으로 이동 |
| 빌드 실패 | 존재하지 않는 Spring Boot 버전과 잘못된 의존성 | Spring Boot 3.2.5, `spring-boot-starter-web`으로 교체 |
