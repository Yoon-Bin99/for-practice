package com.study.sql.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL 텍스트를 문장 단위로 나누는 도우미.
 * 작은따옴표 문자열과 -- 주석 안의 세미콜론은 문장 구분자로 보지 않는다.
 */
public final class SqlScripts {

    private SqlScripts() {
    }

    public static String readResource(String path) {
        try (InputStream in = SqlScripts.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("리소스를 찾을 수 없습니다: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** 주석만 있거나 비어 있는 문장은 버리고, 실제 SQL 문장만 돌려준다. */
    public static List<String> split(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        boolean inLineComment = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            char next = i + 1 < script.length() ? script.charAt(i + 1) : '\0';

            if (inLineComment) {
                current.append(c);
                if (c == '\n') {
                    inLineComment = false;
                }
                continue;
            }
            if (inString) {
                current.append(c);
                if (c == '\'') {
                    inString = false;
                }
                continue;
            }
            if (c == '-' && next == '-') {
                inLineComment = true;
                current.append(c);
                continue;
            }
            if (c == '\'') {
                inString = true;
                current.append(c);
                continue;
            }
            if (c == ';') {
                addIfNotEmpty(statements, current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        addIfNotEmpty(statements, current.toString());
        return statements;
    }

    private static void addIfNotEmpty(List<String> statements, String statement) {
        if (!stripComments(statement).isBlank()) {
            statements.add(statement.strip());
        }
    }

    /** H2 에러 메시지를 한 줄로 정리 (줄바꿈 코드 \\000a 제거, 뒤에 붙는 원문 SQL 생략) */
    public static String oneLineError(String message) {
        if (message == null) {
            return "";
        }
        String cleaned = message.replace("\\000a", " ").replace("\\000d", " ");
        int cut = cleaned.indexOf("; SQL statement:");
        if (cut >= 0) {
            cleaned = cleaned.substring(0, cut);
        }
        return cleaned.lines().findFirst().orElse("").replaceAll("\\s+", " ").strip();
    }

    /** -- 로 시작하는 줄 주석을 지운 결과 (비어 있는지 판단용) */
    public static String stripComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\n", -1)) {
            String trimmed = line.strip();
            if (!trimmed.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString().strip();
    }
}
