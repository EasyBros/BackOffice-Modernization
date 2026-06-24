# Phase 1: Characterization Tests Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build test infrastructure and 13 characterization tests that freeze the current behavior of placeOrder, applyCoupon cycle, requestReturn, processReturn cycle, and runSettlement.

**Architecture:** Spring TestContext loads the existing applicationContext.xml with H2 in-memory DB. Tests are @Transactional (auto-rollback) for isolation. Service methods are called directly — no HTTP layer.

**Tech Stack:** JUnit 4.13.2, Spring Test 3.2.18.RELEASE, Hamcrest 1.3, H2 (existing), iBATIS (existing)

## Global Constraints

- Java 1.8 source/target
- Spring 3.2.18.RELEASE (must match existing framework version exactly)
- No new runtime dependencies — test scope only
- All expected values derived from code + data.sql (not guessed)
- No mocking — full integration through iBATIS + H2

---

### Task 1: Test Infrastructure + OrderPlaceTest

**Files:**
- Modify: `pom.xml` (add test dependencies)
- Create: `src/test/java/com/shopmall/base/AbstractIntegrationTest.java`
- Create: `src/test/java/com/shopmall/characterization/OrderPlaceTest.java`

**Interfaces:**
- Consumes: `OrderService.placeOrder(Map)`, `ProductDao.findOptionById(long)`, `MemberDao.findById(long)`
- Produces: `AbstractIntegrationTest` base class with `placeAliceOrder()` helper (used by Tasks 3-5)

- [ ] **Step 1: Add test dependencies to pom.xml**

Add inside `<dependencies>`:

```xml
<dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>4.13.2</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-test</artifactId>
    <version>3.2.18.RELEASE</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.hamcrest</groupId>
    <artifactId>hamcrest-all</artifactId>
    <version>1.3</version>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 2: Create AbstractIntegrationTest**

```java
package com.shopmall.base;

import com.shopmall.service.OrderService;
import com.shopmall.dao.MemberDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.dao.CouponDao;
import com.shopmall.common.util.DateUtil;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
@Transactional
public abstract class AbstractIntegrationTest {

    @Autowired protected OrderService orderService;
    @Autowired protected MemberDao memberDao;
    @Autowired protected ProductDao productDao;
    @Autowired protected CouponDao couponDao;

    protected Map<String, Object> placeAliceOrder() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L));
        param.put("usePoint", Integer.valueOf(1000));
        param.put("zipcode", "123456");
        param.put("address", "Seoul Test Address");
        param.put("payMethod", "CARD");
        Object result = orderService.placeOrder(param);
        return (Map<String, Object>) result;
    }
}
```

- [ ] **Step 3: Create OrderPlaceTest**

```java
package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.common.util.DateUtil;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

public class OrderPlaceTest extends AbstractIntegrationTest {

    @Test
    public void placeOrder_alice_withCouponAndPoint() {
        Map<String, Object> order = placeAliceOrder();

        assertNotNull(order);
        assertEquals(28500, ((Number) order.get("amountDue")).intValue());
        assertEquals(2500, ((Number) order.get("shippingFee")).intValue());
        assertEquals(2728, ((Number) order.get("vat")).intValue());

        // stock: 100 -> 98
        Map<String, Object> opt = productDao.findOptionById(1L);
        assertEquals(98, ((Number) opt.get("STOCK_QTY")).intValue());

        // member point: 10000 - 1000 + 1560 = 10560
        Map<String, Object> member = memberDao.findById(1L);
        assertEquals(10560, ((Number) member.get("POINT")).intValue());

        // coupon marked used
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", DateUtil.today());
        Map<String, Object> coupon = couponDao.findApplicableCoupon(cp);
        assertNull("coupon should be marked used", coupon);
    }

    @Test
    public void placeOrder_insufficientStock_returnsNegative() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(3L)); // Blue Switch, stock=0
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");

        Object result = orderService.placeOrder(param);

        assertTrue(result instanceof Long);
        assertEquals(-1L, ((Long) result).longValue());
    }

    @Test
    public void placeOrder_invalidOption_returnsNegative() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(99999L));
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");

        Object result = orderService.placeOrder(param);

        assertTrue(result instanceof Long);
        assertEquals(-1L, ((Long) result).longValue());
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./mvnw test -pl . -Dtest=OrderPlaceTest -DfailIfNoTests=false`

Expected: 3 tests PASS (green). If any fail, the expected values need correction — re-derive from code.

- [ ] **Step 5: Commit**

```bash
git add pom.xml src/test/
git commit -m "feat: add test infrastructure and OrderPlaceTest (3 characterization tests)

