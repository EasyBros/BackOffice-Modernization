# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 프로젝트 개요

쇼핑몰 백오피스 + 고객 스토어프론트를 단일 WAR로 묶은 **모놀리식 레거시 Java 웹 애플리케이션**. 마켓플레이스 판매자 정산, 야간 배치 잡, 주문·반품·쿠폰·포인트·리뷰·Q&A 등 전체 이커머스 도메인을 하나의 컨텍스트에서 처리한다.

## 기술 스택 (현재 상태 — 노후도 평가)

| 구성요소 | 버전 | 상태 |
|---------|------|------|
| Java | 1.8 (소스/타겟) | **EOL** (2022 공식 지원 종료) |
| Spring Framework | 3.2.18.RELEASE | **EOL** (Spring 4.3도 2020 EOL, 현재 6.x) |
| 퍼시스턴스 | Apache iBATIS 2.3.4 (SqlMaps) | **죽은 프로젝트** (MyBatis 3로 대체된 지 15년) |
| DB | H2 1.4.200 인메모리 (PostgreSQL 호환 모드) | 개발용; 실서비스 DB 없음 |
| 커넥션 풀 | Commons DBCP 1.4 | **EOL** (DBCP2/HikariCP로 대체) |
| 로깅 | Log4j 1.2.17 | **EOL + CVE** (Log4j2 또는 Logback으로 대체) |
| JSON | Jackson 2.9.10.8 | **보안 패치 필요** (현재 2.17+) |
| 뷰 | JSP + JSTL | 레거시; 현대적 대안 다수 |
| 서블릿 | 3.0 | 레거시 (현재 6.0/Jakarta) |
| 빌드 | Maven 3.8.8 (wrapper) | 현행 |
| 내장 서버 | tomcat7-maven-plugin 2.2 | 레거시 (Tomcat 7 EOL) |

## 빌드 / 실행 / 테스트

```bash
# 빌드 (WAR 생성)
./mvnw clean package

# 개발 서버 실행 (http://localhost:8080)
./mvnw tomcat7:run

# 테스트 — 존재하지 않음
# src/test 디렉터리 자체가 없다. 자동화된 테스트는 0건.
```

## 아키텍처 현재 상태

### 계층 구조

```
web (Controller)  →  service (impl)  →  dao (impl → iBATIS SqlMap XML)
                         ↕
                  biz (비즈니스 컴포넌트)
                         ↕
                  batch (야간 잡)
```

**진입점:**
- `web.xml` → `ContextLoaderListener` (applicationContext.xml) + `DispatcherServlet` (dispatcher-servlet.xml)
- ROOT 컨텍스트: service, biz, dao, batch, common 스캔
- Servlet 컨텍스트: web 패키지 스캔

### 패키지 (com.shopmall)

| 패키지 | 역할 |
|--------|------|
| `web` | Spring MVC 컨트롤러 (JSP 뷰 + `@ResponseBody` JSON) |
| `service` / `service.impl` | 트랜잭션 경계 (AOP advice) |
| `biz` | 도메인 로직 — Service와 상호 순환 의존 |
| `dao` / `dao.impl` | iBATIS SqlMapClient 래퍼 |
| `batch` | Spring `task:scheduled` 기반 야간 잡 (03:00–04:15 cron) |
| `pg` | MockPaymentGateway (PG 연동 목) |
| `common` | Constants, ShopConfig (싱글톤 properties), 유틸리티 |
| `vo` | ProductVO, ProductOptionVO (유일한 타입드 VO) |

### 주요 구조적 문제점

1. **순환 의존**: `OrderBiz ↔ InventoryBiz ↔ ReturnBiz`, `OrderBiz → OrderService → OrderBiz` (back-edge). 쿠폰 할인 계산이 이 순환을 통해서만 작동함.
2. **타입 부재**: 거의 모든 데이터가 `Map<String, Object>`로 전달. 컴파일 타임 안전성 없음.
3. **God Service**: `OrderServiceImpl.placeOrder`와 `SettlementServiceImpl.runSettlement`가 각각 수백 줄의 인라인 비즈니스 로직.
4. **매직 값 산재**: 상태 코드, 비율, 문자열이 Constants + 인라인 리터럴에 흩어져 있음.
5. **날짜를 VARCHAR(8)로 저장**: `yyyyMMdd` 문자열, 타임존 정보 없음.
6. **Controller → DAO 직접 접근**: `OrderController`가 `ProductDao`를 직접 호출.
7. **보안 미비**: `AuthController`의 인증이 의도적으로 패스워드 미검증 (mock auth).
8. **`UnsafeMemoryUtil`**: `sun.misc.Unsafe` 직접 사용 (Java 9+ 비호환).

### 데이터 모델

H2 인메모리 DB. 시작 시 `schema.sql` → `data.sql` 순서로 초기화.
- 시드 데이터: 상품 16건, 옵션 21건, 회원 3명, 쿠폰 3건, 판매자 7개, 관리자 2명
- 런타임에만 생성되는 테이블: orders, order_item, return_request, product_review, product_qna, settlement 등

### 배치 잡 (야간 03:00–04:15)

`batch-context.xml`에서 `task:scheduled`로 등록. 서버 기동 직후에는 절대 실행되지 않음 (cron 시각 때문).

## 테스트 현황

