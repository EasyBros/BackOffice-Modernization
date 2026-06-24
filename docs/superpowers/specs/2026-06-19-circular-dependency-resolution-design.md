# Phase 1: Circular Dependency Resolution — OrderBiz ↔ InventoryBiz ↔ ReturnBiz

## Summary

Strategy 패턴으로 InventoryBiz → OrderBiz, InventoryBiz → ReturnBiz 역방향 의존을 제거한다. 콜백 인터페이스 2개를 추출하고, 호출부만 변경. 로직 이동 없음.

## Approach: Strategy (Callback Interface Extraction)

InventoryBiz가 OrderBiz/ReturnBiz를 직접 참조하는 대신, 콜백 인터페이스만 알게 한다. OrderBiz/ReturnBiz가 각각 콜백을 구현하고 자신을 전달.

## Interfaces

```java
package com.shopmall.biz.callback;

public interface PromoHoldCallback {
    void onPromoHoldComplete(Map<String, Object> ctx);
}
```

```java
package com.shopmall.biz.callback;

public interface RestockEligibleCallback {
    void onRestockEligibleComplete(Map<String, Object> ctx);
}
```

## Changes Per File

### InventoryBiz.java
- Remove: `@Autowired private OrderBiz orderBiz`
- Remove: `@Autowired private ReturnBiz returnBiz`
- `flagPromoHold(Map ctx)` → `flagPromoHold(Map ctx, PromoHoldCallback callback)`
  - Line 67: `orderBiz.recomputeAfterHold(ctx)` → `callback.onPromoHoldComplete(ctx)`
- `confirmRestockEligible(Map ctx)` → `confirmRestockEligible(Map ctx, RestockEligibleCallback callback)`
  - Line 118: `returnBiz.recomputeRefundAfterRestock(ctx)` → `callback.onRestockEligibleComplete(ctx)`

### OrderBiz.java
- Implements `PromoHoldCallback`
- `onPromoHoldComplete(ctx)` = existing `recomputeAfterHold(ctx)` (delegate)
- `applyCoupon`: `inventoryBiz.flagPromoHold(ctx)` → `inventoryBiz.flagPromoHold(ctx, this)`

### ReturnBiz.java
- Implements `RestockEligibleCallback`
- `onRestockEligibleComplete(ctx)` = existing `recomputeRefundAfterRestock(ctx)` (delegate)
- `processReturn`: `inventoryBiz.confirmRestockEligible(ctx)` → `inventoryBiz.confirmRestockEligible(ctx, this)`

## Dependency Direction (After)

```
OrderBiz ──→ InventoryBiz ←── ReturnBiz
   │                │
   implements       depends on
   PromoHoldCallback   RestockEligibleCallback
```

No reverse edges. InventoryBiz knows only the interfaces.

## Verification

All 13 characterization tests must remain green. No behavior change.

## Out of Scope

- OrderBiz → OrderService back-edge (loadMemberSnapshot) — separate concern, not part of the 3-class cycle
- SettlementBiz → OrderService back-edge — separate concern