Establishes Phase 1 test foundation:
- pom.xml: junit 4.13.2, spring-test 3.2.18, hamcrest
- AbstractIntegrationTest: Spring context + H2 + @Transactional base
- OrderPlaceTest: pins placeOrder behavior (happy path, stock=0, invalid option)"
```

---

### Task 2: CouponCycleTest

**Files:**
- Create: `src/test/java/com/shopmall/characterization/CouponCycleTest.java`

**Interfaces:**
- Consumes: `AbstractIntegrationTest` (from Task 1), `OrderService.placeOrder(Map)`
- Produces: (nothing — leaf task)

- [ ] **Step 1: Create CouponCycleTest**

```java
package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.common.util.DateUtil;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CouponCycleTest extends AbstractIntegrationTest {

    @Test
    public void applyCoupon_rateCoupon_discounts3000() {
        // alice, option 1 qty=2, WELCOME10 coupon, no point
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L)); // WELCOME10, type=R, val=10
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // totalPrice=30000, discount=3000, usePoint=0, gradeDiscount=0(coupon blocks grade)
        // payAmount=30000-3000-0-0=27000, shipping=2500, amountDue=29500
        assertNotNull(order);
        assertEquals(29500, ((Number) order.get("amountDue")).intValue());

        // coupon marked used
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", DateUtil.today());
        assertNull("coupon should be used", couponDao.findApplicableCoupon(cp));
    }

    @Test
    public void applyCoupon_expiredCoupon_discountsZero() {
        // alice, option 1 qty=2, EXPIRED coupon (id=3, expire=20200101)
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(3L)); // EXPIRED, expire=20200101
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // discount=0 (expired), couponId!=null so gradeDiscount=0
        // payAmount=30000-0-0-0=30000, shipping=2500, amountDue=32500
        assertNotNull(order);
        assertEquals(32500, ((Number) order.get("amountDue")).intValue());

        // expired coupon should NOT be marked used
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(3L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", "20190101"); // use date before expiry to check if coupon still exists
        Map<String, Object> coupon = couponDao.findApplicableCoupon(cp);
        assertNotNull("expired coupon should not be marked used", coupon);
    }

    @Test
    public void applyCoupon_soldOutProduct_discountsZero() {
        // alice, option 21 (product 4 SOLD_OUT, stock=5) qty=1, WELCOME10 coupon
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(21L)); // Refurbished, product_id=4, SOLD_OUT, stock=5
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L)); // WELCOME10
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // promoStockEligible=false -> discount=0, coupon NOT marked used
        // totalPrice=120000, discount=0, couponId!=null -> gradeDiscount=0
        // payAmount=120000, shipping: 120000>=50000 -> FREE, amountDue=120000
        assertNotNull(order);
        assertEquals(120000, ((Number) order.get("amountDue")).intValue());

        // stock NOT deducted (SOLD_OUT product skipped by reserveStock)
        Map<String, Object> opt = productDao.findOptionById(21L);
        assertEquals(5, ((Number) opt.get("STOCK_QTY")).intValue());

        // coupon NOT marked used (promoEligible=false -> applyCoupons not called)
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(120000));
        cp.put("today", DateUtil.today());
        assertNotNull("coupon should NOT be used", couponDao.findApplicableCoupon(cp));
    }
}
```

- [ ] **Step 2: Run tests**

Run: `./mvnw test -pl . -Dtest=CouponCycleTest -DfailIfNoTests=false`

Expected: 3 tests PASS.

- [ ] **Step 3: Commit**

```bash
git add src/test/java/com/shopmall/characterization/CouponCycleTest.java
git commit -m "feat: add CouponCycleTest (3 characterization tests)

