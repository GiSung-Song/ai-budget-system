# AI 가계부 

현재 **OpenAI API 활용 카테고리 자동 분류 가계부**입니다.
실제 카드사 API 대신 임의 거래 데이터를 사용해 테스트 하였습니다.

## 기술 스택
- Language: Java 17
- Framework: Spring Boot 3.x
- Database: MySQL, Flyway (DB Migration), Redis (Cache)
- ORM: JPA + QueryDSL
- Authentication: Spring Security + JWT
- Documentation: Swagger UI
- Testing: JUnit 5, Testcontainers
- Build Tool: Gradle
- HTTP Client: WebClient
- Batch: Spring Batch
- Logging: AOP + filebeat + Elasticsearch + kibana

## 주요기능
1. **회원 관리**
    - 회원 CRUD (생성, 조회, 수정, 삭제)
    - JWT 기반 인증/인가 (로그인/로그아웃, 토큰 재발급)
2. **카드 관리**
    - 카드 CRD (생성, 조회, 삭제)
3. **카드 거래 내역 관리**
    - 가짜 카드사 거래 내역 테스트 데이터 삽입 API
    - 가짜 카드사 거래 내역 조회 API
4. **거래 내역 관리**
    - 등록한 카드의 당월 거래 내역을 조회
    - OpenAI API를 활용하여 카테고리 매핑 후 데이터 저장
    - 거래 내역 조회
5. **카테고리별 통계 및 비율 조회**
    - 기간별 거래 내역을 카테고리 기준으로 합산 및 비율 계산
    - `@Cacheable` 적용으로 반복 조회 시 성능 최적화
6. **AI 기반 절약 방법 추천**
    - 카테고리별 통계 결과를 기반으로 OpenAI API 호출
    - JSON 응답을 파싱해 DTO로 변환
    - 카테고리별 맞춤 절약 방법 제공
7. **리포트 배치**
    - 전달과 전전달의 카테고리별 통계 비교 데이터 저장
    - 실패 시 DB에 저장하여 수동 재실행 API
8. **로그 모니터링**
    - AOP + Logback + MDC 기반 JSON 로그
    - Filebeat로 로그 파일 수집 후 Elasticsearch로 전송
    - Kibana 이용하여 로그 분석 및 시각화 (이벤트별 실패 건수 등)

## 테스트
   - **통합테스트**
      - Testcontainers로 실제 DB 환경 시뮬레이션
      - 비즈니스 로직 및 예외 케이스 대부분 검증
   - **E2E 테스트**
      - RestAssured 기반 API 호출 시나리오 검증
      - Happy path 중심으로 실제 서비스 흐름 검증
        - **사용자 플로우**: 회원가입 -> 로그인 -> 카드 등록 -> 거래내역 동기화 및 중복 처리 확인 -> 거래 내역 조회 -> 통계 조회 -> 절약 방법 추천
        - **배치 플로우**: 회원가입 -> 로그인 -> 거래 내역 동기화 -> 배치 수동 실행 -> 알림/리포트 조회
   - **로컬 테스트**:
      - `docker-compose`로 실제 운영 환경과 유사하게 구동
      - 운영 관점에서 중요한 E2E 플로우 검증
      - Postman Collection 링크: [API 테스트 컬렉션](postman/AI-Budget-E2E-TEST.postman_collection.json)

## Kibana 모니터링
### 1. 이벤트별 평균 실행 시간
![Event Duration](docs/event_duration.png)
*설명: 각 이벤트별 평균 실행시간 집계 그래프*

### 2. 이벤트별 성공/실패 비율
![Event Success/Failure](docs/event_success_fail.png)
*설명: 각 이벤트별 성공/실패 비율 파이 차트로 시각화*