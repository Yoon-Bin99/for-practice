package com.study.sql.common;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 문제 파일(resources/problems/chNN/*.sql)을 실행해서 기대 결과(resources/expected/chNN/*.txt)와 비교한다.
 *
 *   ✅ 결과가 기대와 같음
 *   ❌ 결과가 다르거나, 에러가 나거나, 조건(@require, @index)을 지키지 않음
 *   ⏳ 아직 SQL 을 작성하지 않음
 */
public final class SqlPractice {

    private static final Pattern INDEX_LOOKUP = Pattern.compile("/\\*\\s*PUBLIC\\.([A-Z0-9_]+):(.*?)\\*/", Pattern.DOTALL);
    private static final int PREVIEW_ROWS = 12;

    private SqlPractice() {
    }

    enum Status { PASS, FAIL, TODO }

    record Outcome(Status status, List<String> messages) {
    }

    public static void runChapter(String chapter, String chapterTitle) {
        System.out.println("\n=== " + chapterTitle + " ===\n");
        int pass = 0;
        int fail = 0;
        int todo = 0;
        for (Path file : problemFiles(chapter)) {
            Problem problem = Problem.parse(file.getFileName().toString(), read(file));
            Outcome outcome = evaluate(chapter, problem);
            String mark = switch (outcome.status()) {
                case PASS -> "✅";
                case FAIL -> "❌";
                case TODO -> "⏳";
            };
            System.out.println(mark + " [" + problem.id() + "] " + problem.title());
            outcome.messages().forEach(System.out::println);
            switch (outcome.status()) {
                case PASS -> pass++;
                case FAIL -> fail++;
                case TODO -> todo++;
            }
        }
        System.out.printf("%n결과: ✅ %d / ❌ %d / ⏳ %d%n", pass, fail, todo);
    }

    static Outcome evaluate(String chapter, Problem problem) {
        List<String> messages = new ArrayList<>();
        if (problem.isBlank()) {
            messages.add("    아직 SQL 을 작성하지 않았습니다.");
            return new Outcome(Status.TODO, messages);
        }

        ResultTable expected = ResultTable.parse(SqlScripts.readResource("expected/" + chapter + "/" + problem.id() + ".txt"));

        try (Connection conn = PracticeDb.open(problem.accessLog())) {
            execute(conn, problem.setup());

            String timedQuery = problem.check();
            double before = problem.timing() && timedQuery != null ? averageMillis(conn, timedQuery) : -1;

            Execution execution = runUserSql(conn, problem.userSql());
            ResultTable actual;
            String gradedQuery;
            if (problem.check() != null) {
                gradedQuery = problem.check();
                actual = query(conn, gradedQuery);
            } else if (execution.lastResult() != null) {
                gradedQuery = execution.lastQuery();
                actual = execution.lastResult();
            } else {
                messages.add("    SELECT 결과가 없습니다. 조회 문장(SELECT)을 작성했는지 확인하세요.");
                return new Outcome(Status.FAIL, messages);
            }

            if (!actual.sameColumns(expected)) {
                messages.add("    결과 컬럼이 다릅니다. 별칭(AS)과 컬럼 순서를 문제와 맞춰 주세요.");
                messages.add("    기대 컬럼: " + expected.columns());
                messages.add("    실제 컬럼: " + actual.columns());
                return new Outcome(Status.FAIL, messages);
            }
            if (!actual.sameRows(expected, problem.ordered())) {
                messages.add(problem.ordered() && actual.sameRows(expected, false)
                        ? "    결과 행은 맞지만 정렬 순서가 다릅니다."
                        : "    결과 행이 다릅니다.");
                messages.add("    기대 결과:");
                messages.add(expected.preview("      ", PREVIEW_ROWS).stripTrailing());
                messages.add("    실제 결과:");
                messages.add(actual.preview("      ", PREVIEW_ROWS).stripTrailing());
                return new Outcome(Status.FAIL, messages);
            }

            String upperSql = problem.userSql().toUpperCase(Locale.ROOT);
            for (String keyword : problem.requires()) {
                if (!upperSql.contains(keyword.toUpperCase(Locale.ROOT))) {
                    messages.add("    결과는 맞지만, 이 문제에서 연습할 문법(" + keyword + ")이 SQL 에 없습니다. 그 문법으로 다시 풀어 보세요.");
                    return new Outcome(Status.FAIL, messages);
                }
            }

            double after = before >= 0 ? averageMillis(conn, timedQuery) : -1;
            String timing = after >= 0
                    ? String.format("    실행 시간: 인덱스 전 평균 %.2f ms → 후 %.3f ms", before, after)
                    : null;

            if (problem.index()) {
                String plan = explain(conn, gradedQuery);
                String problemMessage = checkIndex(conn, plan, problem.indexColumns());
                if (problemMessage != null) {
                    messages.add("    결과는 맞지만, " + problemMessage);
                    if (timing != null) {
                        messages.add(timing);
                    }
                    messages.add("    실행 계획:");
                    plan.lines().forEach(line -> messages.add("      " + line));
                    return new Outcome(Status.FAIL, messages);
                }
            }

            if (timing != null) {
                messages.add(timing);
            }
            return new Outcome(Status.PASS, messages);
        } catch (SQLException e) {
            messages.add("    SQL 에러: " + SqlScripts.oneLineError(e.getMessage()));
            return new Outcome(Status.FAIL, messages);
        }
    }

    /** 실행 계획에서 "인덱스로 범위를 좁혀 찾는지" 확인. 문제 없으면 null. */
    static String checkIndex(Connection conn, String plan, List<String> requiredColumns) throws SQLException {
        if (plan.contains("tableScan")) {
            return "테이블 전체를 읽고 있습니다(tableScan). 인덱스를 사용하도록 바꿔 보세요.";
        }
        Matcher m = INDEX_LOOKUP.matcher(plan);
        if (!m.find()) {
            return "인덱스를 처음부터 끝까지 읽고 있습니다. 인덱스로 범위를 좁혀 찾도록 바꿔 보세요.";
        }
        if (requiredColumns.isEmpty()) {
            return null;
        }
        String indexName = m.group(1);
        List<String> indexColumns = indexColumns(conn, indexName);
        List<String> expected = requiredColumns.stream().map(c -> c.toUpperCase(Locale.ROOT)).toList();
        boolean startsWith = indexColumns.size() >= expected.size()
                && indexColumns.subList(0, expected.size()).equals(expected);
        if (!startsWith) {
            return "사용된 인덱스 " + indexName + " 의 컬럼 순서가 " + indexColumns + " 입니다. "
                    + "앞 컬럼이 범위(>=) 조건이면, 뒤 컬럼의 같다(=) 조건으로는 범위를 더 좁히지 못합니다.";
        }
        return null;
    }

    static List<String> indexColumns(Connection conn, String indexName) throws SQLException {
        String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.INDEX_COLUMNS "
                + "WHERE INDEX_NAME = ? ORDER BY ORDINAL_POSITION";
        List<String> columns = new ArrayList<>();
        try (var ps = conn.prepareStatement(sql)) {
            ps.setString(1, indexName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    columns.add(rs.getString(1));
                }
            }
        }
        return columns;
    }

    // ===== 실행 도우미 =====

    record Execution(String lastQuery, ResultTable lastResult) {
    }

    static Execution runUserSql(Connection conn, String userSql) throws SQLException {
        String lastQuery = null;
        ResultTable lastResult = null;
        try (Statement st = conn.createStatement()) {
            for (String sql : SqlScripts.split(userSql)) {
                if (st.execute(sql)) {
                    try (ResultSet rs = st.getResultSet()) {
                        lastResult = ResultTable.from(rs);
                        lastQuery = sql;
                    }
                }
            }
        }
        return new Execution(lastQuery, lastResult);
    }

    /** 채점용 정답 생성 등 외부에서 결과만 필요할 때 사용 */
    public static ResultTable resultOf(String chapter, Problem problem) throws SQLException {
        try (Connection conn = PracticeDb.open(problem.accessLog())) {
            execute(conn, problem.setup());
            Execution execution = runUserSql(conn, problem.userSql());
            return problem.check() != null ? query(conn, problem.check()) : execution.lastResult();
        }
    }

    static void execute(Connection conn, List<String> statements) throws SQLException {
        try (Statement st = conn.createStatement()) {
            for (String sql : statements) {
                st.execute(sql);
            }
        }
    }

    static ResultTable query(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return ResultTable.from(rs);
        }
    }

    static String explain(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("EXPLAIN " + sql)) {
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString(1)).append('\n');
            }
            return sb.toString();
        }
    }

    static double averageMillis(Connection conn, String sql) throws SQLException {
        for (int i = 0; i < 5; i++) {
            query(conn, sql);   // 워밍업
        }
        int runs = 20;
        long start = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            query(conn, sql);
        }
        return (System.nanoTime() - start) / 1_000_000.0 / runs;
    }

    // ===== 파일 읽기 =====

    public static List<Path> problemFiles(String chapter) {
        URL url = SqlPractice.class.getClassLoader().getResource("problems/" + chapter);
        if (url == null) {
            throw new IllegalStateException("문제 폴더를 찾을 수 없습니다: problems/" + chapter);
        }
        try (Stream<Path> files = Files.list(Path.of(url.toURI()))) {
            return files.filter(p -> p.toString().endsWith(".sql"))
                    .sorted(Comparator.comparing(SqlPractice::sortKey))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 1-2.sql 이 1-10.sql 보다 앞에 오도록 숫자 기준 정렬 */
    private static String sortKey(Path path) {
        String name = path.getFileName().toString().replace(".sql", "");
        String[] parts = name.split("-");
        StringBuilder key = new StringBuilder();
        for (String part : parts) {
            key.append(String.format("%05d", part.chars().allMatch(Character::isDigit) ? Integer.parseInt(part) : 0));
        }
        return key.toString();
    }

    public static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