Pins OrderBiz<->InventoryBiz coupon cycle behavior:
- rate coupon discount=3000 via cycle callback
- expired coupon -> discount=0, coupon not marked
- SOLD_OUT product -> promoStockEligible=false -> discount=0"
```

---

### Task 3: ReturnRequestTest

**Files:**
- Create: `src/test/java/com/shopmall/characterization/ReturnRequestTest.java`

**Interfaces:**
- Consumes: `AbstractIntegrationTest.placeAliceOrder()` (from Task 1), `ReturnService.requestReturn(Map)`
- Produces: (nothing — leaf task)

- [ ] **Step 1: Create ReturnRequestTest**

```java
package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ReturnRequestTest extends AbstractIntegrationTest {

    @Autowired private ReturnService returnService;

    @Test
    public void requestReturn_eligible_fullRefund() {
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(orderId));
        param.put("reason", "changed mind");

        Map<String, Object> result = returnService.requestReturn(param);

        assertNotNull(result);
        assertNull("should not be rejected", result.get("rejected"));
        assertEquals(28500, ((Number) result.get("refundAmount")).intValue());
        assertEquals(Boolean.TRUE, result.get("restockApplied"));
        assertNotNull(result.get("returnId"));

        // stock restored: 98 -> 100
        Map<String, Object> opt = productDao.findOptionById(1L);
        assertEquals(100, ((Number) opt.get("STOCK_QTY")).intValue());
    }

    @Test
    public void requestReturn_alreadyReturned_rejected() {
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        // first return succeeds
        Map<String, Object> param1 = new HashMap<String, Object>();
        param1.put("orderId", Long.valueOf(orderId));
        param1.put("reason", "first return");
        Map<String, Object> first = returnService.requestReturn(param1);
        assertNull("first return should succeed", first.get("rejected"));

        // second return rejected (status is now 5 = RETURNED -> ALREADY_RETURNED)
        Map<String, Object> param2 = new HashMap<String, Object>();
        param2.put("orderId", Long.valueOf(orderId));
        param2.put("reason", "duplicate attempt");
        Map<String, Object> second = returnService.requestReturn(param2);

        assertNotNull(second);
        assertEquals(Boolean.TRUE, second.get("rejected"));
    }

    @Test
    public void requestReturn_orderNotFound_rejected() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(99999L));
        param.put("reason", "nonexistent");

        Map<String, Object> result = returnService.requestReturn(param);

        assertNotNull(result);
        assertEquals(Boolean.TRUE, result.get("rejected"));
        assertEquals("order not found", result.get("reason"));
    }
}
```

- [ ] **Step 2: Run tests**

Run: `./mvnw test -pl . -Dtest=ReturnRequestTest -DfailIfNoTests=false`

Expected: 3 tests PASS.

- [ ] **Step 3: Commit**

```bash
git add src/test/java/com/shopmall/characterization/ReturnRequestTest.java
git commit -m "feat: add ReturnRequestTest (3 characterization tests)

Pins return/refund behavior:
- eligible order -> full refund 28500, stock restored
- already returned -> REJECTED (status=5 -> ALREADY_RETURNED)
- nonexistent order -> REJECTED"
```

---

### Task 4: ReturnCycleTest

**Files:**
- Create: `src/test/java/com/shopmall/characterization/ReturnCycleTest.java`

**Interfaces:**
- Consumes: `AbstractIntegrationTest.placeAliceOrder()` (from Task 1), `ReturnService.requestReturn(Map)`, `OrderService.placeOrder(Map)`
- Produces: (nothing — leaf task)

- [ ] **Step 1: Create ReturnCycleTest**

```java
package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ReturnCycleTest extends AbstractIntegrationTest {

    @Autowired private ReturnService returnService;

    @Test
    public void processReturn_onSaleProduct_restockApplied() {
        // place order with ON_SALE product (option 1, product 1)
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        // verify stock was deducted
        Map<String, Object> optBefore = productDao.findOptionById(1L);
        assertEquals(98, ((Number) optBefore.get("STOCK_QTY")).intValue());

        // return it
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(orderId));
        param.put("reason", "test restock");
        Map<String, Object> result = returnService.requestReturn(param);

        // restockApplied=true, stock restored
        assertEquals(Boolean.TRUE, result.get("restockApplied"));
        Map<String, Object> optAfter = productDao.findOptionById(1L);
        assertEquals(100, ((Number) optAfter.get("STOCK_QTY")).intValue());
    }

    @Test
    public void processReturn_soldOutProduct_noRestock() {
        // place order with SOLD_OUT product (option 21, product 4)
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(21L)); // Refurbished, product_id=4, SOLD_OUT, stock=5
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);
        assertNotNull(order);
        long orderId = ((Number) order.get("orderId")).longValue();

        // stock NOT deducted for SOLD_OUT (reserveStock skips)
        Map<String, Object> optBefore = productDao.findOptionById(21L);
        assertEquals(5, ((Number) optBefore.get("STOCK_QTY")).intValue());

        // return it
        Map<String, Object> retParam = new HashMap<String, Object>();
        retParam.put("orderId", Long.valueOf(orderId));
        retParam.put("reason", "test no restock");
        Map<String, Object> result = returnService.requestReturn(retParam);

        // restockApplied=false (product SOLD_OUT -> confirmRestockEligible returns false)
        assertNull("should not be rejected", result.get("rejected"));
        assertEquals(Boolean.FALSE, result.get("restockApplied"));

        // stock unchanged
        Map<String, Object> optAfter = productDao.findOptionById(21L);
        assertEquals(5, ((Number) optAfter.get("STOCK_QTY")).intValue());
    }
}
```

- [ ] **Step 2: Run tests**

Run: `./mvnw test -pl . -Dtest=ReturnCycleTest -DfailIfNoTests=false`

Expected: 2 tests PASS.

- [ ] **Step 3: Commit**

```bash
git add src/test/java/com/shopmall/characterization/ReturnCycleTest.java
git commit -m "feat: add ReturnCycleTest (2 characterization tests)

