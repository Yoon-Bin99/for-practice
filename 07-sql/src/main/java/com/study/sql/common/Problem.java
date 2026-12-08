package com.study.sql.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 문제 파일(.sql) 하나를 읽은 결과.
 *
 * 문제 파일 맨 위 주석에 아래 지시어를 쓸 수 있다 (실습하는 사람은 신경 쓰지 않아도 됨).
 *   -- @ordered                  결과 행의 순서까지 비교한다 (없으면 순서 무시)
 *   -- @require NVL, DECODE      작성한 SQL 에 이 키워드가 들어 있어야 한다
 *   -- @setup  SQL               작성한 SQL 보다 먼저 실행할 문장
 *   -- @check  SQL               작성한 SQL 을 실행한 뒤, 이 조회 결과로 채점한다 (INSERT, MERGE, CREATE INDEX 문제용)
 *   -- @index                    채점하는 조회가 인덱스로 범위를 좁혀서 찾아야 한다 (전체 스캔이면 실패)
 *   -- @index-columns A, B       사용된 인덱스의 컬럼 순서가 (A, B, ...) 로 시작해야 한다 (복합 인덱스 순서 문제용)
 *   -- @dataset access-log       접속 로그 10만 건 테이블을 추가로 만든다
 *   -- @timing                   인덱스 적용 전후 실행 시간을 보여 준다
 */
public record Problem(
        String id,
        String title,
        String userSql,
        boolean ordered,
        List<String> requires,
        List<String> setup,
        String check,
        boolean index,
        List<String> indexColumns,
        boolean accessLog,
        boolean timing) {

    private static final Pattern TITLE = Pattern.compile("^--\\s*\\[([^\\]]+)]\\s*(.*)$");

    public static Problem parse(String fileName, String text) {
        String id = fileName.replace(".sql", "");
        String title = "";
        boolean ordered = false;
        boolean index = false;
        boolean accessLog = false;
        boolean timing = false;
        String check = null;
        List<String> requires = new ArrayList<>();
        List<String> setup = new ArrayList<>();
        List<String> indexColumns = new ArrayList<>();

        for (String raw : text.lines().toList()) {
            String line = raw.strip();
            Matcher m = TITLE.matcher(line);
            if (title.isEmpty() && m.matches()) {
                id = m.group(1).strip();
                title = m.group(2).strip();
                continue;
            }
            if (!line.startsWith("-- @")) {
                continue;
            }
            String directive = line.substring(4).strip();
            String name = directive.split("\\s+", 2)[0];
            String value = directive.length() > name.length() ? directive.substring(name.length()).strip() : "";
            switch (name) {
                case "ordered" -> ordered = true;
                case "require" -> requires.addAll(splitList(value));
                case "setup" -> setup.add(value);
                case "check" -> check = value;
                case "index" -> index = true;
                case "index-columns" -> {
                    index = true;
                    indexColumns.addAll(splitList(value));
                }
                case "dataset" -> accessLog = value.equals("access-log");
                case "timing" -> timing = true;
                default -> throw new IllegalStateException("알 수 없는 지시어: @" + name + " (" + fileName + ")");
            }
        }
        String userSql = SqlScripts.stripComments(text);
        return new Problem(id, title, userSql, ordered, requires, setup, check, index, indexColumns, accessLog, timing);
    }

    private static List<String> splitList(String value) {
        return Arrays.stream(value.split(",")).map(String::strip).filter(s -> !s.isEmpty()).toList();
    }

    public boolean isBlank() {
        return userSql.isBlank();
    }
}
