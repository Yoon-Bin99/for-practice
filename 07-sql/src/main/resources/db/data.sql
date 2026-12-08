-- =====================================================================
--  실습용 데이터 (가격, 날짜, 재고 등은 실습을 위해 임의로 정한 값입니다)
-- =====================================================================

-- 회원 12명 (11, 12번은 주문 이력이 없음 / 8번은 취소 주문만 있음)
INSERT INTO member VALUES (1,  '김민준', 'minjun@example.com',  '010-1111-0001', 'VIP',    '서울', DATE '2024-01-15', NULL);
INSERT INTO member VALUES (2,  '이서연', 'seoyeon@example.com', NULL,            'GOLD',   '부산', DATE '2024-03-02', 1);
INSERT INTO member VALUES (3,  '박도윤', 'doyoon@example.com',  '010-1111-0003', 'SILVER', '서울', DATE '2024-05-20', 1);
INSERT INTO member VALUES (4,  '최지우', 'jiwoo@example.com',   '010-1111-0004', 'BRONZE', '대전', DATE '2024-07-11', NULL);
INSERT INTO member VALUES (5,  '정하은', 'haeun@example.com',   NULL,            'GOLD',   '서울', DATE '2024-09-03', 2);
INSERT INTO member VALUES (6,  '강시우', 'siwoo@example.com',   '010-1111-0006', 'SILVER', '대전', DATE '2025-01-08', NULL);
INSERT INTO member VALUES (7,  '조유나', 'yuna@example.com',    '010-1111-0007', 'BRONZE', '부산', DATE '2025-02-14', 5);
INSERT INTO member VALUES (8,  '윤지호', 'jiho@example.com',    NULL,            'BRONZE', '서울', DATE '2025-04-01', NULL);
INSERT INTO member VALUES (9,  '장수아', 'sua@example.com',     '010-1111-0009', 'VIP',    '인천', DATE '2025-06-30', 1);
INSERT INTO member VALUES (10, '임준서', 'junseo@example.com',  '010-1111-0010', 'SILVER', '대전', DATE '2025-08-19', 6);
INSERT INTO member VALUES (11, '한예린', 'yerin@example.com',   NULL,            'BRONZE', '인천', DATE '2025-11-02', NULL);
INSERT INTO member VALUES (12, '오태민', 'taemin@example.com',  '010-1111-0012', 'BRONZE', '서울', DATE '2026-01-20', 3);

-- 카테고리 8개 (8번 '여행'은 책이 없음)
INSERT INTO category VALUES (1, 'IT/컴퓨터',    NULL);
INSERT INTO category VALUES (2, '프로그래밍',   1);
INSERT INTO category VALUES (3, '데이터베이스', 1);
INSERT INTO category VALUES (4, '소설',         NULL);
INSERT INTO category VALUES (5, '한국소설',     4);
INSERT INTO category VALUES (6, '외국소설',     4);
INSERT INTO category VALUES (7, '자기계발',     NULL);
INSERT INTO category VALUES (8, '여행',         NULL);

-- 도서 15권 (11, 15번은 한 번도 주문되지 않음 / 재고 0 인 책 있음)
INSERT INTO book VALUES (1,  '자바의 정석',          '남궁성',       2, 30000, 12, DATE '2016-01-27');
INSERT INTO book VALUES (2,  '이펙티브 자바',        '조슈아 블로크', 2, 36000,  5, DATE '2018-11-01');
INSERT INTO book VALUES (3,  '클린 코드',            '로버트 마틴',   2, 33000,  0, DATE '2013-12-24');
INSERT INTO book VALUES (4,  'Real MySQL 8.0',       '백은빈',       3, 40000,  7, DATE '2021-09-08');
INSERT INTO book VALUES (5,  '친절한 SQL 튜닝',      '조시형',       3, 38000,  3, DATE '2018-04-10');
INSERT INTO book VALUES (6,  'SQL 레벨업',           '미크',         3, 28000,  9, DATE '2016-10-31');
INSERT INTO book VALUES (7,  '아몬드',               '손원평',       5, 12000, 20, DATE '2017-03-31');
INSERT INTO book VALUES (8,  '불편한 편의점',        '김호연',       5, 14000, 15, DATE '2021-04-20');
INSERT INTO book VALUES (9,  '채식주의자',           '한강',         5, 13000, 30, DATE '2007-10-30');
INSERT INTO book VALUES (10, '데미안',               '헤르만 헤세',   6,  9000, 25, DATE '2000-12-20');
INSERT INTO book VALUES (11, '1984',                 '조지 오웰',     6, 10000,  0, DATE '2003-06-30');
INSERT INTO book VALUES (12, '어린 왕자',            '생텍쥐페리',    6,  8000, 40, DATE '2015-09-01');
INSERT INTO book VALUES (13, '아주 작은 습관의 힘',  '제임스 클리어', 7, 16000, 11, DATE '2019-02-26');
INSERT INTO book VALUES (14, '역행자',               '자청',         7, 17000,  6, DATE '2022-05-30');
INSERT INTO book VALUES (15, '원씽',                 '게리 켈러',     7, 14000,  0, DATE '2013-08-30');

