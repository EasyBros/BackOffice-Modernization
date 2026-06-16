CREATE TABLE product (
    product_id   BIGSERIAL PRIMARY KEY,
    name         VARCHAR(200) NOT NULL,
    category     VARCHAR(50),
    price        INT NOT NULL,
    seller_name  VARCHAR(100),
    status       VARCHAR(20) NOT NULL     -- ON_SALE / SOLD_OUT
);

CREATE TABLE product_option (
    option_id    BIGSERIAL PRIMARY KEY,
    product_id   BIGINT NOT NULL,
    option_name  VARCHAR(100) NOT NULL,   -- e.g. "Black / L"
    extra_price  INT DEFAULT 0,
    stock_qty    INT NOT NULL
);

CREATE TABLE member (
    member_id    BIGSERIAL PRIMARY KEY,
    login_id     VARCHAR(50) NOT NULL,
    name         VARCHAR(100),
    grade        CHAR(1) NOT NULL,        -- A / B / C
    point        INT DEFAULT 0
);

CREATE TABLE orders (
    order_id     BIGSERIAL PRIMARY KEY,
    member_id    BIGINT NOT NULL,
    order_date   VARCHAR(8) NOT NULL,     -- yyyyMMdd
    status       INT NOT NULL,            -- 1=placed 2=paid 3=shipped 4=cancelled 5=RETURNED (5 reachable ONLY via the RMA return flow)
    total_price  INT NOT NULL,            -- amountDue: the actual charged total (payAmount + shipping_fee)
    shipping_fee INT DEFAULT 0,           -- shipping charged on this order (0 only when goods >= FREE_SHIPPING_MIN)
    vat          INT DEFAULT 0,           -- inclusive VAT carve-out of the taxable goods
    pay_method   VARCHAR(20),
    pg_tid       VARCHAR(50),
    approval_no  VARCHAR(50),
    zipcode      VARCHAR(6),
    address      VARCHAR(300)
);

CREATE TABLE order_item (
    order_item_id BIGSERIAL PRIMARY KEY,
    order_id      BIGINT NOT NULL,
    option_id     BIGINT NOT NULL,
    qty           INT NOT NULL,
    unit_price    INT NOT NULL
);

CREATE TABLE coupon (
    coupon_id     BIGSERIAL PRIMARY KEY,
    code          VARCHAR(50) NOT NULL,
    discount_type CHAR(1) NOT NULL,       -- F=fixed amount, R=rate(%)
    discount_val  INT NOT NULL,
    min_order     INT DEFAULT 0,
    expire_date   VARCHAR(8) NOT NULL,    -- yyyyMMdd
    used_yn       CHAR(1) DEFAULT 'N'
);

CREATE TABLE order_audit (
    audit_id    BIGSERIAL PRIMARY KEY,
    member_id   BIGINT,
    order_date  VARCHAR(8) NOT NULL,    -- yyyyMMdd (deliberate date-as-string)
    channel     VARCHAR(20),            -- AUDIT / PUSH
    payload     VARCHAR(2000),
    created_at  VARCHAR(8)
);

-- RMA: return/refund requests. ADDITIVE (no seed rows in data.sql), created ONLY at runtime by
-- ReturnServiceImpl.requestReturn AFTER an order exists -> baseline (products=14, order totals) untouched.
CREATE TABLE return_request (
    return_id       BIGSERIAL PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    member_id       BIGINT,
    request_date    VARCHAR(8) NOT NULL,    -- yyyyMMdd (deliberate date-as-string)
    status          VARCHAR(20),            -- REQUESTED / REFUNDED / REJECTED
    refund_amount   INT,
    restock_yn      CHAR(1) DEFAULT 'N',    -- whether stock was re-added (Y when restock eligible)
    points_reversed INT DEFAULT 0,          -- signed net of (re-credited used points - clawed-back earned points)
    reason          VARCHAR(300),
    created_at      VARCHAR(8)
);

-- Phase 2 (A): product reviews & ratings. ADDITIVE (no seed rows in data.sql), created ONLY at runtime by
-- ReviewServiceImpl.writeReview AFTER a member has a PAID order containing the product -> baseline untouched.
-- Date is the intentional date-as-string VARCHAR(8) yyyyMMdd. No FK; nullable/default columns.
CREATE TABLE product_review (
    review_id    BIGSERIAL PRIMARY KEY,
    product_id   BIGINT NOT NULL,
    member_id    BIGINT,
    rating       INT,                    -- 1..5 (clamped in ReviewServiceImpl)
    title        VARCHAR(200),
    body         VARCHAR(2000),
    verified_yn  CHAR(1) DEFAULT 'N',    -- verified-purchase snapshot at write time ('Y' magic value, C6)
    created_at   VARCHAR(8)              -- yyyyMMdd
);

