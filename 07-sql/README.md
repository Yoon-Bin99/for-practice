# 07-sql · SQL·튜닝·MyBatis 실습

SI/SM 현장에서 매일 쓰는 SQL 을 **문제를 풀고 바로 채점받는 방식**으로 연습합니다.
DB 는 설치가 필요 없는 H2 인메모리 DB 를 **Oracle 호환 모드**로 띄우므로, IntelliJ 에서 Main 만 실행하면 됩니다.

## 진행 방법

1. `src/main/resources/problems/chNN/` 의 문제 파일(`1-1.sql` 등)을 엽니다.
2. 맨 위 주석의 문제와 힌트를 읽고, **맨 아래 빈 곳에 SQL 을 작성**합니다.
3. 해당 장의 `ChNNMain` (예: `ch01_basic/Ch01Main`)을 실행합니다.
4. 콘솔 결과를 확인합니다.

| 표시 | 의미 |
|---|---|
| ✅ | 결과가 정답과 같음 (컬럼 이름·행·순서, 문제에 따라 사용한 문법과 인덱스까지) |
| ❌ | 다름. 기대 결과와 실제 결과, 또는 이유(정렬만 다름, 필요한 문법이 없음, 인덱스를 못 탐 등)를 보여 줍니다 |
| ⏳ | 아직 SQL 을 작성하지 않음 |

- 문제마다 **새 DB** 에서 채점하므로, 앞 문제에서 데이터를 바꾸거나 인덱스를 만들어도 다음 문제에 영향이 없습니다.
- 결과 컬럼 이름도 채점합니다. 문제에 적힌 이름과 다르면 `AS` 로 별칭을 붙이세요.
- 한 파일에 여러 문장을 쓸 때는 세미콜론(`;`)으로 구분합니다. (예: 5장의 `CREATE INDEX ...;`)

## 실습 목록

| 장 | 패키지 / 실행 | 문제 | 핵심 포인트 |
|---|---|---|---|
| 1장 기본 조회 | `ch01_basic/Ch01Main` | 1-1 ~ 1-7 | `WHERE`·`ORDER BY`, `IS NULL`(= NULL 함정), `GROUP BY`·`HAVING`, `LIKE`, `ROUND(AVG())` |
| 2장 조인과 서브쿼리 | `ch02_join/Ch02Main` | 2-1 ~ 2-7 | INNER/LEFT JOIN, `COUNT(*)` vs `COUNT(컬럼)`, 셀프 조인, 3개 테이블 조인, 서브쿼리, `NOT EXISTS`, `CASE` |
| 3장 분석 함수 | `ch03_window/Ch03Main` | 3-1 ~ 3-5 | `ROW_NUMBER`로 그룹별 1등, `RANK`·`DENSE_RANK`, 누적 합 `SUM() OVER`, `LAG`, 페이징 |
| 4장 Oracle 문법 | `ch04_oracle/Ch04Main` | 4-1 ~ 4-5 | `NVL`, `DECODE`, `TO_DATE`·`TO_CHAR`, `ROWNUM` 과 `ORDER BY` 순서 함정, `MERGE` |
| 5장 인덱스와 튜닝 | `ch05_tuning/Ch05Main` | 5-1 ~ 5-3 | 10만 건 로그 테이블, 인덱스 생성, 컬럼을 가공하면 인덱스를 못 타는 이유, 복합 인덱스 컬럼 순서 |
| 6장 MyBatis 동적 SQL | `ch06_mybatis/Ch06Main` | 6-1 ~ 6-4 | `<where>`·`<if>`, `<foreach>` 와 빈 목록, `<choose>`, `#{}` vs `${}`(SQL 인젝션), `<set>` |

총 **31문제** (SQL 27 + MyBatis 4)

### 5장 채점 방식

5장은 결과만이 아니라 **실행 계획(EXPLAIN)** 도 봅니다.

- 테이블 전체를 읽으면(Full Scan) ❌
- 인덱스는 썼지만 처음부터 끝까지 읽기만 하면 ❌ (조건으로 범위를 좁히지 못함)
- 5-3 은 만든 인덱스의 **컬럼 순서**까지 확인합니다.
- 인덱스 전/후 실행 시간을 함께 보여 줍니다. (예: `16.02 ms → 0.073 ms`)

### 6장 진행 방법

6장은 `.sql` 파일이 아니라 `src/main/resources/mapper/BookMapper.xml` 을 채웁니다.

