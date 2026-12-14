-- ============================================================
-- 가상의 편의점 점포관리 시스템 (실습용, 실제 회사 테이블과 무관)
-- H2(Oracle 모드)와 Oracle Database 23ai/26ai Free 양쪽에서 그대로 실행된다.
-- 실무 관례:
--   - 테이블 접두사 TB_, 코드 컬럼 접미사 _CD, 이름 _NM, 일자 _YMD(CHAR 8), 여부 _YN(CHAR 1)
--   - 모든 테이블에 감사 컬럼 REG_ID, REG_DT, UPD_ID, UPD_DT
--   - 삭제는 DELETE 대신 USE_YN = 'N' (소프트 삭제)
-- ============================================================

DROP TABLE IF EXISTS tb_sale;
DROP TABLE IF EXISTS tb_order_item;
DROP TABLE IF EXISTS tb_order;
DROP TABLE IF EXISTS tb_goods;
DROP TABLE IF EXISTS tb_store;
DROP TABLE IF EXISTS tb_common_code;
DROP SEQUENCE IF EXISTS seq_order_no;

-- 공통코드: 콤보박스·코드명 표시용. (그룹코드, 코드) 가 PK
CREATE TABLE tb_common_code (
    group_cd   VARCHAR2(20)  NOT NULL,
    code       VARCHAR2(20)  NOT NULL,
    code_nm    VARCHAR2(100) NOT NULL,
    sort_ord   NUMBER(3)     DEFAULT 0 NOT NULL,
    use_yn     CHAR(1)       DEFAULT 'Y' NOT NULL,
    reg_id     VARCHAR2(20)  NOT NULL,
    reg_dt     DATE          DEFAULT SYSDATE NOT NULL,
    upd_id     VARCHAR2(20),
    upd_dt     DATE,
    CONSTRAINT pk_common_code PRIMARY KEY (group_cd, code)
);
COMMENT ON TABLE tb_common_code IS '공통코드';

-- 점포
CREATE TABLE tb_store (
    store_cd       VARCHAR2(10)  NOT NULL,
    store_nm       VARCHAR2(100) NOT NULL,
    store_type_cd  VARCHAR2(20)  NOT NULL,      -- 공통코드 STORE_TYPE (DIRECT 직영 / FRANCHISE 가맹)
    region_cd      VARCHAR2(20)  NOT NULL,      -- 공통코드 REGION
    owner_nm       VARCHAR2(50),                -- 경영주명 (직영점은 NULL)
    tel_no         VARCHAR2(20),
    open_ymd       CHAR(8)       NOT NULL,      -- 개점일 YYYYMMDD
    use_yn         CHAR(1)       DEFAULT 'Y' NOT NULL,
    reg_id         VARCHAR2(20)  NOT NULL,
    reg_dt         DATE          DEFAULT SYSDATE NOT NULL,
    upd_id         VARCHAR2(20),
    upd_dt         DATE,
    CONSTRAINT pk_store PRIMARY KEY (store_cd)
);
COMMENT ON TABLE tb_store IS '점포';

-- 상품
CREATE TABLE tb_goods (
    goods_cd      VARCHAR2(10)  NOT NULL,
    goods_nm      VARCHAR2(100) NOT NULL,
    category_cd   VARCHAR2(20)  NOT NULL,       -- 공통코드 GOODS_CAT
    unit_price    NUMBER(10)    NOT NULL,
    use_yn        CHAR(1)       DEFAULT 'Y' NOT NULL,
    reg_id        VARCHAR2(20)  NOT NULL,
    reg_dt        DATE          DEFAULT SYSDATE NOT NULL,
    upd_id        VARCHAR2(20),
    upd_dt        DATE,
    CONSTRAINT pk_goods PRIMARY KEY (goods_cd)
);
COMMENT ON TABLE tb_goods IS '상품';

-- 발주 (헤더) : 점포가 본사에 상품을 주문하는 것. 발주번호는 시퀀스로 채번
-- 초기 데이터가 1001~1005 를 쓰므로 새 발주는 2001 부터
CREATE SEQUENCE seq_order_no START WITH 2001 INCREMENT BY 1;

CREATE TABLE tb_order (
    order_no        NUMBER(10)    NOT NULL,
    store_cd        VARCHAR2(10)  NOT NULL,
    order_ymd       CHAR(8)       NOT NULL,
    order_stat_cd   VARCHAR2(20)  NOT NULL,     -- 공통코드 ORDER_STAT (REQ 요청 / CONF 확정 / CNCL 취소)
    total_amt       NUMBER(12)    DEFAULT 0 NOT NULL,
    remark          VARCHAR2(200),
    reg_id          VARCHAR2(20)  NOT NULL,
    reg_dt          DATE          DEFAULT SYSDATE NOT NULL,
    upd_id          VARCHAR2(20),
    upd_dt          DATE,
    CONSTRAINT pk_order PRIMARY KEY (order_no),
    CONSTRAINT fk_order_store FOREIGN KEY (store_cd) REFERENCES tb_store (store_cd)
);
COMMENT ON TABLE tb_order IS '발주';

-- 발주 상세 : (발주번호, 순번) 이 PK. 순번은 1부터
CREATE TABLE tb_order_item (
    order_no     NUMBER(10)    NOT NULL,
    item_seq     NUMBER(5)     NOT NULL,
    goods_cd     VARCHAR2(10)  NOT NULL,
    order_qty    NUMBER(5)     NOT NULL,
    unit_price   NUMBER(10)    NOT NULL,
    order_amt    NUMBER(12)    NOT NULL,
    reg_id       VARCHAR2(20)  NOT NULL,
    reg_dt       DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_order_item PRIMARY KEY (order_no, item_seq),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_no) REFERENCES tb_order (order_no),
    CONSTRAINT fk_order_item_goods FOREIGN KEY (goods_cd) REFERENCES tb_goods (goods_cd)
);
COMMENT ON TABLE tb_order_item IS '발주 상세';

-- 일자별 상품 매출 (배치가 POS 데이터를 집계해서 넣었다고 가정)
CREATE TABLE tb_sale (
    sale_ymd    CHAR(8)       NOT NULL,
    store_cd    VARCHAR2(10)  NOT NULL,
    goods_cd    VARCHAR2(10)  NOT NULL,
    sale_qty    NUMBER(7)     NOT NULL,
    sale_amt    NUMBER(12)    NOT NULL,
    reg_id      VARCHAR2(20)  NOT NULL,
    reg_dt      DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_sale PRIMARY KEY (sale_ymd, store_cd, goods_cd)
);
COMMENT ON TABLE tb_sale IS '일자별 상품 매출';