-- Phase 2 (B): product Q&A / 1:1 inquiry. ADDITIVE (no seed rows), created ONLY at runtime by QnaServiceImpl.
-- answer_body NULL = PENDING, NOT NULL = ANSWERED (decoded by a SQL CASE, C2). secret_yn column only (policy
-- is intentionally simple; no enforcement). Date is the intentional date-as-string VARCHAR(8) yyyyMMdd.
CREATE TABLE product_qna (
    qna_id       BIGSERIAL PRIMARY KEY,
    product_id   BIGINT NOT NULL,
    member_id    BIGINT,
    question     VARCHAR(2000),
    answer_body  VARCHAR(2000),          -- NULL = PENDING, NOT NULL = ANSWERED
    secret_yn    CHAR(1) DEFAULT 'N',
    asked_at     VARCHAR(8),             -- yyyyMMdd
    answered_at  VARCHAR(8)
);

-- Phase 2 (C): thin Member-domain persistence. ALL ADDITIVE (no seed rows), created ONLY at runtime.
-- member_address is a saved-address convenience; placeOrder STILL takes explicit zipcode/address, and a
-- saved address id is NEVER consumed by the 4 baseline order calls -> order baseline untouched.
CREATE TABLE member_address (
    address_id   BIGSERIAL PRIMARY KEY,
    member_id    BIGINT NOT NULL,
    label        VARCHAR(50),            -- "Home" / "Office"
    recipient    VARCHAR(100),
    zipcode      VARCHAR(6),
    address      VARCHAR(300),
    is_default   CHAR(1) DEFAULT 'N',
    created_at   VARCHAR(8)              -- yyyyMMdd
);

-- wishlist: snapshot_price captures product.price at add time; WishlistBiz compares it to the CURRENT price
-- (Biz -> ProductDao) to flag a price drop. ADDITIVE, no seed.
CREATE TABLE wishlist (
    wishlist_id     BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL,
    product_id      BIGINT NOT NULL,
    snapshot_price  INT,                 -- product.price at add time (price-drop comparison)
    created_at      VARCHAR(8)
);

-- recent_view: optional DB persistence of the per-session recentProducts list. Persisted ONLY when a
-- logged-in member views a product detail page. The session list behavior is unchanged. ADDITIVE, no seed.
CREATE TABLE recent_view (
    view_id      BIGSERIAL PRIMARY KEY,
    member_id    BIGINT NOT NULL,
    product_id   BIGINT NOT NULL,
    viewed_at    VARCHAR(8)              -- yyyyMMdd
);

-- Phase 3: admin back-office accounts. ADDITIVE. The member table has no password column, so it cannot be
-- reused for an admin login -> a NEW table. The password column is STORED but DELIBERATELY NOT USED for auth
-- (insecure-by-design, period-authentic mock auth, mirror of AuthController which ignores the password).
-- Seeds 'admin'/'staff1' go in data.sql as a SEPARATE INSERT (neutral/fictional names). Date is the
-- intentional date-as-string VARCHAR(8) yyyyMMdd. No FK; nullable/default columns -> baseline untouched.
CREATE TABLE admin_user (
    admin_id    BIGSERIAL PRIMARY KEY,
    login_id    VARCHAR(50) NOT NULL,
    password    VARCHAR(100),                 -- stored only, NOT used for auth (intentional insecure)
    name        VARCHAR(100),
    role        VARCHAR(20) DEFAULT 'STAFF',  -- ADMIN / STAFF (magic value, C6)
    created_at  VARCHAR(8)                    -- yyyyMMdd
);

-- Phase 4: marketplace seller domain. ADDITIVE. Promotes the denormalized product.seller_name into a real
-- seller table. seller_id is added to product as NULLABLE (backfilled by a seller_name join below) so
-- products=14, search 1/3/1, and the 16 seeded rows' visibility are UNCHANGED (no baseline SELECT lists or
-- filters on seller_id). Seeds 7 neutral/fictional sellers in data.sql whose names match the existing
-- product.seller_name strings verbatim. commission_rate / bank_account / biz_reg_no are invented placeholders.
CREATE TABLE seller (
    seller_id       BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,   -- matches existing product.seller_name strings
    commission_rate INT DEFAULT 0,           -- per-seller percent (fictional)
    bank_account    VARCHAR(40),             -- neutral/fictional
    biz_reg_no      VARCHAR(20),             -- neutral/fictional
    created_at      VARCHAR(8)               -- yyyyMMdd
);

