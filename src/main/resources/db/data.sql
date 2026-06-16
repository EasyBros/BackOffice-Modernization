INSERT INTO product (name, category, price, seller_name, status) VALUES
 ('Wireless Mouse','ELECTRONICS',15000,'Acme Corp','ON_SALE'),
 ('Mechanical Keyboard','ELECTRONICS',89000,'Acme Corp','ON_SALE'),
 ('USB-C Cable','ACCESSORY',5000,'Cable Co','ON_SALE'),
 ('Old Monitor','ELECTRONICS',120000,'Acme Corp','SOLD_OUT'),
 ('Laptop Stand','ACCESSORY',32000,'Deskwork','ON_SALE'),
 ('HD Webcam','ELECTRONICS',45000,'Acme Corp','ON_SALE'),
 ('Noise-Cancelling Headset','ELECTRONICS',159000,'SoundLab','ON_SALE'),
 ('USB Hub 7-Port','ACCESSORY',28000,'Cable Co','ON_SALE'),
 ('Office Chair','HOME',210000,'Deskwork','ON_SALE'),
 ('LED Desk Lamp','HOME',38000,'Deskwork','ON_SALE'),
 ('Cotton T-Shirt','FASHION',19000,'Wearwell','ON_SALE'),
 ('Running Shoes','SPORTS',89000,'FleetFoot','ON_SALE'),
 ('Yoga Mat','SPORTS',34000,'FleetFoot','ON_SALE'),
 ('Stainless Tumbler','HOME',22000,'Wearwell','ON_SALE'),
 ('Programming Java (Book)','BOOKS',42000,'TechPress','ON_SALE'),
 ('Vintage Film Camera','ELECTRONICS',350000,'SoundLab','SOLD_OUT');

INSERT INTO product_option (product_id, option_name, extra_price, stock_qty) VALUES
 (1,'Standard',0,100),
 (2,'Brown Switch',0,50),
 (2,'Blue Switch',5000,0),
 (3,'1m',0,200),
 (3,'2m',1000,200),
 (4,'27inch',0,0),
 (5,'Aluminum',0,80),
 (6,'1080p',0,60),
 (7,'Black',0,40),
 (7,'White',0,25),
 (8,'Standard',0,150),
 (9,'Mesh / Black',0,30),
 (10,'Warm White',0,90),
 (11,'M',0,120),
 (11,'L',0,110),
 (12,'265mm',0,45),
 (13,'6mm',0,70),
 (14,'500ml',0,200),
 (15,'Paperback',0,300),
 (16,'35mm',0,0),
 (4,'Refurbished',0,5);

INSERT INTO member (login_id, name, grade, point) VALUES
 ('alice','Alice','A',10000),
 ('bob','Bob','B',500),
 ('carol','Carol','C',0);

INSERT INTO coupon (code, discount_type, discount_val, min_order, expire_date, used_yn) VALUES
 ('WELCOME10','R',10,10000,'20991231','N'),
 ('SAVE5000','F',5000,50000,'20991231','N'),
 ('EXPIRED','F',3000,0,'20200101','N');

-- Phase 3: admin back-office seed accounts (neutral/fictional). Separate INSERT; touches NO other table.
-- password is stored but never checked (insecure-by-design). Does NOT move products=14 / order totals / search.
INSERT INTO admin_user (login_id, password, name, role, created_at) VALUES
 ('admin','admin','Site Admin','ADMIN','20260101'),
 ('staff1','staff1','Staff One','STAFF','20260101');

-- Phase 4: marketplace sellers (neutral/fictional). Names match the existing product.seller_name strings
-- VERBATIM so the schema.sql startup backfill resolves every product's seller_id. Touches NO other table; does
-- NOT move products=14 / order totals / search 1/3/1. commission_rate / bank_account / biz_reg_no are invented
-- placeholder values. settlement / settlement_line stay EMPTY (on-demand; created only by /admin/settlement run).
INSERT INTO seller (name, commission_rate, bank_account, biz_reg_no, created_at) VALUES
 ('Acme Corp', 8, '0000-11-222222', '111-22-33333','20260101'),
 ('Cable Co', 10, '0000-11-222223', '111-22-33334','20260101'),
 ('Deskwork', 7, '0000-11-222224', '111-22-33335','20260101'),
 ('SoundLab', 12, '0000-11-222225', '111-22-33336','20260101'),
 ('Wearwell', 9, '0000-11-222226', '111-22-33337','20260101'),
 ('FleetFoot', 11, '0000-11-222227', '111-22-33338','20260101'),
 ('TechPress', 6, '0000-11-222228', '111-22-33339','20260101');

-- Phase 4: startup backfill of product.seller_id by seller_name. MUST run here at the tail of data.sql (NOT in
-- schema.sql): jdbc:initialize-database runs ALL of schema.sql BEFORE data.sql, and BOTH the product INSERT
-- (top of this file) and the seller INSERT (just above) live in data.sql -- so this UPDATE only matches once both
-- tables are populated. Resolves each product's seller_id by matching seller_name verbatim. Sellerless rows stay
-- NULL; NO product row is dropped (it is an UPDATE of an additive column, not a filtering SELECT) -> products=14 /
-- search 1/3/1 / 16-row visibility untouched. Settlement aggregation + checkout commission-weave now read a real
-- seller_id instead of NULL.
UPDATE product SET seller_id = (SELECT s.seller_id FROM seller s WHERE s.name = product.seller_name);
