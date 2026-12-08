package com.study.sql.ch06_mybatis;

import com.study.sql.common.PracticeDb;
import com.study.sql.common.SqlScripts;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.Reader;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.LongStream;

/**
 * resources/mapper/BookMapper.xml 의 동적 SQL 을 채점합니다.
 * 실패하면 MyBatis 가 실제로 만든 SQL 을 보여 주니, 어떤 SQL 이 나갔는지 확인해 보세요.
 */
public class Ch06Main {

    private static final String NAMESPACE = "com.study.sql.ch06_mybatis.BookMapper.";

    private static SqlSessionFactory factory;
    private static String mapperXml;
    private static int pass;
    private static int fail;
    private static int todo;

    /** 테스트 하나: 이름, MyBatis 에 넘길 파라미터, 실행할 동작, 기대 결과 */
    record Case(String label, Object parameter, Function<SqlSession, Object> action, Object expected) {
    }

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.setProperty("url", PracticeDb.createNamed("ch06", false));
        try (Reader reader = Resources.getResourceAsReader("mybatis-config.xml")) {
            factory = new SqlSessionFactoryBuilder().build(reader, props);
        }
        mapperXml = SqlScripts.readResource("mapper/BookMapper.xml");

        System.out.println("\n=== 6장. MyBatis 동적 SQL ===\n");

        List<Long> all = LongStream.rangeClosed(1, 15).boxed().toList();

        check("6-1", "검색 조건 (<where>, <if>)", "search", List.of(
                searchCase("조건 없음 → 전체", BookSearchCondition.empty(), all),
                searchCase("제목에 '자바'", BookSearchCondition.empty().title("자바"), List.of(1L, 2L)),
                searchCase("카테고리 5 + 13,000원 이하", BookSearchCondition.empty().categoryId(5L).maxPrice(13000), List.of(7L, 9L)),
                searchCase("30,000원 이상 38,000원 이하", BookSearchCondition.empty().minPrice(30000).maxPrice(38000), List.of(1L, 2L, 3L, 5L)),
                searchCase("제목에 'SQL' + 30,000원 이상", BookSearchCondition.empty().title("SQL").minPrice(30000), List.of(4L, 5L))));

        check("6-2", "여러 ID 조회 (<foreach>)", "findByIds", List.of(
                idsCase("[1, 4, 7]", List.of(1L, 4L, 7L), List.of(1L, 4L, 7L)),
                idsCase("[15]", List.of(15L), List.of(15L)),
                idsCase("[3, 99] (없는 ID 포함)", List.of(3L, 99L), List.of(3L)),
                idsCase("[] (빈 목록 → 빈 결과)", List.of(), List.of())));

        check("6-3", "정렬 옵션 (<choose>, ${} 금지)", "findAllSorted", List.of(
                sortCase("PRICE_DESC", "PRICE_DESC", List.of(4L, 5L, 2L, 3L, 1L, 6L, 14L, 13L, 8L, 15L, 9L, 7L, 11L, 10L, 12L)),
                sortCase("PUBLISHED_DESC", "PUBLISHED_DESC", List.of(14L, 4L, 8L, 13L, 2L, 5L, 7L, 6L, 1L, 12L, 3L, 15L, 9L, 11L, 10L)),
                sortCase("null → book_id 순", null, all),
                sortCase("이상한 값 → book_id 순", "price; DROP TABLE book", all)));

        check("6-4", "부분 수정 (<set>)", "updateBook", List.of(
                updateCase(new BookUpdate(1L, 32000, null), "price=32000, stock=12"),
                updateCase(new BookUpdate(3L, null, 10), "price=33000, stock=10"),
                updateCase(new BookUpdate(7L, 11000, 5), "price=11000, stock=5")));