-- 주문 24건 (2025-09 ~ 2026-02)
INSERT INTO orders VALUES (1,  1,  DATE '2025-09-03', 'DELIVERED', 'WELCOME10');
INSERT INTO orders VALUES (2,  2,  DATE '2025-09-10', 'DELIVERED', NULL);
INSERT INTO orders VALUES (3,  3,  DATE '2025-09-15', 'CANCELED',  NULL);
INSERT INTO orders VALUES (4,  1,  DATE '2025-09-28', 'DELIVERED', NULL);
INSERT INTO orders VALUES (5,  5,  DATE '2025-10-02', 'DELIVERED', 'SAVE5000');
INSERT INTO orders VALUES (6,  4,  DATE '2025-10-11', 'DELIVERED', NULL);
INSERT INTO orders VALUES (7,  2,  DATE '2025-10-19', 'DELIVERED', NULL);
INSERT INTO orders VALUES (8,  9,  DATE '2025-10-25', 'DELIVERED', 'WELCOME10');
INSERT INTO orders VALUES (9,  1,  DATE '2025-11-05', 'DELIVERED', NULL);
INSERT INTO orders VALUES (10, 6,  DATE '2025-11-09', 'CANCELED',  NULL);
INSERT INTO orders VALUES (11, 7,  DATE '2025-11-17', 'DELIVERED', NULL);
INSERT INTO orders VALUES (12, 3,  DATE '2025-11-23', 'DELIVERED', 'SAVE5000');
INSERT INTO orders VALUES (13, 9,  DATE '2025-11-30', 'DELIVERED', NULL);
INSERT INTO orders VALUES (14, 5,  DATE '2025-12-04', 'DELIVERED', NULL);
INSERT INTO orders VALUES (15, 1,  DATE '2025-12-12', 'DELIVERED', NULL);
INSERT INTO orders VALUES (16, 10, DATE '2025-12-20', 'DELIVERED', NULL);
INSERT INTO orders VALUES (17, 2,  DATE '2025-12-24', 'DELIVERED', 'XMAS2025');
INSERT INTO orders VALUES (18, 8,  DATE '2025-12-30', 'CANCELED',  NULL);
INSERT INTO orders VALUES (19, 9,  DATE '2026-01-06', 'DELIVERED', NULL);
INSERT INTO orders VALUES (20, 6,  DATE '2026-01-15', 'SHIPPED',   NULL);
INSERT INTO orders VALUES (21, 1,  DATE '2026-01-22', 'SHIPPED',   NULL);
INSERT INTO orders VALUES (22, 3,  DATE '2026-02-01', 'PAID',      NULL);
INSERT INTO orders VALUES (23, 10, DATE '2026-02-03', 'PAID',      NULL);
INSERT INTO orders VALUES (24, 5,  DATE '2026-02-05', 'PAID',      NULL);