-- ADDITIVE nullable column; no default that filters; NO baseline product SELECT puts seller_id in its column
-- list or WHERE -> products=14 / search 1/3/1 / 16-row visibility untouched. seller_id is consumed ONLY by the
-- settlement aggregation SQL (a LEFT JOIN that cannot drop product rows).
ALTER TABLE product ADD COLUMN seller_id BIGINT;
-- startup backfill of seller_id-by-seller_name lives at the TAIL of data.sql (NOT here): jdbc:initialize-database
-- runs ALL of schema.sql BEFORE data.sql, and BOTH product and seller rows are seeded in data.sql, so the UPDATE
-- must run after both INSERTs have populated. Sellerless rows stay NULL; NO product row is dropped (it is an
-- UPDATE of an additive column, not a filtering SELECT).

-- Phase 4: settlement run header. ADDITIVE, NO seed rows -> a settlement exists ONLY after a runtime
-- POST /admin/settlement/run (on-demand). Baseline POST /orders is untouched. date-as-string VARCHAR(8). No FK.
CREATE TABLE settlement (
    settlement_id    BIGSERIAL PRIMARY KEY,
    seller_id        BIGINT,
    period_from      VARCHAR(8),             -- yyyyMMdd
    period_to        VARCHAR(8),             -- yyyyMMdd
    gross_sales      INT DEFAULT 0,
    commission_amt   INT DEFAULT 0,
    pg_fee           INT DEFAULT 0,
    vat_withholding  INT DEFAULT 0,
    net_payout       INT DEFAULT 0,
    status           VARCHAR(20),            -- COMPUTED / PAID (magic value, C6)
    payout_tid       VARCHAR(50),
    created_at       VARCHAR(8)
);

-- Phase 4: per-order/per-seller settlement line. ADDITIVE, NO seed rows. No FK.
CREATE TABLE settlement_line (
    settlement_line_id BIGSERIAL PRIMARY KEY,
    settlement_id      BIGINT,
    seller_id          BIGINT,
    order_id           BIGINT,
    line_gross         INT DEFAULT 0,
    line_commission    INT DEFAULT 0,
    created_at         VARCHAR(8)
);

-- Phase 5: nightly-batch run log. ADDITIVE, NO seed rows -> empty on fresh boot. A row is written ONLY when a
-- job runs; all crons fire at 03:00-04:15, so NOTHING is logged during the fresh-boot baseline (measured a few
-- seconds after startup). Not in any baseline SELECT -> products=14 / search 1/3/1 / 4 order totals untouched.
-- date-as-string VARCHAR(8). No FK.
CREATE TABLE batch_job_log (
    job_log_id  BIGSERIAL PRIMARY KEY,
    job_name    VARCHAR(50),
    status      VARCHAR(20),            -- OK / ERR (magic value, C6)
    started_at  VARCHAR(8),             -- yyyyMMdd
    detail      VARCHAR(2000)
);

-- Phase 5: PG transaction ledger. ADDITIVE, NO seed -> empty on fresh boot. Recorded by jobs / the PG-reconcile
-- mirror; the daily reconcile LEFT JOINs orders/settlement vs this (subquery/CASE = C2). No FK.
CREATE TABLE pg_transaction (
    pg_tx_id      BIGSERIAL PRIMARY KEY,
    order_id      BIGINT,
    settlement_id BIGINT,
    tx_type       VARCHAR(20),          -- PAY / CANCEL / PAYOUT / RECONCILE (magic value, C6)
    tid           VARCHAR(50),
    amount        INT DEFAULT 0,
    created_at    VARCHAR(8)            -- yyyyMMdd
);

-- Phase 5: inventory stock-movement ledger. ADDITIVE, NO seed -> empty on fresh boot. Recorded by the ERP
-- stock-feed / replenish job (cron 04:15, never on fresh boot) -> stock_qty seeds & products=14 untouched. No FK.
CREATE TABLE stock_movement (
    movement_id   BIGSERIAL PRIMARY KEY,
    option_id     BIGINT,
    qty           INT DEFAULT 0,
    movement_type VARCHAR(20),          -- REPLENISH / DEDUCT (magic value, C6)
    source        VARCHAR(40),          -- e.g. ERP (neutral/fictional)
    created_at    VARCHAR(8)            -- yyyyMMdd
);

-- Phase 5: notification dispatch / dead-letter log. ADDITIVE, NO seed -> empty on fresh boot. Written by the
-- dispatch hub fan-out; the retry job re-sends status='FAILED' rows (-> SENT or DEAD). No FK.
CREATE TABLE notification_log (
    notification_id BIGSERIAL PRIMARY KEY,
    channel         VARCHAR(20),        -- SMS / EMAIL / PUSH (magic value, C6)
    target          VARCHAR(100),
    payload         VARCHAR(2000),
    status          VARCHAR(20),        -- SENT / FAILED / DEAD (magic value, C6)
    retry_cnt       INT DEFAULT 0,
    created_at      VARCHAR(8)          -- yyyyMMdd
);
