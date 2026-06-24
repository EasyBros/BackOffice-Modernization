# Phase 1: Characterization Test Infrastructure + Safety-Net Tests

## Summary

Phase 1 진입 전, 현재 동작을 고정하는 특성화 테스트를 구축한다. 테스트 인프라(pom.xml 의존성, src/test 구조, 베이스 클래스)를 세팅하고, Safety-Net Plan의 상위 5개 행위(placeOrder, applyCoupon cycle, requestReturn, processReturn cycle, runSettlement)를 커버하는 13개 통합 테스트를 작성한다.

## Approach: Pure Integration Tests

SQL에 비즈니스 로직이 인라인돼 있고 순환의존 cycle이 값을 생산하는 유일한 경로이므로, 전체 스택(Service → Biz → DAO → iBATIS → H2)을 관통하는 통합 테스트만이 "행위 고정"의 의미를 갖는다.

Mock 기반 테스트(Option B)는 SQL 로직을 놓치고, 하이브리드(Option C)는 cycle 전체를 커버하지 못한다.

## Test Infrastructure

### Dependencies (pom.xml, scope=test)

| GroupId | ArtifactId | Version |
|---------|-----------|---------|
| junit | junit | 4.13.2 |
| org.springframework | spring-test | 3.2.18.RELEASE |
| org.hamcrest | hamcrest-all | 1.3 |

### Directory Structure

```
src/test/
├── java/com/shopmall/
│   ├── base/
│   │   └── AbstractIntegrationTest.java
│   └── characterization/
│       ├── OrderPlaceTest.java
│       ├── CouponCycleTest.java
│       ├── ReturnRequestTest.java
│       ├── ReturnCycleTest.java
│       └── SettlementTest.java
└── resources/
    (empty — reuses main applicationContext.xml + H2 config)
```

### AbstractIntegrationTest

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
@Transactional
public abstract class AbstractIntegrationTest {
    // schema.sql + data.sql auto-applied by H2 on context load
    // @Transactional auto-rollback after each test → test isolation
    // Subclasses @Autowired services directly
}
```

Key decisions:
- `@Transactional` + auto-rollback → clean seed state per test
- No DispatcherServlet context needed (service-level invocation)
- ApplicationContext cached across test classes (Spring TestContext default)

### Fixture Helper

`AbstractIntegrationTest` provides `placeAliceOrder()` — creates a PAID order (alice, option 1, qty=2, couponId=1, usePoint=1000) and returns the order Map. Used as setup for return/settlement tests.

## Test Cases (13 total)

### OrderPlaceTest (3 tests)

| Test | Input | Expected |
|------|-------|----------|
| `placeOrder_alice_withCouponAndPoint` | alice, option 1 qty=2, couponId=1, usePoint=1000 | amountDue=28500, stock=98, coupon used_yn='Y', member point=10560 |
| `placeOrder_insufficientStock_returnsNegative` | option 3 (Blue Switch, stock=0) qty=1 | returns Long(-1) |
| `placeOrder_invalidOption_returnsNegative` | optionId=99999 | returns Long(-1) |

### CouponCycleTest (3 tests)

| Test | Input | Expected |
|------|-------|----------|
| `applyCoupon_rateCoupon_discounts3000` | WELCOME10 (id=1), totalPrice=30000, ON_SALE products | discount=3000, coupon marked used |
| `applyCoupon_expiredCoupon_discountsZero` | EXPIRED (id=3, expire=20200101) | discount=0, coupon NOT marked |
| `applyCoupon_soldOutProduct_discountsZero` | option 21 (product 4, SOLD_OUT), WELCOME10 | promoStockEligible=false, discount=0 |

### ReturnRequestTest (3 tests)

| Test | Input | Expected |
|------|-------|----------|
| `requestReturn_eligible_fullRefund` | placeOrder → immediate return | refundAmount=28500, status='REFUNDED', stock restored |
| `requestReturn_alreadyReturned_rejected` | return same order twice | second attempt → REJECTED |
| `requestReturn_orderNotFound_rejected` | orderId=99999 | REJECTED |

### ReturnCycleTest (2 tests)

| Test | Input | Expected |
|------|-------|----------|
| `processReturn_onSaleProduct_restockApplied` | return order with ON_SALE product | restockApplied=true, stock restored to 100 |
| `processReturn_soldOutProduct_noRestock` | return order with SOLD_OUT product | restockApplied=false, stock unchanged |

### SettlementTest (2 tests)

| Test | Input | Expected |
|------|-------|----------|
| `runSettlement_singleSeller_correctAccounting` | one PAID order (Acme Corp, rate=8%, gross=30000) | commission=2400, pgFee=750, vatWh=240, net=26610 |
| `runSettlement_noOrders_emptyResult` | no PAID orders in period | settlementCount=0, no settlement rows |

## Prerequisite Actions (Dependency Chain)

| Test Class | Requires | Setup |
|-----------|----------|-------|
| OrderPlaceTest | (none) | seed data only |
| CouponCycleTest | (none) | seed data only (service called directly via placeOrder param variations) |
| ReturnRequestTest | PAID order | `placeAliceOrder()` in each test |
| ReturnCycleTest | PAID order | `placeAliceOrder()` in each test |
| SettlementTest | PAID order | `placeAliceOrder()` in each test |

## DateUtil.today() Handling

- Return 7-day window: testing immediately after placeOrder → always ELIGIBLE (no mock needed)
- Window-expired test: deferred (requires DateUtil mocking → structural change, out of Phase 1 scope)
- "Already returned" test: call requestReturn twice on same order → second gets ALREADY_RETURNED from SQL CASE

## Assertion Strategy

- DB state verification: use existing DAO query methods (findById, findOrderHeader, etc.)
- Return value verification: direct Map key/value assertEquals
- Stock verification: productDao.findOptionById → check STOCK_QTY
- Point verification: memberDao.findById → check POINT
- Coupon verification: couponDao lookup → check used_yn

## Out of Scope

- HTTP-layer testing (Controller → @ResponseBody)
- DateUtil mocking for window-expired scenario
- Batch job scheduling tests (cron timing)
- Performance/load testing