-- 주문 상품 35건
INSERT INTO order_item VALUES (1,  1,  1,  1, 30000);
INSERT INTO order_item VALUES (2,  1,  4,  1, 40000);
INSERT INTO order_item VALUES (3,  2,  7,  2, 12000);
INSERT INTO order_item VALUES (4,  3,  2,  1, 36000);
INSERT INTO order_item VALUES (5,  4,  5,  1, 38000);
INSERT INTO order_item VALUES (6,  4,  6,  1, 28000);
INSERT INTO order_item VALUES (7,  5,  8,  1, 14000);
INSERT INTO order_item VALUES (8,  5,  9,  1, 13000);
INSERT INTO order_item VALUES (9,  6,  12, 3,  8000);
INSERT INTO order_item VALUES (10, 7,  1,  1, 30000);
INSERT INTO order_item VALUES (11, 7,  13, 1, 16000);
INSERT INTO order_item VALUES (12, 8,  4,  1, 40000);
INSERT INTO order_item VALUES (13, 8,  5,  1, 38000);
INSERT INTO order_item VALUES (14, 8,  2,  1, 36000);
INSERT INTO order_item VALUES (15, 9,  14, 2, 17000);
INSERT INTO order_item VALUES (16, 10, 3,  1, 33000);
INSERT INTO order_item VALUES (17, 11, 10, 2,  9000);
INSERT INTO order_item VALUES (18, 12, 7,  1, 12000);
INSERT INTO order_item VALUES (19, 12, 8,  1, 14000);
INSERT INTO order_item VALUES (20, 13, 1,  1, 30000);
INSERT INTO order_item VALUES (21, 13, 6,  2, 28000);
INSERT INTO order_item VALUES (22, 14, 13, 1, 16000);
INSERT INTO order_item VALUES (23, 15, 2,  1, 36000);
INSERT INTO order_item VALUES (24, 15, 3,  1, 33000);
INSERT INTO order_item VALUES (25, 16, 9,  1, 13000);
INSERT INTO order_item VALUES (26, 17, 12, 2,  8000);
INSERT INTO order_item VALUES (27, 17, 10, 1,  9000);
INSERT INTO order_item VALUES (28, 18, 14, 1, 17000);
INSERT INTO order_item VALUES (29, 19, 5,  1, 38000);
INSERT INTO order_item VALUES (30, 19, 4,  1, 40000);
INSERT INTO order_item VALUES (31, 20, 7,  1, 12000);
INSERT INTO order_item VALUES (32, 21, 1,  2, 30000);
INSERT INTO order_item VALUES (33, 22, 8,  1, 14000);
INSERT INTO order_item VALUES (34, 23, 13, 2, 16000);
INSERT INTO order_item VALUES (35, 24, 6,  1, 28000);

-- 리뷰 14건
INSERT INTO review VALUES (1,  1,  1,  5, DATE '2025-09-10');
INSERT INTO review VALUES (2,  4,  1,  4, DATE '2025-09-12');
INSERT INTO review VALUES (3,  7,  2,  5, DATE '2025-09-20');
INSERT INTO review VALUES (4,  5,  1,  5, DATE '2025-10-05');
INSERT INTO review VALUES (5,  8,  5,  4, DATE '2025-10-08');
INSERT INTO review VALUES (6,  12, 4,  3, DATE '2025-10-20');
INSERT INTO review VALUES (7,  1,  2,  4, DATE '2025-10-25');
INSERT INTO review VALUES (8,  4,  9,  5, DATE '2025-11-01');
INSERT INTO review VALUES (9,  2,  9,  4, DATE '2025-11-02');
INSERT INTO review VALUES (10, 10, 7,  2, DATE '2025-11-25');
INSERT INTO review VALUES (11, 6,  9,  4, DATE '2025-12-05');
INSERT INTO review VALUES (12, 13, 5,  5, DATE '2025-12-10');
INSERT INTO review VALUES (13, 2,  1,  5, DATE '2025-12-20');
INSERT INTO review VALUES (14, 9,  10, 3, DATE '2025-12-28');

-- 도서별 판매 통계 (예전에 집계해 둔 값. MERGE 문제에서 최신 값으로 갱신)
INSERT INTO book_stats VALUES (1, 3, DATE '2025-12-31');
INSERT INTO book_stats VALUES (4, 2, DATE '2025-12-31');
INSERT INTO book_stats VALUES (7, 3, DATE '2025-12-31');