        System.out.printf("%n결과: ✅ %d / ❌ %d / ⏳ %d%n", pass, fail, todo);
    }

    // ===== 테스트 케이스 만들기 =====

    private static Case searchCase(String label, BookSearchCondition condition, List<Long> expectedIds) {
        return new Case(label, condition, s -> ids(s.getMapper(BookMapper.class).search(condition)), expectedIds);
    }

    private static Case idsCase(String label, List<Long> ids, List<Long> expectedIds) {
        Map<String, Object> param = new HashMap<>();
        param.put("ids", ids);
        return new Case(label, param, s -> ids(s.getMapper(BookMapper.class).findByIds(ids)), expectedIds);
    }

    private static Case sortCase(String label, String sort, List<Long> expectedIds) {
        Map<String, Object> param = new HashMap<>();
        param.put("sort", sort);
        return new Case(label, param, s -> ids(s.getMapper(BookMapper.class).findAllSorted(sort)), expectedIds);
    }

    private static Case updateCase(BookUpdate update, String expectedAfter) {
        return new Case(update.toString(), update, s -> {
            int updated = s.getMapper(BookMapper.class).updateBook(update);
            return "수정 " + updated + "건, " + readPriceAndStock(s, update.getBookId());
        }, "수정 1건, " + expectedAfter);
    }

    // ===== 채점 =====

    private static void check(String id, String title, String statementId, List<Case> cases) {
        String block = statementBlock(statementId);
        if (block.contains("TODO")) {
            print("⏳", id, title);
            System.out.println("    아직 TODO 주석이 남아 있습니다. 구현한 뒤 /* TODO " + id + " */ 를 지워 주세요.");
            todo++;
            return;
        }
        if (block.contains("${")) {
            print("❌", id, title);
            System.out.println("    ${} 는 값을 SQL 에 문자열 그대로 붙여서 SQL 인젝션 위험이 있습니다. #{} 나 <choose> 로 바꿔 보세요.");
            fail++;
            return;
        }

        List<String> failures = new ArrayList<>();
        for (Case c : cases) {
            try (SqlSession session = factory.openSession(false)) {
                Object actual = c.action().apply(session);
                if (!c.expected().equals(actual)) {
                    failures.add("    - " + c.label() + "\n        기대: " + c.expected() + "\n        실제: " + actual
                            + "\n        실행된 SQL: " + generatedSql(statementId, c.parameter()));
                }
                session.rollback(true);   // 6-4 에서 바꾼 데이터를 되돌림 (다음 케이스에 영향 없게)
            } catch (RuntimeException e) {
                failures.add("    - " + c.label() + "\n        에러: " + rootMessage(e)
                        + "\n        실행된 SQL: " + generatedSql(statementId, c.parameter()));
            }
        }

        if (failures.isEmpty()) {
            print("✅", id, title);
            pass++;
        } else {
            print("❌", id, title);
            failures.forEach(System.out::println);
            fail++;
        }
    }

    private static void print(String mark, String id, String title) {
        System.out.println(mark + " [" + id + "] " + title);
    }

    // ===== 도우미 =====

    private static List<Long> ids(List<BookRow> rows) {
        return rows.stream().map(BookRow::getBookId).toList();
    }

    private static String readPriceAndStock(SqlSession session, Long bookId) {
        try (PreparedStatement ps = session.getConnection().prepareStatement("SELECT price, stock FROM book WHERE book_id = ?")) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return "price=" + rs.getInt(1) + ", stock=" + rs.getInt(2);
            }
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** MyBatis 가 파라미터를 보고 실제로 만들어 낸 SQL (공백 정리) */
    private static String generatedSql(String statementId, Object parameter) {
        try {
            Configuration configuration = factory.getConfiguration();
            MappedStatement ms = configuration.getMappedStatement(NAMESPACE + statementId);
            return ms.getBoundSql(parameter).getSql().replaceAll("\\s+", " ").strip();
        } catch (RuntimeException e) {
            return "(SQL 을 만들지 못함: " + rootMessage(e) + ")";
        }
    }

    /** XML 에서 해당 문장(<select id="..."> ~ </select>) 부분만 잘라 온다 */
    private static String statementBlock(String statementId) {
        Pattern p = Pattern.compile("<(select|update|insert|delete)\\s+id=\"" + statementId + "\".*?</\\1>", Pattern.DOTALL);
        Matcher m = p.matcher(mapperXml);
        return m.find() ? m.group() : "";
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage() == null ? t.toString() : SqlScripts.oneLineError(t.getMessage());
    }
}
