# 08-mybatis · 실무 구조로 익히는 MyBatis

가상의 **편의점 점포관리** API 를 Spring Boot + MyBatis 로 만들면서, SI/SM 현장의 MyBatis 프로젝트 구조를 그대로 연습합니다.
`07-sql` 6장이 "동적 SQL 문법" 이었다면, 여기서는 **Controller → Service → Mapper → XML** 계층 전체와 VO·DTO 변환, 트랜잭션까지 다룹니다.

- DB 는 기본으로 **H2 를 Oracle 호환 모드**로 씁니다. 설치 없이 바로 실행됩니다.
- 실제 Oracle 로 돌려 보고 싶으면 아래 [Oracle 로 실행하기](#oracle-로-실행하기) 를 보세요. (Oracle Database Free, 무료)
- 테이블과 데이터는 실습용으로 새로 지은 것이고, 실제 회사 시스템과 관계없습니다.

## 진행 방법

1. 각 장의 빈칸(`TODO x-y`)을 채웁니다. 빈칸은 두 종류입니다.
   - **Mapper XML**: `src/main/resources/mapper/**.xml` 의 `SELECT TODO_1_1 FROM DUAL` 같은 자리표시 SQL 을 지우고 작성
   - **Java**: `throw new UnsupportedOperationException("TODO 4-1 ...")` 을 지우고 작성
2. 그 장의 테스트를 실행합니다. IntelliJ 에서 `src/test/java/.../ChNN...Test` 를 열고 클래스 옆 ▶ 를 누르거나, 터미널에서
   ```
   ./gradlew test --tests '*Ch01*'
   ```
3. 결과를 확인합니다.

| 결과 | 의미 |
|---|---|
| ✅ 통과 | 정답 |
| ❌ 실패 | 작성했지만 틀림. 메시지에 무엇이 다른지 적혀 있습니다 (예: `[폐점한 S0007 은 조회되면 안 됨 (use_yn 조건)]`) |
| ⏳ 건너뜀 | 아직 빈칸. 메시지에 어느 TODO 가 남았는지 나옵니다 (예: `⏳ TODO 2-1 를 아직 작성하지 않았습니다`) |

- 테스트마다 트랜잭션이 롤백되어서, 앞 테스트에서 넣거나 지운 데이터가 다음 테스트에 영향을 주지 않습니다.
- `logging.level.com.study.store: debug` 로 두어서 **MyBatis 가 실제로 실행한 SQL 과 바인딩 값**이 콘솔에 찍힙니다. 틀렸을 때 먼저 이걸 보세요.
  ```
  ==>  Preparing: SELECT ... FROM tb_store s ... WHERE s.store_nm LIKE '%' || ? || '%' AND s.use_yn = 'Y' ORDER BY s.store_cd OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
  ==> Parameters: 유성(String), 0(Integer), 100(Integer)
  ```
- 다 풀고 나면 `StoreApplication` 을 실행하고 `http/practice.http` 의 요청을 ▶ 로 보내 보세요. 화면 대신 API 로 같은 흐름을 확인할 수 있습니다.

## 먼저 읽어 둘 완성 예제

| 파일 | 볼 것 |
|---|---|
| `code/` 전체 + `mapper/code/CodeMapper.xml` | 가장 단순한 Controller → Service → Mapper → XML 한 바퀴. namespace 와 id 가 인터페이스와 연결되는 방식 |
| `mapper/goods/GoodsMapper.xml` | `<sql>` + `<include>` 로 컬럼 목록 재사용, `<foreach>` 로 IN 목록 만들기 |
| `StoreController.updateStore` | DTO → VO 변환, 수정자를 헤더에서 채우는 방식 (4-4 의 참고 예제) |
| `common/` | 공통 응답(`ApiResponse`), 페이징 응답, 업무 예외(`BizException` + `ErrorCode`), 전역 예외 처리, 공통 부모 컨트롤러 |

## 실습 목록

| 장 | 빈칸 위치 | TODO | 핵심 포인트 |
|---|---|---|---|
| 1장 기본 조회와 매핑 | `StoreMapper.xml` | 1-1 ~ 1-2 | `resultType` 과 camelCase 자동 매핑, 결과 없으면 null, 공통코드 LEFT JOIN 과 ON 절 조건 |
| 2장 동적 검색과 페이징 | `StoreMapper.xml` | 2-1 ~ 2-3 | `<sql>` 조각 + `<include>` 로 목록·건수 조건 공유, `<where>`·`<if>`·`<choose>`, null 과 빈 문자열, `OFFSET ... FETCH` 페이징 |
| 3장 등록·수정·삭제 | `StoreMapper.xml` | 3-1 ~ 3-3 | null 파라미터와 `jdbc-type-for-null`, 감사 컬럼, `<set>` 으로 보낸 항목만 수정, `<foreach>` 소프트 삭제, 반환값(바뀐 행 수) |
| 4장 계층 구조 | `StoreController`, `StoreService` | 4-1 ~ 4-4 | 요청 DTO → VO 변환과 입력 정리(trim·빈 값), 목록+건수 → 페이징 응답, 중복을 업무 오류(E409)로, 등록자는 서버가 채운다 |
| 5장 1:N 조회 | `OrderMapper.xml` | 5-1 ~ 5-2 | `resultMap` 의 `<id>`·`<result>`·`<collection>`, 조인 결과 여러 행을 객체 하나로 묶기 |
| 6장 채번·일괄 등록·트랜잭션 | `OrderMapper.xml`, `OrderService` | 6-1 ~ 6-3 | 시퀀스 + `<selectKey>`, `<foreach>` 일괄 INSERT, `@Transactional` 이 없으면 헤더만 남는 반쪽 데이터 |
| 7장 통계와 안전한 정렬 | `SalesMapper.xml` | 7-1 ~ 7-3 | GROUP BY 집계, LEFT JOIN + NVL + `RANK() OVER`, ORDER BY 에 `${}` 대신 `<choose>` (SQL 인젝션) |

총 **20문제** (Mapper XML 15 + Java 5), 채점 테스트 39개

### 권장 순서

1장 → 2장 → 3장 → 4장 순서로 풀어야 합니다. 4장 API 테스트는 2·3장 SQL 을 그대로 씁니다.
5·6·7장은 4장 이후 아무 순서로 풀어도 됩니다. (6-3 은 1-1, 5장, 6-1, 6-2 를 씁니다)

## 프로젝트 구조

실무 프로젝트에서 흔히 보는 "업무별 패키지 + 계층별 하위 패키지" 구조입니다.

```
com.study.store
├── common/        ApiResponse, PageResponse, BizException, ErrorCode, GlobalExceptionHandler, BaseRestController, BaseVO
├── code/          [예제] 공통코드 (여러 화면이 같이 쓰는 업무 공통)
├── goods/         [예제] 상품
├── store/         점포   ← 1~4장
│   ├── controller/   StoreController      요청 DTO → VO, ApiResponse 로 감싸기
│   ├── service/      StoreService         업무 규칙, 트랜잭션, VO → 응답 DTO
│   ├── mapper/       StoreMapper          @Mapper 인터페이스 (구현은 MyBatis 가 만든다)
│   ├── vo/           StoreVO, StoreSearchVO   Mapper 입출력용 (DB 쪽)
│   └── dto/          StoreSearchDto, StoreSaveDto, StoreResponseDto ...   화면 요청·응답용
├── order/         발주   ← 5~6장
└── sales/         매출   ← 7장

resources/
├── mapper/{code,goods,store,order,sales}/*Mapper.xml   SQL
├── db/schema.sql, db/data.sql                          테이블과 실습 데이터 (기동할 때마다 초기화)
├── application.yml                                     H2(Oracle 모드) + MyBatis 설정
└── application-oracle.yml                              Oracle Database Free 접속 설정
```

**VO 와 DTO 를 나눈 이유**
- VO(`StoreVO`)는 DB 컬럼에 맞춘 그릇이라 등록자·사용여부 같은 내부 컬럼까지 있습니다.
- DTO 는 화면이 보내는 값(`StoreSaveDto`, 입력 검증 포함)과 화면에 보여 줄 값(`StoreResponseDto`)만 담습니다.
- 이 프로젝트의 규칙: **요청 DTO → VO 는 컨트롤러**, **VO → 응답 DTO 는 서비스**. 매출(7장)처럼 조회 전용 통계는 VO 를 그대로 내보냈습니다. 팀마다 규칙이 다르니 실무에서는 그 팀 관례를 따르세요.

## 실습 데이터

| 테이블 | 내용 |
|---|---|
| `tb_common_code` | 공통코드 12개 (점포유형, 지역, 상품분류, 발주상태). `REGION/SEJONG` 은 사용 안 함 |
| `tb_store` | 점포 15개. 폐점 2개(S0007, S0013), 직영점은 경영주 NULL, S0012 는 전화번호 NULL |
| `tb_goods` | 상품 12개. G012 는 단종 |
| `tb_order` / `tb_order_item` | 발주 5건, 상세 11건. 새 발주번호는 시퀀스 `seq_order_no` 로 2001 부터 |
| `tb_sale` | 2026-12-01 ~ 07 일자별 상품 매출 153건. 영업 중인데 매출이 없는 점포 6곳, 폐점한 S0007 은 12/01~02 매출만 |

테이블은 실무 관례를 따랐습니다: 접두사 `TB_`, 코드 `_CD`, 이름 `_NM`, 일자 `_YMD`(CHAR 8), 여부 `_YN`, 감사 컬럼 `REG_ID/REG_DT/UPD_ID/UPD_DT`, 삭제는 `USE_YN = 'N'`.

## Oracle 로 실행하기

H2 의 Oracle 모드는 대부분의 문법을 흉내 내지만 완전히 같지는 않습니다. 실제 Oracle 에서 확인하고 싶으면:

1. Docker Desktop 을 켜고 이 폴더에서 `docker compose up -d`
   (Oracle Database Free 이미지. 처음에는 다운로드에 몇 분 걸립니다. `docker compose logs -f oracle` 에 `DATABASE IS READY TO USE!` 가 나오면 준비 완료)
2. IntelliJ 실행 설정의 **Active profiles** 에 `oracle` 을 넣고 `StoreApplication` 실행
   또는 `./gradlew bootRun --args='--spring.profiles.active=oracle'`
3. 기동할 때 `db/schema.sql`, `db/data.sql` 이 Oracle 에도 그대로 실행됩니다. (Oracle 23ai 이상 문법: `DROP TABLE IF EXISTS`, 여러 행 `VALUES`)
4. SQL Developer·DBeaver 로 붙어서 데이터를 볼 수 있습니다. `localhost:1521`, 서비스명 `FREEPDB1`, 계정 `store` / `store`

> 테스트(채점)는 항상 H2 로 돕니다. Oracle 프로필은 실행해서 API 를 호출해 볼 때 쓰세요.
> Oracle 연결 설정은 작성자가 직접 Oracle 에서 실행해 보지 않았습니다. 문제가 생기면 오류 메시지와 함께 알려 주세요.
> docker-compose.yml 과 application-oracle.yml 의 계정·비밀번호는 내 PC 에서만 쓰는 실습용 값입니다.

## 자주 만나는 오류

| 오류 | 원인 |
|---|---|
| `Invalid bound statement (not found): ...StoreMapper.selectStore` | XML 의 `namespace` 나 `id` 가 인터페이스와 다름, 또는 XML 이 `mapper-locations` 경로 밖에 있음 |
| `There is no getter for property named 'xxx'` | `#{xxx}` 의 이름이 VO 필드나 `@Param` 이름과 다름 |
| `Parameter 'storeCdList' not found. Available parameters are [arg0, param1]` | 파라미터가 2개 이상인데 `@Param` 이 없음 |
| `부적합한 열 유형: 1111` (Oracle) | null 파라미터. `jdbc-type-for-null` 설정 또는 `#{x, jdbcType=VARCHAR}` |
| 필드가 계속 null | 컬럼 이름(별칭)이 필드의 snake_case 와 다름. resultMap 을 쓰면 중첩 객체는 `<result>` 를 직접 적어야 함 |
| `TooManyResultsException` | 단건 메서드인데 결과가 2행 이상 (조인으로 행이 늘었는지 확인) |
| `WHERE AND ...`, `SET ..., WHERE` 문법 오류 | `<where>`, `<set>` 대신 직접 WHERE·SET 을 썼음 |
