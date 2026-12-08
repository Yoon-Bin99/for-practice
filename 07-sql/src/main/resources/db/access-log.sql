-- =====================================================================
--  5장(튜닝) 전용: 접속 로그 10만 건
--  인덱스는 PK 말고는 일부러 하나도 만들지 않았습니다.
-- =====================================================================
CREATE TABLE access_log (
    log_id       NUMBER(10)    PRIMARY KEY,
    member_id    NUMBER(10)    NOT NULL,
    url          VARCHAR2(50)  NOT NULL,
    status_code  NUMBER(3)     NOT NULL,
    accessed_at  TIMESTAMP     NOT NULL
);

-- SYSTEM_RANGE(1, N): 1부터 N까지 숫자를 행으로 만들어 주는 H2 함수 (대량 테스트 데이터 생성용)
INSERT INTO access_log
SELECT X,
       MOD(X * 7, 1000) + 1,                                        -- 회원 1 ~ 1000
       '/books/' || MOD(X, 50),
       CASE WHEN MOD(X, 97) = 0 THEN 500 ELSE 200 END,
       DATEADD('SECOND', X * 13, TIMESTAMP '2026-01-01 00:00:00')   -- 13초 간격 (약 15일치)
FROM SYSTEM_RANGE(1, 100000);