**자동화된 테스트: 0건. `src/test` 디렉터리 없음. 테스트 의존성(JUnit 등) pom.xml에 미선언.**

커버리지: 0%. 어떤 리팩터링이든 현재 동작을 보장하는 안전망이 전무하다.

## 작업 지침

### 테스트 규율

이 코드베이스에는 안전망이 없다. 따라서:

1. **리팩터링 전에는 반드시 특성화 테스트(characterization test)를 먼저 작성한다.** 현재 동작을 있는 그대로 캡처하는 테스트를 만들고, 그 테스트가 통과한 상태에서만 코드를 변경한다.
   - 기대값은 소스 코드의 로직과 `data.sql` 시드 데이터에서 직접 도출한다.
   - 숫자(기대 합계, 할인액 등)를 이 문서에 하드코딩하지 않는다 — 코드와 시드를 읽고 계산하라.
2. **진정으로 새로운 기능에는 TDD를 적용한다.** 실패하는 테스트를 먼저 작성 → 구현 → 통과 확인.
3. 테스트 인프라 구축 시 `spring-test` + JUnit 4(Java 8 호환)로 시작. `ApplicationContext`를 로드하는 통합 테스트로 iBATIS + H2 인메모리 환경 그대로 활용.

### 일반 작업 규칙

- 순환 의존을 추가하지 않는다.
- `Map<String, Object>` 기반 흐름을 건드릴 때는 기존 키 이름을 함부로 변경하지 않는다 (SqlMap XML과 암묵적으로 바인딩됨).
- batch 잡은 서버 기동 직후 실행되지 않으므로, 기동 직후 상태를 "baseline"으로 간주한다.

## 현대화 로드맵

활성 순서 계획. 각 단계는 종료 조건을 충족한 뒤에만 다음으로 진행한다. 단계를 건너뛰거나 동시에 진행하지 않는다.

### Phase 1 — 동작 기반 안전망 구축 + 내부 결합도 저감

**목적:** 리팩터링 가능한 상태를 만든다. 현재 동작을 고정하는 테스트를 확보하고, 가장 위험한 구조적 결합을 완화한다.

**작업 범위 (Phase 1 진입 시 코드를 보고 구체화):**
- 테스트 인프라 구축 (pom.xml에 test 의존성 추가, src/test 구조 생성)
- 핵심 비즈니스 흐름(주문, 반품, 정산)에 대한 특성화 테스트
- 순환 의존 해소 또는 완화
- Controller→DAO 직접 호출 제거

**종료 조건:**
- [ ] 주요 비즈니스 흐름(주문 생성, 반품, 정산)을 커버하는 통합 테스트가 존재하며 green
- [ ] `OrderBiz ↔ InventoryBiz ↔ ReturnBiz` 순환 의존이 단방향으로 정리됨
- [ ] Controller가 DAO를 직접 호출하지 않음

### Phase 2 — 런타임 및 의존성 현대화

**전제조건:** Phase 1 종료 조건 모두 충족 = true

**목적:** 보안 취약점 제거 및 현대적 런타임으로 전환.

**작업 범위 (Phase 2 진입 시 코드를 보고 구체화):**
- Java 버전 업그레이드
- Spring Framework 업그레이드 (3.2 → 현대 버전)
- iBATIS 2 → MyBatis 3 (또는 Spring Data) 마이그레이션
- Log4j 1.x → SLF4J + Logback (또는 Log4j2)
- DBCP 1.4 → HikariCP
- Jackson 업그레이드
- `UnsafeMemoryUtil` 제거
- `Map<String, Object>` → 타입드 DTO 전환 (점진적)

**종료 조건:**
- [ ] EOL 의존성이 모두 현행 지원 버전으로 교체됨
- [ ] Phase 1에서 작성한 모든 테스트가 새 런타임에서 green
- [ ] 알려진 CVE(Log4j 1.x, Jackson 2.9)가 해소됨

### Phase 3 — 서비스 분해 + AWS 배포

**전제조건:** Phase 1 + Phase 2 종료 조건 모두 충족 = true

**목적:** 모놀리스를 독립 배포 가능한 서비스로 분해하고 클라우드에 배포한다.

**작업 범위 (Phase 3 진입 시 코드를 보고 구체화):**
- 서비스 경계 식별 및 추출
- 데이터베이스 분리
- API 경계 정의
- 컨테이너화
- AWS 배포 (목표 런타임은 해당 시점의 코드 상태를 보고 결정)
- 인메모리 H2 → 실서비스 데이터베이스 전환

**종료 조건:**
- [ ] 각 서비스가 독립적으로 빌드·배포·스케일 가능
- [ ] 서비스 간 통신이 정의된 API 계약을 통해 이루어짐
- [ ] AWS 인프라에서 운영 가능한 상태

**참고:** 현재 내부 도메인(order, catalog, settlement, batch 등)은 향후 서비스 경계에 대한 *가설*일 뿐이다. 실제 분해 경계는 Phase 3 진입 시점에 코드와 데이터 결합도를 분석하여 결정한다.

## 진행 상태 추적

현재 진행 중인 단계와 상세 진척 상황은 이 문서에 기록하지 않는다.
→ **[docs/modernization-status.md](docs/modernization-status.md)** 파일이 현재 상태를 소유한다.
