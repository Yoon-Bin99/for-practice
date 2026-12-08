-- =====================================================================
--  온라인 서점 실습용 테이블 (H2 Oracle 호환 모드)
--  모든 문제는 이 테이블과 data.sql 의 데이터를 사용합니다.
-- =====================================================================

-- 회원
CREATE TABLE member (
    member_id    NUMBER(10)    PRIMARY KEY,
    name         VARCHAR2(50)  NOT NULL,
    email        VARCHAR2(100) NOT NULL UNIQUE,
    phone        VARCHAR2(20),                       -- NULL 가능 (미등록)
    grade        VARCHAR2(10)  NOT NULL,             -- BRONZE, SILVER, GOLD, VIP
    city         VARCHAR2(20)  NOT NULL,
    joined_at    DATE          NOT NULL,
    referrer_id  NUMBER(10)    REFERENCES member (member_id)   -- 추천인 (같은 테이블의 회원)
);

-- 카테고리 (상위 카테고리를 parent_id 로 가리키는 계층 구조)
CREATE TABLE category (
    category_id  NUMBER(10)    PRIMARY KEY,
    name         VARCHAR2(50)  NOT NULL,
    parent_id    NUMBER(10)    REFERENCES category (category_id)
);

-- 도서
CREATE TABLE book (
    book_id       NUMBER(10)    PRIMARY KEY,
    title         VARCHAR2(100) NOT NULL,
    author        VARCHAR2(50)  NOT NULL,
    category_id   NUMBER(10)    NOT NULL REFERENCES category (category_id),
    price         NUMBER(10)    NOT NULL,
    stock         NUMBER(5)     NOT NULL,
    published_at  DATE          NOT NULL
);

-- 주문
CREATE TABLE orders (
    order_id     NUMBER(10)    PRIMARY KEY,
    member_id    NUMBER(10)    NOT NULL REFERENCES member (member_id),
    order_date   DATE          NOT NULL,
    status       VARCHAR2(10)  NOT NULL,             -- PAID, SHIPPED, DELIVERED, CANCELED
    coupon_code  VARCHAR2(20)                        -- NULL 가능 (쿠폰 미사용)
);

-- 주문 상품 (주문 1건에 여러 권)
CREATE TABLE order_item (
    order_item_id  NUMBER(10)  PRIMARY KEY,
    order_id       NUMBER(10)  NOT NULL REFERENCES orders (order_id),
    book_id        NUMBER(10)  NOT NULL REFERENCES book (book_id),
    quantity       NUMBER(5)   NOT NULL,
    unit_price     NUMBER(10)  NOT NULL               -- 주문 당시 1권 가격
);

-- 리뷰
CREATE TABLE review (
    review_id   NUMBER(10)  PRIMARY KEY,
    book_id     NUMBER(10)  NOT NULL REFERENCES book (book_id),
    member_id   NUMBER(10)  NOT NULL REFERENCES member (member_id),
    rating      NUMBER(1)   NOT NULL,                -- 1 ~ 5
    created_at  DATE        NOT NULL
);

-- 도서별 판매 통계 (MERGE 실습용)
CREATE TABLE book_stats (
    book_id         NUMBER(10)  PRIMARY KEY REFERENCES book (book_id),
    total_quantity  NUMBER(10)  NOT NULL,
    updated_at      DATE        NOT NULL
);