Pins ReturnBiz<->InventoryBiz reverse cycle:
- ON_SALE product -> restockApplied=true, stock restored
- SOLD_OUT product -> restockApplied=false, stock unchanged"
```

---

### Task 5: SettlementTest

**Files:**
- Create: `src/test/java/com/shopmall/characterization/SettlementTest.java`

**Interfaces:**
- Consumes: `AbstractIntegrationTest.placeAliceOrder()` (from Task 1), `SettlementService.runSettlement(Map)`, `SettlementDao.findSettlements()`
- Produces: (nothing — leaf task)

- [ ] **Step 1: Create SettlementTest**

```java
package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.SettlementService;
import com.shopmall.dao.SettlementDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class SettlementTest extends AbstractIntegrationTest {

    @Autowired private SettlementService settlementService;
    @Autowired private SettlementDao settlementDao;

    @Test
    public void runSettlement_singleSeller_correctAccounting() {
        // setup: one PAID order (alice, option 1 = Acme Corp, rate=8%)
        placeAliceOrder();

        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("fromYmd", "20000101");
        ctx.put("toYmd", "99991231");

        Map<String, Object> result = settlementService.runSettlement(ctx);

        assertNotNull(result);
        assertTrue(((Number) result.get("settlementCount")).intValue() >= 1);
        assertTrue(((Number) result.get("sellerCount")).intValue() >= 1);

        // verify settlement row accounting (Acme Corp, gross=30000, rate=8%)
        // gross from SQL = SUM(qty * unit_price) = 2 * 15000 = 30000
        // commission = 30000 * 8 / 100 = 2400
        // pgFee = 30000 * 25 / 1000 = 750
        // vatWithholding = 2400 * 10 / 100 = 240
        // netPayout = 30000 - 2400 - 750 - 240 = 26610
        List<Map<String, Object>> settlements = settlementDao.findSettlements();
        assertFalse(settlements.isEmpty());

        Map<String, Object> s = settlements.get(0);
        assertEquals(30000, ((Number) s.get("GROSS_SALES")).intValue());
        assertEquals(2400, ((Number) s.get("COMMISSION_AMT")).intValue());
        assertEquals(750, ((Number) s.get("PG_FEE")).intValue());
        assertEquals(240, ((Number) s.get("VAT_WITHHOLDING")).intValue());
        assertEquals(26610, ((Number) s.get("NET_PAYOUT")).intValue());
        assertEquals("PAID", s.get("STATUS"));
    }

    @Test
    public void runSettlement_noOrders_emptyResult() {
        // no placeOrder setup -> no PAID orders exist
        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("fromYmd", "20000101");
        ctx.put("toYmd", "99991231");

        // grossBySeller returns empty (HAVING gross > 0 with no orders)
        // loadSnapshots sets grossRows=[] and orderSnapshots=[]
        // but the code checks: if (grossRows == null || orderSnapshots == null) throw
        // empty list is NOT null, so it proceeds with 0 iterations
        Map<String, Object> result = settlementService.runSettlement(ctx);

        assertNotNull(result);
        assertEquals(0, ((Number) result.get("settlementCount")).intValue());
        assertEquals(0, ((Number) result.get("sellerCount")).intValue());

        List<Map<String, Object>> settlements = settlementDao.findSettlements();
        assertTrue(settlements.isEmpty());
    }
}
```

- [ ] **Step 2: Run tests**

Run: `./mvnw test -pl . -Dtest=SettlementTest -DfailIfNoTests=false`

Expected: 2 tests PASS.

- [ ] **Step 3: Run full test suite**

Run: `./mvnw test`

Expected: All 13 tests PASS. Output shows:
```
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
```

- [ ] **Step 4: Commit**

```bash
git add src/test/java/com/shopmall/characterization/SettlementTest.java
git commit -m "feat: add SettlementTest (2 characterization tests)

Pins settlement accounting pipeline:
- single seller: gross=30000 -> commission=2400, pgFee=750, vatWh=240, net=26610
- no orders: empty result, no settlement rows created

Phase 1 safety net complete: 13 characterization tests covering
placeOrder, coupon cycle, return, return cycle, and settlement."
```
