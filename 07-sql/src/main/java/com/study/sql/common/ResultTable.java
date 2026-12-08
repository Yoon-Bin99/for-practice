package com.study.sql.common;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 조회 결과를 "컬럼 이름 + 문자열 행 목록"으로 바꾼 것 (기대 결과와 비교하기 쉽게).
 */
public record ResultTable(List<String> columns, List<List<String>> rows) {

    private static final String SEPARATOR = " | ";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static ResultTable from(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        List<String> columns = new ArrayList<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            columns.add(meta.getColumnLabel(i).toUpperCase());
        }
        List<List<String>> rows = new ArrayList<>();
        while (rs.next()) {
            List<String> row = new ArrayList<>();
            for (int i = 1; i <= columns.size(); i++) {
                row.add(format(rs.getObject(i)));
            }
            rows.add(row);
        }
        return new ResultTable(columns, rows);
    }

    /** 기대 결과 파일(첫 줄은 컬럼, 나머지는 행. 값은 " | " 로 구분)을 읽는다. */
    public static ResultTable parse(String text) {
        List<String> lines = text.lines().filter(line -> !line.isBlank()).toList();
        List<String> columns = List.of(lines.get(0).split(" \\| ", -1));
        List<List<String>> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            rows.add(List.of(line.split(" \\| ", -1)));
        }
        return new ResultTable(columns.stream().map(String::strip).toList(), rows);
    }

    static String format(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof BigDecimal bd) {
            return bd.stripTrailingZeros().toPlainString();
        }
        if (value instanceof Double || value instanceof Float) {
            return new BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
        }
        if (value instanceof Timestamp ts) {
            return format(ts.toLocalDateTime());
        }
        if (value instanceof LocalDateTime ldt) {
            return ldt.toLocalTime().equals(LocalTime.MIDNIGHT) ? ldt.toLocalDate().toString() : ldt.format(DATE_TIME);
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate().toString();
        }
        if (value instanceof LocalDate date) {
            return date.toString();
        }
        return value.toString();
    }

    public boolean sameColumns(ResultTable other) {
        return columns.equals(other.columns);
    }

    public boolean sameRows(ResultTable other, boolean ordered) {
        if (ordered) {
            return rows.equals(other.rows);
        }
        return sorted(rows).equals(sorted(other.rows));
    }

    private static List<List<String>> sorted(List<List<String>> rows) {
        Comparator<List<String>> byText = Comparator.comparing(row -> String.join("\u0000", row));
        return rows.stream().sorted(byText).toList();
    }

    public String toText() {
        StringBuilder sb = new StringBuilder(String.join(SEPARATOR, columns)).append('\n');
        for (List<String> row : rows) {
            sb.append(String.join(SEPARATOR, row)).append('\n');
        }
        return sb.toString();
    }

    /** 콘솔 출력용 (최대 maxRows 행까지) */
    public String preview(String indent, int maxRows) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append(String.join(SEPARATOR, columns)).append('\n');
        int shown = Math.min(rows.size(), maxRows);
        for (int i = 0; i < shown; i++) {
            sb.append(indent).append(String.join(SEPARATOR, rows.get(i))).append('\n');
        }
        if (rows.size() > shown) {
            sb.append(indent).append("... (총 ").append(rows.size()).append("행)\n");
        } else {
            sb.append(indent).append("(").append(rows.size()).append("행)\n");
        }
        return sb.toString();
    }
}
