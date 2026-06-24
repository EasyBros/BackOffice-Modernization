# 현대화 진행 상태

이 파일은 현대화 로드맵의 현재 단계와 진척 상황을 추적한다.
단계 정의와 순서 규칙은 [CLAUDE.md](../CLAUDE.md)를 참조.

## 현재 상태

**활성 단계:** Phase 1 — 동작 기반 안전망 구축 + 내부 결합도 저감

## Phase 1 — 동작 기반 안전망 구축 + 내부 결합도 저감

| 종료 조건 | 상태 |
|-----------|------|
| 주요 비즈니스 흐름 통합 테스트 존재 및 green | ✅ 13 tests, 0 failures (2026-06-19 확인) |
| 순환 의존 단방향 정리 | ✅ Strategy 패턴 적용, OrderBiz↔InventoryBiz↔ReturnBiz 단방향화 완료 |
| Controller→DAO 직접 호출 제거 | ✅ OrderController/CartController/ProductController/AdminController/MyOrderController 서비스 경유 전환 완료 |

### 작업 이력

- **2026-06-19** — 테스트 인프라 구축 + 13개 특성화 테스트 작성 (PR #1)
  - pom.xml: junit 4.13.2, spring-test 3.2.18, hamcrest 1.3 추가
  - AbstractIntegrationTest 베이스 클래스 (Spring context + H2 + @Transactional)
  - OrderPlaceTest (3건): placeOrder happy path, stock=0, invalid option
  - CouponCycleTest (3건): rate discount, expired, SOLD_OUT
  - ReturnRequestTest (3건): full refund, already returned, not found
  - ReturnCycleTest (2건): ON_SALE restock, SOLD_OUT no-restock
  - SettlementTest (2건): accounting formula, no-orders
  - Branch: `phase1/characterization-tests` → PR #1 open
  - 대기: Java 환경에서 `./mvnw test` 실행하여 green 확인 필요

- **2026-06-19** — 순환 의존 해소 (OrderBiz↔InventoryBiz↔ReturnBiz)
  - Strategy 패턴: PromoHoldCallback, RestockEligibleCallback 인터페이스 추출
  - InventoryBiz에서 OrderBiz/ReturnBiz @Autowired 제거 → 단방향 의존
  - 13/13 tests green 확인
- **2026-06-19** — Controller→DAO 직접 호출 제거
  - OrderController, CartController, ProductController, AdminController, MyOrderController
  - ProductService/OrderService에 위임 메서드 추가
  - 13/13 tests green 확인

### Phase 1 완료 상태

**모든 종료 조건 달성. Phase 2 진입 가능.**

---

## Phase 2 — 런타임 및 의존성 현대화

| 종료 조건 | 상태 |
|-----------|------|
| EOL 의존성 현행 버전 교체 | 대기 (Phase 1 완료 후) |
| 기존 테스트 새 런타임에서 green | 대기 |
| 알려진 CVE 해소 | 대기 |

---

## Phase 3 — 서비스 분해 + AWS 배포

| 종료 조건 | 상태 |
|-----------|------|
| 각 서비스 독립 빌드·배포·스케일 가능 | 대기 (Phase 1+2 완료 후) |
| 서비스 간 정의된 API 계약 | 대기 |
| AWS 인프라 운영 가능 | 대기 |