1. 각 문장 안의 `/* TODO 6-N */` 주석을 지우고 빈칸을 채웁니다. 주석이 남아 있으면 ⏳ 입니다.
2. `Ch06Main` 을 실행합니다. 여러 검색 조건으로 호출해 보고, 틀리면 **MyBatis 가 실제로 만든 SQL** 을 보여 줍니다.

```
❌ [6-1] 검색 조건 (<where>, <if>)
    - 카테고리 5 + 13,000원 이하
        실행된 SQL: SELECT book_id, title, price, stock FROM book WHERE AND category_id = ? AND price <= ? ORDER BY book_id
```

`WHERE AND ...`, `IN ()`, `SET price = ?, WHERE ...` 처럼 실무에서 실제로 자주 터지는 동적 SQL 버그를 직접 겪어 보는 것이 목적입니다.

## 실습 데이터 (온라인 서점)

| 테이블 | 내용 |
|---|---|
| `member` | 회원 12명. 추천인(`referrer_id`)이 같은 테이블을 가리킴. 주문이 없는 회원, 취소 주문만 있는 회원 포함 |
| `category` | 카테고리 8개. 상위 카테고리(`parent_id`), 책이 없는 카테고리 포함 |
| `book` | 책 15권. 한 번도 안 팔린 책, 가격이 같은 책 포함 (순위 함수 연습용) |
| `orders` / `order_item` | 2025-09 ~ 2026-02 주문 24건, 주문 상품 35건 |
| `review` | 리뷰 14건 |
| `book_stats` | 책별 판매 통계 (MERGE 연습용) |
| `access_log` | 접속 로그 **10만 건**. PK 말고는 인덱스가 없음 (5장 튜닝용) |

테이블 정의와 데이터는 `src/main/resources/db/` 에 있습니다. 일부러 NULL, 빈 그룹, 동점 같은 **함정 데이터**를 넣어 두었습니다.

## 도구

| 실행 | 용도 |
|---|---|
| `common/PlaygroundMain` | `resources/playground.sql` 에 적은 SQL 을 채점 없이 실행해서 결과를 표로 보여 줍니다. 문제 풀기 전에 데이터를 살펴볼 때 쓰세요 |
| `common/ConsoleMain` | 실습 DB 를 **H2 웹 콘솔**(브라우저)로 엽니다. 테이블 목록을 보고 SQL 을 바로 실행할 수 있습니다 |

## 실제 Oracle 과 다른 점

H2 의 Oracle 모드는 자주 쓰는 문법을 흉내 낼 뿐, Oracle 그 자체는 아닙니다.

- 실행 계획 모양이 다릅니다. Oracle 에서는 `EXPLAIN PLAN FOR ...` 후 `DBMS_XPLAN.DISPLAY` 로 보고, `TABLE ACCESS FULL` / `INDEX RANGE SCAN` 같은 이름으로 나옵니다.
- 옵티마이저 힌트(`/*+ INDEX(...) */`), 함수 기반 인덱스, `CONNECT BY` 계층 쿼리는 이 실습에서 다루지 않습니다.
- Oracle 에서는 빈 문자열(`''`)이 NULL 로 취급됩니다. 실무에서 자주 헷갈리는 부분이니 기억해 두세요.

## 권장 순서

`1장 → 2장 → 3장 → 4장 → 5장 → 6장`

- 1~2장은 SQLD 시험 범위와 거의 같습니다.
- 3~4장은 SM 현업 쿼리(보고서, 통계, 배치)에서 가장 많이 보는 문법입니다.
- 5장을 끝낸 뒤 `02-spring-jpa` 의 N+1 실습을 다시 보면, ORM 이 만든 SQL 을 보는 눈이 달라집니다.

## 더 해 보기

- `ConsoleMain` 으로 웹 콘솔을 열고 `EXPLAIN SELECT ...` 로 5장 문제의 실행 계획을 직접 읽어 보세요.
- 3-5 페이징을 `ROWNUM` 으로도 풀어 보세요. (Oracle 11g 이하 레거시 코드에 많은 3중 서브쿼리 방식)
- 6장 `search` 에 "출간일 기간" 조건을 추가하고, `BookSearchCondition` 에 필드를 넣어 보세요.
- 정답은 저장소에 넣지 않았습니다. 막히면 문제 파일의 힌트와 `PlaygroundMain` 으로 데이터를 먼저 살펴보세요.
