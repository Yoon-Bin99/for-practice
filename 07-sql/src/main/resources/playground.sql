-- =====================================================================
--  자유 연습장 (PlaygroundMain 실행)
--  여기에 SQL 을 마음대로 적고 실행해 보세요. 채점하지 않습니다.
--  문장은 세미콜론(;)으로 구분합니다.
--
--  테이블: member, category, book, orders, order_item, review, book_stats, access_log(10만 건)
-- =====================================================================

SELECT * FROM member;

SELECT * FROM book ORDER BY book_id;

SELECT * FROM orders WHERE ROWNUM <= 5;

SELECT COUNT(*) AS log_count FROM access_log;
